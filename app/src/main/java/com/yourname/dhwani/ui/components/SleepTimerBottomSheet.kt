package com.yourname.dhwani.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
    onSetTimer: (Int) -> Unit
) {
    NeonBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState
    ) {
        com.yourname.dhwani.ui.components.NeonActionListItem(
            headlineContent = { androidx.compose.material3.Text("15 Minutes") },
            onClick = {
                onSetTimer(15)
                onDismissRequest()
            }
        )
        com.yourname.dhwani.ui.components.NeonActionListItem(
            headlineContent = { androidx.compose.material3.Text("30 Minutes") },
            onClick = {
                onSetTimer(30)
                onDismissRequest()
            }
        )
        com.yourname.dhwani.ui.components.NeonActionListItem(
            headlineContent = { androidx.compose.material3.Text("45 Minutes") },
            onClick = {
                onSetTimer(45)
                onDismissRequest()
            }
        )
        com.yourname.dhwani.ui.components.NeonActionListItem(
            headlineContent = { androidx.compose.material3.Text("60 Minutes") },
            onClick = {
                onSetTimer(60)
                onDismissRequest()
            }
        )
        
        var showCustomDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

        com.yourname.dhwani.ui.components.NeonActionListItem(
            headlineContent = { androidx.compose.material3.Text("Custom Timer...") },
            onClick = { showCustomDialog = true }
        )
        
        Spacer(modifier = Modifier.height(24.dp))

        if (showCustomDialog) {
            var customMinutes by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
            com.yourname.dhwani.ui.components.NeonDialog(
                onDismissRequest = { showCustomDialog = false },
                title = "Set Custom Timer"
            ) {
                com.yourname.dhwani.ui.components.NeonTextField(
                    value = customMinutes,
                    onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) customMinutes = it },
                    placeholder = "Minutes (e.g., 20)",
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                    )
                )
                Spacer(modifier = Modifier.height(24.dp))
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End
                ) {
                    androidx.compose.material3.TextButton(onClick = { showCustomDialog = false }) {
                        androidx.compose.material3.Text("Cancel", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    com.yourname.dhwani.ui.components.PrimaryButton(
                        onClick = {
                            val mins = customMinutes.toIntOrNull()
                            if (mins != null && mins > 0) {
                                onSetTimer(mins)
                                showCustomDialog = false
                                onDismissRequest()
                            }
                        }
                    ) {
                        androidx.compose.material3.Text("Set")
                    }
                }
            }
        }
    }
}
