package com.yourname.dhwani.domain.playback

import android.media.audiofx.Visualizer
import com.yourname.dhwani.core.utils.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.hypot

@Singleton
class AudioVisualizerManager @Inject constructor() {

    private var visualizer: Visualizer? = null
    private var currentSessionId: Int = -1

    private val _fftData = MutableStateFlow(FloatArray(0))
    val fftData: StateFlow<FloatArray> = _fftData.asStateFlow()

    private val _waveformData = MutableStateFlow(FloatArray(0))
    val waveformData: StateFlow<FloatArray> = _waveformData.asStateFlow()

    fun attach(audioSessionId: Int) {
        if (currentSessionId == audioSessionId && visualizer != null) return
        release()
        currentSessionId = audioSessionId

        if (audioSessionId == -1 || audioSessionId == 0) return

        try {
            visualizer = Visualizer(audioSessionId).apply {
                captureSize = Visualizer.getCaptureSizeRange()[1] // Highest resolution

                setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(visualizer: Visualizer?, waveform: ByteArray?, samplingRate: Int) {
                        waveform?.let { bytes ->
                            // Convert bytes (-128 to 127) to normalized floats (-1f to 1f)
                            val floats = FloatArray(bytes.size)
                            for (i in bytes.indices) {
                                floats[i] = (bytes[i].toInt() - 128) / 128f
                            }
                            _waveformData.tryEmit(floats)
                        }
                    }

                    override fun onFftDataCapture(visualizer: Visualizer?, fft: ByteArray?, samplingRate: Int) {
                        fft?.let { bytes ->
                            // Calculate magnitude for each frequency bucket
                            // The FFT data consists of a real and imaginary part for each frequency bucket
                            val n = bytes.size
                            val magnitudes = FloatArray(n / 2)
                            
                            // The first byte contains the DC component, the second byte contains the Nyquist frequency
                            magnitudes[0] = abs(bytes[0].toFloat())
                            
                            var k = 2
                            var i = 1
                            while (k < n && i < magnitudes.size) {
                                val real = bytes[k].toFloat()
                                val imaginary = bytes[k + 1].toFloat()
                                magnitudes[i] = hypot(real, imaginary)
                                k += 2
                                i++
                            }
                            _fftData.tryEmit(magnitudes)
                        }
                    }
                }, Visualizer.getMaxCaptureRate() / 2, true, true)

                enabled = true
            }
            Logger.d(Logger.Subsystem.PLAYBACK, "Visualizer attached to session $audioSessionId")
        } catch (e: Exception) {
            Logger.e(Logger.Subsystem.PLAYBACK, "Failed to initialize visualizer", e)
            visualizer = null
        }
    }

    fun retry() {
        if (currentSessionId != -1) {
            val id = currentSessionId
            currentSessionId = -1 // Force re-attach
            attach(id)
        }
    }

    fun release() {
        try {
            visualizer?.enabled = false
            visualizer?.release()
            visualizer = null
            currentSessionId = -1
            
            // Clear outputs
            _waveformData.tryEmit(FloatArray(0))
            _fftData.tryEmit(FloatArray(0))
            
            Logger.d(Logger.Subsystem.PLAYBACK, "Visualizer released")
        } catch (e: Exception) {
            Logger.e(Logger.Subsystem.PLAYBACK, "Error releasing visualizer", e)
        }
    }
}
