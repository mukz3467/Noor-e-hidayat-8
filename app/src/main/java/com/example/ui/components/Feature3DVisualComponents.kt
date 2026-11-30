package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

val Feature3DEmeraldBase = Color(0xFF061E16)
val Feature3DGoldBorder = Color(0xFFE5C158)
val Feature3DGoldAccent = Color(0xFFFFE599)

/**
 * Full-bleed luxury emerald-and-gold 3D artwork card with RTL-aware directional scrim.
 * Keeps text 100% crisp and legible while showcasing rich context-matched 3D artwork on the trailing side.
 */
@Composable
fun Feature3DScrimCard(
    @DrawableRes artworkRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    borderAlpha: Float = 0.42f,
    elevation: Dp = 3.dp,
    scrimStartAlpha: Float = 0.90f,
    scrimMidAlpha: Float = 0.72f,
    scrimEndAlpha: Float = 0.22f,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scrimColors = if (isRtl) {
        listOf(
            Feature3DEmeraldBase.copy(alpha = scrimEndAlpha),
            Feature3DEmeraldBase.copy(alpha = scrimMidAlpha),
            Feature3DEmeraldBase.copy(alpha = scrimStartAlpha)
        )
    } else {
        listOf(
            Feature3DEmeraldBase.copy(alpha = scrimStartAlpha),
            Feature3DEmeraldBase.copy(alpha = scrimMidAlpha),
            Feature3DEmeraldBase.copy(alpha = scrimEndAlpha)
        )
    }

    val cardModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Feature3DEmeraldBase),
        border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = borderAlpha)),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        modifier = cardModifier
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = artworkRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { scaleX = if (isRtl) -1f else 1f }
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Brush.horizontalGradient(colors = scrimColors))
            )
            content()
        }
    }
}

/**
 * Compact 3D visual header banner strip (matching Al-Quran AyahCard & Academy lesson banners).
 * Ideal at the top of reading/detail cards where the body stays on standard M3 surface for readability.
 */
@Composable
fun Feature3DBannerStrip(
    @DrawableRes artworkRes: Int,
    title: String,
    subtitle: String? = null,
    badgeText: String? = null,
    contentDescription: String? = null,
    height: Dp = 64.dp,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scrimColors = if (isRtl) {
        listOf(
            Feature3DEmeraldBase.copy(alpha = 0.24f),
            Feature3DEmeraldBase.copy(alpha = 0.72f),
            Feature3DEmeraldBase.copy(alpha = 0.92f)
        )
    } else {
        listOf(
            Feature3DEmeraldBase.copy(alpha = 0.92f),
            Feature3DEmeraldBase.copy(alpha = 0.72f),
            Feature3DEmeraldBase.copy(alpha = 0.24f)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(Feature3DEmeraldBase)
    ) {
        Image(
            painter = painterResource(id = artworkRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { scaleX = if (isRtl) -1f else 1f }
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Brush.horizontalGradient(colors = scrimColors))
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                if (!badgeText.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Feature3DGoldBorder.copy(alpha = 0.22f),
                        border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Feature3DGoldAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.84f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}

/**
 * Compact rounded-square 3D thumbnail with gold hairline border for rows and compact counters.
 */
@Composable
fun Feature3DThumbnail(
    @DrawableRes artworkRes: Int,
    contentDescription: String?,
    size: Dp = 46.dp,
    cornerRadius: Dp = 12.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Feature3DEmeraldBase)
            .border(1.dp, Feature3DGoldBorder.copy(alpha = 0.55f), shape)
    ) {
        Image(
            painter = painterResource(id = artworkRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
