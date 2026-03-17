package com.tcm.clinical.ui.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class TcmBannerTone {
    Success,
    Warning,
    Error
}

@Composable
fun TcmStatusBanner(
    message: String,
    modifier: Modifier = Modifier,
    tone: TcmBannerTone = TcmBannerTone.Success,
    title: String? = null
) {
    val containerColor = when (tone) {
        TcmBannerTone.Success -> Color(0xFFEDF5EF)
        TcmBannerTone.Warning -> Color(0xFFFBF2E4)
        TcmBannerTone.Error -> Color(0xFFF9ECEC)
    }
    val borderColor = when (tone) {
        TcmBannerTone.Success -> Color(0xFFCFE1D3)
        TcmBannerTone.Warning -> Color(0xFFEBCC98)
        TcmBannerTone.Error -> Color(0xFFE7B7B7)
    }
    val textColor = when (tone) {
        TcmBannerTone.Success -> TcmColorTokens.PrimaryDark
        TcmBannerTone.Warning -> TcmColorTokens.SecondaryDark
        TcmBannerTone.Error -> TcmColorTokens.Error
    }

    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(TcmSpacingTokens.Lg)) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    color = textColor,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = message,
                color = textColor,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
