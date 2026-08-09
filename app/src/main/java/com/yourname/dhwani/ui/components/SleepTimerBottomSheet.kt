package com.yourname.dhwani.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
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
        Spacer(modifier = Modifier.height(24.dp))
    }
}
