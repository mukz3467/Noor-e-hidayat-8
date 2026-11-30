package com.example.ui.screens.settings

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.ui.components.Feature3DEmeraldBase
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.Feature3DScrimCard
import com.example.ui.components.Feature3DThumbnail
import com.example.ui.theme.LocalAppSettings
import java.util.Locale

internal val Settings3DSurfaceDeep = Color(0xFF04150F)
internal val Settings3DSurfaceBody = Color(0xFF07231A)
internal val Settings3DSurfaceTile = Color(0xFF0C2E23)
internal val Settings3DTextPrimary = Color(0xFFF7FBF9)
internal val Settings3DTextSecondary = Color(0xFFC5DDD3)
internal val Settings3DDangerTint = Color(0xFFFF8A80)

internal fun loc(
    lang: AppLanguage,
    en: String,
    ur: String,
    ar: String,
    hi: String
): String = when (lang) {
    AppLanguage.URDU -> ur
    AppLanguage.ARABIC -> ar
    AppLanguage.HINDI -> hi
    AppLanguage.ENGLISH -> en
}

internal fun formatBytesReadable(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
    val mb = kb / 1024.0
    return if (mb < 1024.0) {
        String.format(Locale.US, "%.2f MB", mb)
    } else {
        String.format(Locale.US, "%.2f GB", mb / 1024.0)
    }
}

@Composable
internal fun settings3DChipColors(): SelectableChipColors = FilterChipDefaults.filterChipColors(
    containerColor = Settings3DSurfaceTile,
    labelColor = Settings3DTextPrimary,
    iconColor = Feature3DGoldAccent,
    selectedContainerColor = Feature3DGoldBorder,
    selectedLabelColor = Feature3DEmeraldBase,
    selectedLeadingIconColor = Feature3DEmeraldBase,
    disabledContainerColor = Settings3DSurfaceTile.copy(alpha = 0.45f),
    disabledLabelColor = Settings3DTextSecondary.copy(alpha = 0.5f)
)

@Composable
internal fun settings3DChipBorder(selected: Boolean): BorderStroke = BorderStroke(
    width = if (selected) 1.2.dp else 0.8.dp,
    color = if (selected) Feature3DGoldAccent else Feature3DGoldBorder.copy(alpha = 0.35f)
)

@Composable
internal fun settings3DSliderColors(): SliderColors = SliderDefaults.colors(
    thumbColor = Feature3DGoldAccent,
    activeTrackColor = Feature3DGoldBorder,
    inactiveTrackColor = Feature3DGoldBorder.copy(alpha = 0.25f),
    activeTickColor = Feature3DEmeraldBase,
    inactiveTickColor = Feature3DGoldAccent.copy(alpha = 0.45f)
)

@Composable
internal fun settings3DOutlinedButtonColors(): ButtonColors = ButtonDefaults.outlinedButtonColors(
    containerColor = Settings3DSurfaceTile.copy(alpha = 0.85f),
    contentColor = Feature3DGoldAccent
)

@Composable
internal fun SettingsSectionCard(
    sectionId: String,
    title: String,
    summary: String,
    icon: ImageVector,
    @DrawableRes artworkRes: Int,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val reducedMotion = LocalAppSettings.current.reducedMotionEnabled
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val headerScrimColors = if (isRtl) {
        listOf(
            Feature3DEmeraldBase.copy(alpha = 0.16f),
            Feature3DEmeraldBase.copy(alpha = 0.72f),
            Feature3DEmeraldBase.copy(alpha = 0.92f)
        )
    } else {
        listOf(
            Feature3DEmeraldBase.copy(alpha = 0.92f),
            Feature3DEmeraldBase.copy(alpha = 0.72f),
            Feature3DEmeraldBase.copy(alpha = 0.16f)
        )
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Settings3DSurfaceBody),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 5.dp else 3.dp),
        border = BorderStroke(
            width = if (expanded) 1.25.dp else 1.dp,
            color = Feature3DGoldBorder.copy(alpha = if (expanded) 0.62f else 0.38f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_section_$sectionId")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Luxury full-bleed 3D section header banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 82.dp)
                    .background(Feature3DEmeraldBase)
                    .clickable(onClick = onToggleExpand)
                    .semantics { heading() }
                    .testTag("settings_header_$sectionId")
            ) {
                Image(
                    painter = painterResource(id = artworkRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { scaleX = if (isRtl) -1f else 1f }
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Brush.horizontalGradient(colors = headerScrimColors))
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Feature3DThumbnail(
                            artworkRes = artworkRes,
                            contentDescription = null,
                            size = 50.dp,
                            cornerRadius = 13.dp
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Feature3DEmeraldBase.copy(alpha = 0.92f))
                                .border(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.85f), CircleShape)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = Feature3DGoldAccent,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (summary.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = Feature3DGoldAccent.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Feature3DEmeraldBase.copy(alpha = 0.72f))
                            .border(0.9.dp, Feature3DGoldBorder.copy(alpha = 0.60f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (expanded) "Collapse" else "Expand",
                            tint = Feature3DGoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (reducedMotion) {
                if (expanded) {
                    HorizontalDivider(color = Feature3DGoldBorder.copy(alpha = 0.28f))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Settings3DSurfaceBody)
                            .padding(14.dp),
                        content = content
                    )
                }
            } else {
                AnimatedVisibility(visible = expanded) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = Feature3DGoldBorder.copy(alpha = 0.28f))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Settings3DSurfaceBody)
                                .padding(14.dp),
                            content = content
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SettingsSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTestTag: String,
    enabled: Boolean = true
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = Settings3DSurfaceTile.copy(alpha = 0.78f),
        border = BorderStroke(0.75.dp, Feature3DGoldBorder.copy(alpha = if (checked && enabled) 0.34f else 0.16f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (enabled) Settings3DTextPrimary else Settings3DTextPrimary.copy(alpha = 0.45f)
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (enabled) Settings3DTextSecondary else Settings3DTextSecondary.copy(alpha = 0.45f)
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Feature3DEmeraldBase,
                    checkedTrackColor = Feature3DGoldBorder,
                    checkedBorderColor = Feature3DGoldAccent,
                    uncheckedThumbColor = Settings3DTextSecondary,
                    uncheckedTrackColor = Feature3DEmeraldBase,
                    uncheckedBorderColor = Feature3DGoldBorder.copy(alpha = 0.35f)
                ),
                modifier = Modifier.testTag(switchTestTag)
            )
        }
    }
}

@Composable
internal fun SettingsActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color = Feature3DGoldAccent,
    @DrawableRes artworkRes: Int? = null,
    onClick: () -> Unit,
    testTag: String
) {
    val isDanger = tint == MaterialTheme.colorScheme.error || tint == Settings3DDangerTint
    val effectiveTint = if (isDanger) Settings3DDangerTint else Feature3DGoldAccent

    if (artworkRes != null) {
        Feature3DScrimCard(
            artworkRes = artworkRes,
            contentDescription = title,
            shape = RoundedCornerShape(14.dp),
            borderAlpha = if (isDanger) 0.55f else 0.38f,
            elevation = 2.dp,
            scrimStartAlpha = 0.90f,
            scrimMidAlpha = 0.74f,
            scrimEndAlpha = 0.24f,
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp)
            ) {
                Feature3DThumbnail(
                    artworkRes = artworkRes,
                    contentDescription = null,
                    size = 40.dp,
                    cornerRadius = 10.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isDanger) Settings3DDangerTint else Color.White
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Settings3DTextSecondary
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = effectiveTint.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    } else {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(13.dp),
            color = Settings3DSurfaceTile.copy(alpha = 0.85f),
            border = BorderStroke(
                width = 0.85.dp,
                color = if (isDanger) Settings3DDangerTint.copy(alpha = 0.45f) else Feature3DGoldBorder.copy(alpha = 0.28f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Feature3DEmeraldBase)
                        .border(0.8.dp, effectiveTint.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = effectiveTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isDanger) Settings3DDangerTint else Settings3DTextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Settings3DTextSecondary
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = effectiveTint.copy(alpha = 0.75f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
internal fun Settings3DOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(
                if (selected) {
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF15533E),
                            Color(0xFF0E3B2C)
                        )
                    )
                } else {
                    Brush.horizontalGradient(
                        listOf(
                            Settings3DSurfaceTile.copy(alpha = 0.72f),
                            Settings3DSurfaceTile.copy(alpha = 0.56f)
                        )
                    )
                }
            )
            .border(
                width = if (selected) 1.25.dp else 0.75.dp,
                color = if (selected) Feature3DGoldBorder else Feature3DGoldBorder.copy(alpha = 0.18f),
                shape = shape
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            val activeLang = LocalAppSettings.current.language
            Text(
                text = title,
                style = com.example.ui.theme.adaptiveUrduTextStyle(
                    text = title,
                    base = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    activeLanguage = activeLang
                ),
                color = if (selected) Feature3DGoldAccent else Settings3DTextPrimary
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) Color.White.copy(alpha = 0.88f) else Settings3DTextSecondary
                )
            }
        }
        if (selected) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Feature3DGoldBorder)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = title,
                    tint = Feature3DEmeraldBase,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
internal fun SettingsFieldLabel(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Feature3DGoldBorder)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = Feature3DGoldAccent
        )
    }
}

@Composable
internal fun Settings3DDivider() {
    HorizontalDivider(
        color = Feature3DGoldBorder.copy(alpha = 0.22f),
        modifier = Modifier.padding(vertical = 10.dp)
    )
}
