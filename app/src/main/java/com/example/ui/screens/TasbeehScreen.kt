package com.example.ui.screens

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.TasbeehDhikr
import com.example.data.model.TasbeehHistoryItem
import com.example.data.repository.TasbeehRepository
import com.example.localization.AppLocalization
import com.example.ui.components.Feature3DEmeraldBase
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.Feature3DScrimCard
import com.example.ui.components.Feature3DThumbnail
import com.example.ui.components.NoorTopBar
import com.example.ui.theme.QuranNaskhFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val TasbeehStageDeep = Color(0xFF03140E)
private val TasbeehGlassSurface = Color(0xCC07241A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbeehScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { TasbeehRepository(context) }

    val currentCount by repository.currentCount.collectAsStateWithLifecycle()
    val currentTarget by repository.currentTarget.collectAsStateWithLifecycle()
    val currentRounds by repository.currentRounds.collectAsStateWithLifecycle()
    val selectedDhikrId by repository.selectedDhikrId.collectAsStateWithLifecycle()
    val soundEnabled by repository.soundEnabled.collectAsStateWithLifecycle()
    val vibrationEnabled by repository.vibrationEnabled.collectAsStateWithLifecycle()
    val keepScreenOn by repository.keepScreenOn.collectAsStateWithLifecycle()
    val todayTotal by repository.todayTotal.collectAsStateWithLifecycle()
    val todayCompletedTargets by repository.todayCompletedTargets.collectAsStateWithLifecycle()
    val allTimeTotal by repository.allTimeTotal.collectAsStateWithLifecycle()
    val history by repository.history.collectAsStateWithLifecycle()
    val dhikrBreakdown by repository.dhikrBreakdown.collectAsStateWithLifecycle()
    val customDhikrs by repository.customDhikrs.collectAsStateWithLifecycle()

    val allDhikrs = remember(customDhikrs) { repository.getAllDhikrs() }
    val activeDhikr = remember(selectedDhikrId, customDhikrs) { repository.getSelectedDhikr() }

    // Dialog & Sheet States
    var showResetDialog by remember { mutableStateOf(false) }
    var showTargetReachedDialog by remember { mutableStateOf(false) }
    var showDhikrPickerSheet by remember { mutableStateOf(false) }
    var showCustomTargetDialog by remember { mutableStateOf(false) }
    var showCustomDhikrDialog by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showStatsSheet by remember { mutableStateOf(false) }
    var itemToDeleteHistory by remember { mutableStateOf<TasbeehHistoryItem?>(null) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }

    // Tap Animation & Accidental Double-Tap Debouncer
    var buttonScale by remember { mutableFloatStateOf(1f) }
    val animatedScale by animateFloatAsState(
        targetValue = buttonScale,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 800f),
        label = "tasbeeh_scale"
    )
    var lastTapTimestamp by remember { mutableLongStateOf(0L) }

    // Screen Awake (Keep Screen On)
    val view = LocalView.current
    DisposableEffect(keepScreenOn) {
        view.keepScreenOn = keepScreenOn
        onDispose {
            view.keepScreenOn = false
        }
    }

    // Audio & Haptic Feedback Helpers
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }

    fun playFeedback(isTargetCompleted: Boolean = false) {
        // Sound
        if (soundEnabled) {
            try {
                audioManager?.playSoundEffect(AudioManager.FX_KEY_CLICK)
            } catch (_: Exception) {}
        }

        // Vibration
        if (vibrationEnabled) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                    val vibrator = vibratorManager?.defaultVibrator
                    if (isTargetCompleted) {
                        vibrator?.vibrate(
                            VibrationEffect.createWaveform(longArrayOf(0, 70, 70, 100), -1)
                        )
                    } else {
                        vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                    if (isTargetCompleted) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 70, 70, 100), -1))
                        } else {
                            @Suppress("DEPRECATION")
                            vibrator?.vibrate(120)
                        }
                    } else {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            vibrator?.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
                        } else {
                            @Suppress("DEPRECATION")
                            vibrator?.vibrate(35)
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    // Counting Action (One Tap increases by 1)
    fun onCountTap() {
        val now = System.currentTimeMillis()
        if (now - lastTapTimestamp < 65) return // Prevent accidental double taps
        lastTapTimestamp = now

        buttonScale = 0.94f
        val reached = repository.increment()
        playFeedback(isTargetCompleted = reached)
        buttonScale = 1f

        if (reached) {
            showTargetReachedDialog = true
        }
    }

    Scaffold(
        topBar = {
            NoorTopBar(
                title = AppLocalization.get("tasbeeh", language),
                language = language,
                onBackClick = onBack,
                actions = {
                    // Sound Toggle
                    IconButton(
                        onClick = { repository.toggleSound() },
                        modifier = Modifier.testTag("tasbeeh_sound_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Toggle Sound",
                            tint = if (soundEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }

                    // Vibration Toggle
                    IconButton(
                        onClick = { repository.toggleVibration() },
                        modifier = Modifier.testTag("tasbeeh_vibration_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (vibrationEnabled) Icons.Default.Vibration else Icons.Default.Smartphone,
                            contentDescription = "Toggle Vibration",
                            tint = if (vibrationEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }

                    // Statistics Button
                    IconButton(
                        onClick = { showStatsSheet = true },
                        modifier = Modifier.testTag("tasbeeh_stats_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = "Statistics",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // History Button
                    IconButton(
                        onClick = { showHistorySheet = true },
                        modifier = Modifier.testTag("tasbeeh_history_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "History",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Reset Button
                    IconButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.testTag("reset_tasbeeh_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Counter",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(TasbeehStageDeep)
        ) {
            // Subtle 3D Tasbeeh ambient backdrop behind the working arena
            Image(
                painter = painterResource(id = R.drawable.img_btn_tasbeeh_3d),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.16f,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xD903140E),
                                Color(0xB8051E15),
                                Color(0xEE03120D)
                            )
                        )
                    )
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // 1. Selected Zikr Display Card with Context-Matched 3D Artwork
                val activeDhikrArt = remember(activeDhikr.id, activeDhikr.translit, activeDhikr.arabic) {
                    MoreFeaturesVisualThemeResolver.resolveTasbeehArtwork("${activeDhikr.id} ${activeDhikr.translit} ${activeDhikr.arabic}")
                }
                Feature3DScrimCard(
                    artworkRes = activeDhikrArt,
                    contentDescription = activeDhikr.translit,
                    shape = RoundedCornerShape(20.dp),
                    borderAlpha = 0.65f,
                    elevation = 6.dp,
                    scrimStartAlpha = 0.88f,
                    scrimMidAlpha = 0.78f,
                    scrimEndAlpha = 0.35f,
                    onClick = { showDhikrPickerSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tasbeeh_dhikr_card")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        // Arabic Zikr Text in Verified Naskh Script
                        Text(
                            text = activeDhikr.arabic,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = QuranNaskhFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (activeDhikr.arabic.length > 40) 22.sp else 28.sp,
                                lineHeight = if (activeDhikr.arabic.length > 40) 34.sp else 40.sp
                            ),
                            color = Feature3DGoldAccent,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = activeDhikr.translit,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        val meaningText = when (language) {
                            AppLanguage.URDU -> activeDhikr.meaningUrdu
                            AppLanguage.HINDI -> activeDhikr.meaningHindi
                            AppLanguage.ARABIC -> activeDhikr.arabic
                            AppLanguage.ENGLISH -> activeDhikr.meaningEn
                        }
                        Text(
                            text = meaningText,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Change Zikr Pill
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.65f)),
                            modifier = Modifier.clickable { showDhikrPickerSheet = true }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = null,
                                    tint = Feature3DGoldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = AppLocalization.get("change_dhikr", language),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Feature3DGoldAccent
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2. 3D Emerald-Gold Target, Round & Today Stats Pill Row
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Target Pill (Clickable to change target)
                    Surface(
                        onClick = { showCustomTargetDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        color = TasbeehGlassSurface,
                        border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.6f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.testTag("tasbeeh_target_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.GpsFixed,
                                contentDescription = null,
                                tint = Feature3DGoldAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${AppLocalization.get("target", language)}: $currentTarget",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    // Round Badge
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = TasbeehGlassSurface,
                        border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.42f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.testTag("tasbeeh_rounds_pill")
                    ) {
                        Text(
                            text = "${AppLocalization.get("rounds", language)}: ${currentRounds + 1}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Feature3DGoldAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    // Today's Total Badge
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = TasbeehGlassSurface,
                        border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.6f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.testTag("tasbeeh_today_pill")
                    ) {
                        Text(
                            text = "${AppLocalization.get("today_total", language)}: $todayTotal",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // 3. 3D Sculpted Jeweled Beaded Digital Tasbeeh Counter Dial
                val progressFraction = remember(currentCount, currentTarget) {
                    if (currentTarget > 0) {
                        (currentCount.toFloat() / currentTarget.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(274.dp)
                        .scale(animatedScale)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true, radius = 137.dp, color = Feature3DGoldBorder),
                            onClick = { onCountTap() }
                        )
                        .testTag("tasbeeh_tap_button")
                ) {
                    // Sculpted 3D Metallic Gold Bezel + 33 Orbiting 3D Spherical Beads
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxRadius = size.minDimension / 2f

                        // Outer soft ambient golden aura
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0x44E5C158),
                                    Color(0x18135A40),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = maxRadius
                            ),
                            radius = maxRadius,
                            center = center
                        )

                        // Sculpted outer metallic gold ring bezel
                        val outerRingRadius = maxRadius - 5.dp.toPx()
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFF7B5A12),
                                    Color(0xFFFFEEAC),
                                    Color(0xFFCFA030),
                                    Color(0xFF5D420C),
                                    Color(0xFFE5C158),
                                    Color(0xFFFFEEAC),
                                    Color(0xFF7B5A12)
                                ),
                                center = center
                            ),
                            radius = outerRingRadius,
                            center = center,
                            style = Stroke(width = 4.dp.toPx())
                        )

                        // Recessed dark-emerald bead channel
                        val beadOrbitRadius = maxRadius - 19.dp.toPx()
                        drawCircle(
                            color = Color(0xFF041711),
                            radius = beadOrbitRadius,
                            center = center,
                            style = Stroke(width = 24.dp.toPx())
                        )

                        // Subtle golden progress glow trail inside channel
                        if (progressFraction > 0f) {
                            val arcDiam = beadOrbitRadius * 2f
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(
                                        Color(0x66D4AF37),
                                        Color(0xCCFFE599),
                                        Color(0x66D4AF37)
                                    )
                                ),
                                startAngle = -90f,
                                sweepAngle = progressFraction * 360f,
                                useCenter = false,
                                topLeft = Offset(center.x - beadOrbitRadius, center.y - beadOrbitRadius),
                                size = Size(arcDiam, arcDiam),
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        // 33 Sculpted 3D Spherical Beads around perimeter
                        val totalBeads = 33
                        val filledBeads = (progressFraction * totalBeads).roundToInt().coerceIn(0, totalBeads)
                        val activeBeadIdx = if (currentCount > 0) ((currentCount - 1) % totalBeads) else -1
                        val baseBeadRadius = 7.4.dp.toPx()

                        for (i in 0 until totalBeads) {
                            val angleRad = ((-90.0 + (i * (360.0 / totalBeads))) * PI / 180.0)
                            val bx = center.x + (beadOrbitRadius * cos(angleRad)).toFloat()
                            val by = center.y + (beadOrbitRadius * sin(angleRad)).toFloat()
                            val beadCenter = Offset(bx, by)
                            val isFilled = i < filledBeads
                            val isActive = i == activeBeadIdx
                            val r = if (isActive) baseBeadRadius * 1.18f else baseBeadRadius

                            // Bead drop shadow for real 3D lift
                            drawCircle(
                                color = Color(0x99000000),
                                radius = r,
                                center = Offset(bx + 1.5.dp.toPx(), by + 2.dp.toPx())
                            )

                            // Active bead glowing halo
                            if (isActive) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color(0xAAFFE599), Color.Transparent),
                                        center = beadCenter,
                                        radius = r * 1.95f
                                    ),
                                    radius = r * 1.95f,
                                    center = beadCenter
                                )
                            }

                            // 3D Spherical shading (light from top-left)
                            val lightCenter = Offset(bx - r * 0.32f, by - r * 0.34f)
                            val beadBrush = if (isFilled || isActive) {
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFF8D6),
                                        Color(0xFFE5C158),
                                        Color(0xFF8A6212)
                                    ),
                                    center = lightCenter,
                                    radius = r * 1.45f
                                )
                            } else {
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF34A07A),
                                        Color(0xFF0E513B),
                                        Color(0xFF031D15)
                                    ),
                                    center = lightCenter,
                                    radius = r * 1.45f
                                )
                            }
                            drawCircle(
                                brush = beadBrush,
                                radius = r,
                                center = beadCenter
                            )

                            // Specular glass highlight pinpoint
                            drawCircle(
                                color = Color.White.copy(alpha = if (isFilled || isActive) 0.85f else 0.48f),
                                radius = r * 0.24f,
                                center = Offset(bx - r * 0.32f, by - r * 0.34f)
                            )
                        }
                    }

                    // 3D Domed Emerald-Jade Center Medallion
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(200.dp)
                            .shadow(14.dp, CircleShape, ambientColor = Color.Black, spotColor = Color.Black)
                            .clip(CircleShape)
                            .background(Feature3DEmeraldBase)
                            .border(
                                width = 2.4.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFFFEEAA),
                                        Feature3DGoldBorder,
                                        Color(0xFF7A5912),
                                        Feature3DGoldBorder
                                    )
                                ),
                                shape = CircleShape
                            )
                    ) {
                        // Subtle 3D Tasbeeh artwork inside medallion
                        Image(
                            painter = painterResource(id = R.drawable.img_btn_tasbeeh_3d),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.28f,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Domed 3D emerald radial lighting
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xB8146348),
                                            Color(0xD8083324),
                                            Color(0xF5031710)
                                        ),
                                        center = Offset(180f, 140f),
                                        radius = 420f
                                    )
                                )
                        )
                        // Subtle upper glass dome sheen
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .height(68.dp)
                                .align(Alignment.TopCenter)
                                .padding(top = 8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.16f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp)
                        ) {
                            // Round & Percentage Badge
                            Text(
                                text = "${(progressFraction * 100).toInt()}% • ${AppLocalization.get("rounds", language)} ${currentRounds + 1}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Feature3DGoldAccent
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            // Embossed 3D Golden Digital Number
                            AnimatedContent(
                                targetState = currentCount,
                                label = "counter_number"
                            ) { countValue ->
                                Text(
                                    text = countValue.toString(),
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontSize = 58.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        shadow = Shadow(
                                            color = Color(0xCC000000),
                                            offset = Offset(0f, 4f),
                                            blurRadius = 10f
                                        )
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Target Subtitle
                            Text(
                                text = "/ $currentTarget",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Feature3DGoldAccent.copy(alpha = 0.88f)
                            )

                            Spacer(modifier = Modifier.height(7.dp))

                            // TAP TO COUNT 3D Gold-Rimmed Pill
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0x9906241A),
                                border = BorderStroke(0.9.dp, Feature3DGoldBorder.copy(alpha = 0.72f))
                            ) {
                                Text(
                                    text = AppLocalization.get("tap_to_count", language),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Feature3DGoldAccent,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // 4. 3D Sculpted Metallic Physical Controls Toolbar (Undo, Big 3D Gold +, Save Session)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // 3D Beveled Undo Button
                    IconButton(
                        onClick = {
                            repository.undo()
                            playFeedback(false)
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF14523C), Color(0xFF061E16))
                                )
                            )
                            .border(1.2.dp, Feature3DGoldBorder.copy(alpha = 0.65f), CircleShape)
                            .testTag("tasbeeh_undo_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Undo",
                            tint = Feature3DGoldAccent
                        )
                    }

                    Spacer(modifier = Modifier.width(24.dp))

                    // Prominent 3D Sculpted Metallic Gold Tap Orb
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(76.dp)
                            .shadow(12.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFF4C2),
                                        Color(0xFFE5C158),
                                        Color(0xFFA67818)
                                    ),
                                    center = Offset(54f, 46f),
                                    radius = 155f
                                )
                            )
                            .border(
                                width = 2.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFFFFF8DC), Color(0xFF8A6212))
                                ),
                                shape = CircleShape
                            )
                            .clickable(onClick = { onCountTap() })
                            .testTag("tasbeeh_plus_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Count +1",
                            tint = Feature3DEmeraldBase,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(24.dp))

                    // 3D Beveled Save Session to History Button
                    IconButton(
                        onClick = {
                            if (currentCount > 0) {
                                repository.saveHistorySession(isCompleted = currentCount >= currentTarget)
                                android.widget.Toast.makeText(context, "Session saved to history", android.widget.Toast.LENGTH_SHORT).show()
                            } else {
                                android.widget.Toast.makeText(context, "Count is at zero", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF14523C), Color(0xFF061E16))
                                )
                            )
                            .border(1.2.dp, Feature3DGoldBorder.copy(alpha = 0.65f), CircleShape)
                            .testTag("tasbeeh_save_session_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = "Save Session",
                            tint = Feature3DGoldAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 5. 3D Emerald-Gold Target Selector Row (33, 34, 99, 100, 500, 1000, Custom)
                val tasbeehChipColors = FilterChipDefaults.filterChipColors(
                    containerColor = TasbeehGlassSurface,
                    labelColor = Color.White,
                    selectedContainerColor = Feature3DGoldBorder,
                    selectedLabelColor = Feature3DEmeraldBase
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                ) {
                    val targets = listOf(33, 34, 99, 100, 500, 1000)
                    items(targets) { tgt ->
                        val isSelectedTarget = currentTarget == tgt
                        FilterChip(
                            selected = isSelectedTarget,
                            onClick = {
                                // User changes target without losing current count
                                repository.setTarget(tgt)
                            },
                            label = {
                                Text(
                                    text = "$tgt",
                                    fontWeight = if (isSelectedTarget) FontWeight.ExtraBold else FontWeight.SemiBold
                                )
                            },
                            colors = tasbeehChipColors,
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelectedTarget,
                                borderColor = Feature3DGoldBorder.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.testTag("tasbeeh_target_chip_$tgt")
                        )
                    }
                    item {
                        AssistChip(
                            onClick = { showCustomTargetDialog = true },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = Feature3DGoldAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = AppLocalization.get("custom_target", language),
                                    color = Feature3DGoldAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = TasbeehGlassSurface
                            ),
                            border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.55f)),
                            modifier = Modifier.testTag("tasbeeh_custom_target_chip")
                        )
                    }
                }

                // 6. Quick Screen Awake Toggle Pill at bottom
                Surface(
                    onClick = { repository.toggleKeepScreenOn() },
                    shape = RoundedCornerShape(14.dp),
                    color = if (keepScreenOn) Color(0xCC114A35) else TasbeehGlassSurface,
                    border = BorderStroke(
                        1.dp,
                        if (keepScreenOn) Feature3DGoldBorder else Feature3DGoldBorder.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = if (keepScreenOn) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = if (keepScreenOn) Feature3DGoldAccent else Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${AppLocalization.get("screen_awake", language)}: ${if (keepScreenOn) "ON" else "OFF"}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (keepScreenOn) Feature3DGoldAccent else Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }

        // --- DIALOGS AND BOTTOM SHEETS ---

        // A. Reset Confirmation Dialog
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text(AppLocalization.get("reset", language)) },
                text = { Text("Are you sure you want to reset current count to 0? (Daily statistics will remain saved)") },
                confirmButton = {
                    TextButton(onClick = {
                        repository.reset()
                        showResetDialog = false
                    }) {
                        Text(AppLocalization.get("reset", language), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
                }
            )
        }

        // B. Target Reached Celebration Dialog
        if (showTargetReachedDialog) {
            AlertDialog(
                onDismissRequest = { showTargetReachedDialog = false },
                icon = {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                },
                title = {
                    Text(
                        text = AppLocalization.get("target_completed", language),
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = activeDhikr.arabic,
                            fontFamily = QuranNaskhFontFamily,
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Target of $currentTarget completed! (Total rounds: $currentRounds)",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        if (activeDhikr.virtueOrHadith.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            ) {
                                Text(
                                    text = activeDhikr.virtueOrHadith,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        repository.saveHistorySession(isCompleted = true)
                        repository.nextRound()
                        showTargetReachedDialog = false
                    }) {
                        Text("Next Round")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showTargetReachedDialog = false }) {
                        Text("Continue Counting")
                    }
                }
            )
        }

        // C. Select Zikr Bottom Sheet (All 9 Presets + Custom Dhikrs)
        if (showDhikrPickerSheet) {
            ModalBottomSheet(
                onDismissRequest = { showDhikrPickerSheet = false },
                containerColor = Feature3DEmeraldBase,
                contentColor = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Preset & Custom Zikr",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Feature3DGoldAccent
                        )
                        Button(
                            onClick = {
                                showDhikrPickerSheet = false
                                showCustomDhikrDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Feature3DGoldBorder,
                                contentColor = Feature3DEmeraldBase
                            )
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = AppLocalization.get("add_custom_dhikr", language),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(allDhikrs) { dhikr ->
                            val isSelected = dhikr.id == selectedDhikrId
                            val artRes = MoreFeaturesVisualThemeResolver.resolveTasbeehArtwork("${dhikr.id} ${dhikr.translit} ${dhikr.arabic}")
                            Feature3DScrimCard(
                                artworkRes = artRes,
                                contentDescription = dhikr.translit,
                                shape = RoundedCornerShape(16.dp),
                                borderAlpha = if (isSelected) 0.95f else 0.42f,
                                scrimStartAlpha = 0.93f,
                                scrimMidAlpha = 0.84f,
                                scrimEndAlpha = 0.42f,
                                onClick = {
                                    repository.selectDhikr(dhikr)
                                    showDhikrPickerSheet = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    Feature3DThumbnail(
                                        artworkRes = artRes,
                                        contentDescription = dhikr.translit,
                                        size = 48.dp,
                                        cornerRadius = 12.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dhikr.arabic,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = QuranNaskhFontFamily,
                                                fontSize = 20.sp
                                            ),
                                            color = Feature3DGoldAccent
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = dhikr.translit,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                        val m = when (language) {
                                            AppLanguage.URDU -> dhikr.meaningUrdu
                                            AppLanguage.HINDI -> dhikr.meaningHindi
                                            AppLanguage.ARABIC -> dhikr.arabic
                                            AppLanguage.ENGLISH -> dhikr.meaningEn
                                        }
                                        Text(
                                            text = m,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.78f)
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = Feature3DGoldAccent,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(28.dp))
                        }
                    }
                }
            }
        }

        // D. Custom Target Input Dialog
        if (showCustomTargetDialog) {
            var inputTarget by remember { mutableStateOf(currentTarget.toString()) }
            AlertDialog(
                onDismissRequest = { showCustomTargetDialog = false },
                title = { Text(AppLocalization.get("custom_target", language)) },
                text = {
                    Column {
                        Text("Enter your desired counting target (e.g. 33, 100, 500, 1000):")
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = inputTarget,
                            onValueChange = { inputTarget = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Target count") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val num = inputTarget.toIntOrNull()
                        if (num != null && num > 0) {
                            repository.setTarget(num)
                        }
                        showCustomTargetDialog = false
                    }) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCustomTargetDialog = false }) { Text("Cancel") }
                }
            )
        }

        // E. Add Custom Zikr Dialog
        if (showCustomDhikrDialog) {
            var customArabic by remember { mutableStateOf("") }
            var customTranslit by remember { mutableStateOf("") }
            var customMeaning by remember { mutableStateOf("") }
            var customTargetText by remember { mutableStateOf("33") }

            AlertDialog(
                onDismissRequest = { showCustomDhikrDialog = false },
                title = { Text(AppLocalization.get("add_custom_dhikr", language)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = customArabic,
                            onValueChange = { customArabic = it },
                            label = { Text("Arabic Text") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = customTranslit,
                            onValueChange = { customTranslit = it },
                            label = { Text("Title / Transliteration") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = customMeaning,
                            onValueChange = { customMeaning = it },
                            label = { Text("Meaning / Translation") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = customTargetText,
                            onValueChange = { customTargetText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Recommended Target (e.g. 33)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (customArabic.isNotBlank() || customTranslit.isNotBlank()) {
                            val tgt = customTargetText.toIntOrNull() ?: 33
                            repository.addCustomDhikr(
                                arabic = if (customArabic.isNotBlank()) customArabic else customTranslit,
                                translit = if (customTranslit.isNotBlank()) customTranslit else "Custom Zikr",
                                meaning = customMeaning,
                                defaultTarget = tgt
                            )
                        }
                        showCustomDhikrDialog = false
                    }) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCustomDhikrDialog = false }) { Text("Cancel") }
                }
            )
        }

        // F. Statistics Bottom Sheet
        if (showStatsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showStatsSheet = false },
                containerColor = Feature3DEmeraldBase,
                contentColor = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = AppLocalization.get("statistics", language),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Feature3DGoldAccent
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // 3D Summary Stats Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Feature3DScrimCard(
                            artworkRes = R.drawable.img_btn_tasbeeh_3d,
                            contentDescription = AppLocalization.get("today_total", language),
                            shape = RoundedCornerShape(16.dp),
                            borderAlpha = 0.6f,
                            scrimStartAlpha = 0.92f,
                            scrimMidAlpha = 0.84f,
                            scrimEndAlpha = 0.45f,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = AppLocalization.get("today_total", language),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$todayTotal",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Feature3DGoldAccent
                                )
                            }
                        }

                        Feature3DScrimCard(
                            artworkRes = R.drawable.img_btn_tasbeeh_3d,
                            contentDescription = "Completed Targets",
                            shape = RoundedCornerShape(16.dp),
                            borderAlpha = 0.6f,
                            scrimStartAlpha = 0.92f,
                            scrimMidAlpha = 0.84f,
                            scrimEndAlpha = 0.45f,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Completed Targets",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$todayCompletedTargets",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Feature3DGoldAccent
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3D All-Time Grand Total
                    Feature3DScrimCard(
                        artworkRes = R.drawable.img_btn_tasbeeh_3d,
                        contentDescription = AppLocalization.get("all_time_total", language),
                        shape = RoundedCornerShape(16.dp),
                        borderAlpha = 0.65f,
                        scrimStartAlpha = 0.93f,
                        scrimMidAlpha = 0.84f,
                        scrimEndAlpha = 0.45f,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Column {
                                Text(
                                    text = AppLocalization.get("all_time_total", language),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "All recorded Tasbeeh on device",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                            }
                            Text(
                                text = "$allTimeTotal",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = Feature3DGoldAccent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Zikr-wise Breakdown",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Feature3DGoldAccent
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (dhikrBreakdown.isEmpty()) {
                        Text(
                            text = "No recitations recorded yet. Start tapping to view breakdown.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.75f),
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(dhikrBreakdown.toList()) { (title, count) ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = TasbeehGlassSurface,
                                    border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = "$count",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Feature3DGoldAccent
                                        )
                                    }
                                }
                            }
                            item { Spacer(modifier = Modifier.height(24.dp)) }
                        }
                    }
                }
            }
        }

        // G. History Bottom Sheet
        if (showHistorySheet) {
            ModalBottomSheet(
                onDismissRequest = { showHistorySheet = false },
                containerColor = Feature3DEmeraldBase,
                contentColor = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = AppLocalization.get("history", language),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Feature3DGoldAccent
                        )
                        if (history.isNotEmpty()) {
                            TextButton(onClick = { showClearHistoryDialog = true }) {
                                Text("Clear All", color = Color(0xFFFCA5A5))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (history.isEmpty()) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = Feature3DGoldBorder.copy(alpha = 0.45f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No saved Tasbeeh sessions yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Tap the bookmark icon to save your current counting session.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.72f),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(history, key = { it.id }) { item ->
                                val dateStr = remember(item.timestamp) {
                                    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(item.timestamp))
                                }
                                Feature3DScrimCard(
                                    artworkRes = R.drawable.img_btn_tasbeeh_3d,
                                    contentDescription = item.dhikrTitle,
                                    shape = RoundedCornerShape(14.dp),
                                    borderAlpha = 0.45f,
                                    scrimStartAlpha = 0.93f,
                                    scrimMidAlpha = 0.85f,
                                    scrimEndAlpha = 0.45f,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.dhikrArabic,
                                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = QuranNaskhFontFamily),
                                                color = Feature3DGoldAccent
                                            )
                                            Text(
                                                text = item.dhikrTitle,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White
                                            )
                                            Text(
                                                text = "$dateStr • Count: ${item.count} / ${item.target}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.78f)
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (item.isTargetCompleted) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Feature3DGoldBorder.copy(alpha = 0.22f),
                                                    border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.65f))
                                                ) {
                                                    Text(
                                                        text = "Completed",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = Feature3DGoldAccent,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(6.dp))
                                            }

                                            IconButton(
                                                onClick = { itemToDeleteHistory = item },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete record",
                                                    tint = Color(0xFFFCA5A5),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                Spacer(modifier = Modifier.height(28.dp))
                            }
                        }
                    }
                }
            }
        }

        // H. Delete Single History Item Confirmation
        if (itemToDeleteHistory != null) {
            val item = itemToDeleteHistory!!
            AlertDialog(
                onDismissRequest = { itemToDeleteHistory = null },
                title = { Text("Delete History Record?") },
                text = { Text("Delete session for '${item.dhikrTitle}' (${item.count} counts)?") },
                confirmButton = {
                    TextButton(onClick = {
                        repository.deleteHistoryItem(item.id)
                        itemToDeleteHistory = null
                    }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { itemToDeleteHistory = null }) { Text("Cancel") }
                }
            )
        }

        // I. Clear All History Confirmation
        if (showClearHistoryDialog) {
            AlertDialog(
                onDismissRequest = { showClearHistoryDialog = false },
                title = { Text("Clear All History?") },
                text = { Text("Are you sure you want to permanently clear all saved Tasbeeh sessions?") },
                confirmButton = {
                    TextButton(onClick = {
                        repository.clearAllHistory()
                        showClearHistoryDialog = false
                    }) {
                        Text("Clear All", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearHistoryDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}
