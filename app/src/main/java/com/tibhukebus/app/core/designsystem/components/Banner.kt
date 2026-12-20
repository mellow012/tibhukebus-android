package com.tibhukebus.app.core.designsystem.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tibhukebus.app.core.designsystem.theme.StatusDanger
import com.tibhukebus.app.core.designsystem.theme.StatusDangerSoft
import com.tibhukebus.app.core.designsystem.theme.StatusSuccess
import com.tibhukebus.app.core.designsystem.theme.StatusSuccessSoft

/** An inline message above a form: errors in red, confirmations in green. */
@Composable
fun Banner(
    text: String,
    modifier: Modifier = Modifier,
    isError: Boolean = true
) {
    val container: Color = if (isError) StatusDangerSoft else StatusSuccessSoft
    val content: Color = if (isError) StatusDanger else StatusSuccess
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = container
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = content
        )
    }
}
