package com.yourname.dhwani.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxWidth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeonBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        containerColor = Color.Transparent, // Makes the stock background invisible
        dragHandle = null // We can remove the stock drag handle if we want, or keep it. Let's keep it transparent.
    ) {
        NeonGlassCard(
            modifier = Modifier,
            isActive = false, // Turned off to reduce lag
            cornerRadius = 32.dp, // Very round top corners
            padding = 0.dp
        ) {
            androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}
