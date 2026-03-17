package com.tcm.clinical.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.tcm.clinical.ui.design.TcmLightColorScheme
import com.tcm.clinical.ui.design.TcmTypography

@Composable
fun TcmTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TcmLightColorScheme,
        typography = TcmTypography,
        content = content
    )
}
