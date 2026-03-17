package com.tcm.clinical.ui.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun TcmSectionHeader(
    title: String,
    description: String = "按临床结构完成本节信息录入",
    icon: ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(TcmSpacingTokens.Md)
    ) {
        Surface(
            color = TcmColorTokens.PrimaryContainer,
            shape = MaterialTheme.shapes.medium
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = TcmColorTokens.Primary,
                modifier = Modifier
                    .padding(TcmSpacingTokens.Md)
                    .size(TcmSpacingTokens.Lg + TcmSpacingTokens.Xs)
            )
        }
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TcmColorTokens.TextPrimary
            )
            Spacer(modifier = Modifier.size(TcmSpacingTokens.Xs))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TcmColorTokens.TextSecondary
            )
        }
    }
}
