package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.R
import com.example.data.live.HarameynLiveSources
import com.example.data.live.LiveConnectionPhase
import com.example.data.live.LivePlayerTransport
import com.example.data.model.AppLanguage
import com.example.data.repository.HarameynLocation
import com.example.localization.AppLocalization
import com.example.ui.components.Feature3DEmeraldBase
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.Feature3DScrimCard
import com.example.ui.components.InAppHlsLivePlayer
import com.example.ui.components.InAppYouTubeLivePlayer
import com.example.ui.components.InAppYouTubePlayer
import com.example.ui.components.NoorTopBar
import com.example.ui.viewmodel.LiveStreamViewModel

private val LiveDeepEmeraldBg = Color(0xFF041510)
private val LiveGlassEmerald = Color(0xCC0A2A1F)

@Composable
fun LiveStreamScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    viewModel: LiveStreamViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DisposableEffect(viewModel) {
        viewModel.onScreenAttached()
        onDispose { viewModel.onScreenDisposed() }
    }

    val selectedLocation = uiState.selectedLocation
    val selectedChannelIndex = if (selectedLocation == HarameynLocation.MAKKAH) 0 else 1

    val activeNightArt = if (selectedLocation == HarameynLocation.MAKKAH) {
        R.drawable.img_hdr_makkah_haram_night
    } else {
        R.drawable.img_hdr_madinah_night_panorama
    }

    Scaffold(
        topBar = {
            NoorTopBar(
                title = AppLocalization.get("live_stream", language),
                language = language,
                onBackClick = onBack,
                actions = {
                    IconButton(
                        onClick = { viewModel.retryAllSources() },
                        modifier = Modifier
                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("reload_stream_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = AppLocalization.get("retry", language)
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
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            LiveDeepEmeraldBg,
                            Feature3DEmeraldBase,
                            Color(0xFF03100C)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // 3D Makkah & Madinah Official Channel Switcher Cards
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Harameyn3DChannelCard(
                        title = AppLocalization.get("live_tab_makkah", language),
                        artworkRes = R.drawable.img_hdr_makkah_kaaba_golden,
                        selected = selectedChannelIndex == 0,
                        isLiveActive = selectedChannelIndex == 0 && uiState.phase == LiveConnectionPhase.LIVE,
                        onClick = { viewModel.selectLocation(HarameynLocation.MAKKAH) },
                        modifier = Modifier
                            .weight(1f)
                            .semantics { selected = selectedChannelIndex == 0 }
                            .testTag("tab_live_makkah")
                    )
                    Harameyn3DChannelCard(
                        title = AppLocalization.get("live_tab_madinah", language),
                        artworkRes = R.drawable.img_hdr_madinah_green_dome_dawn,
                        selected = selectedChannelIndex == 1,
                        isLiveActive = selectedChannelIndex == 1 && uiState.phase == LiveConnectionPhase.LIVE,
                        onClick = { viewModel.selectLocation(HarameynLocation.MADINAH) },
                        modifier = Modifier
                            .weight(1f)
                            .semantics { selected = selectedChannelIndex == 1 }
                            .testTag("tab_live_madinah")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Single Active Player Slot (NEVER mounts two players simultaneously)
                val activeRecorded = uiState.selectedRecordedVideo
                val activeLiveSource = uiState.activeSource
                val activeToken = uiState.attemptToken

                if (activeRecorded != null) {
                    // User explicitly chose a recorded upload -> clearly badged NOT LIVE
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LiveGlassEmerald,
                        border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recorded_not_live_banner")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Feature3DGoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${AppLocalization.get("live_recorded_badge", language)}: ${activeRecorded.title}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { viewModel.returnToLiveBroadcast() },
                                modifier = Modifier.testTag("return_to_live_btn")
                            ) {
                                Text(
                                    text = AppLocalization.get("live_return_to_live", language),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Feature3DGoldAccent
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Harameyn3DPlayerFrame(
                        backdropRes = activeNightArt,
                        testTagName = "embedded_recorded_harameyn_player"
                    ) {
                        key(activeRecorded.id, uiState.sessionNonce) {
                            InAppYouTubePlayer(
                                videoId = activeRecorded.id,
                                modifier = Modifier.fillMaxSize(),
                                autoplay = true,
                                language = language
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                } else if (activeLiveSource != null) {
                    val playerTag = if (uiState.phase == LiveConnectionPhase.LIVE) {
                        "embedded_live_player"
                    } else {
                        "connecting_live_player"
                    }
                    Harameyn3DPlayerFrame(
                        backdropRes = activeNightArt,
                        testTagName = playerTag
                    ) {
                        key(
                            selectedLocation,
                            activeLiveSource.config.id,
                            activeToken,
                            uiState.sessionNonce
                        ) {
                            when (activeLiveSource.transport) {
                                LivePlayerTransport.HLS_NATIVE -> {
                                    val hlsUrl = activeLiveSource.hlsStreamUrl.orEmpty()
                                    InAppHlsLivePlayer(
                                        hlsUrl = hlsUrl,
                                        language = language,
                                        onLivePlaybackConfirmed = {
                                            viewModel.onPlayerConfirmedLive(activeToken)
                                        },
                                        onReconnecting = {
                                            viewModel.onPlayerReconnecting(activeToken)
                                        },
                                        onPlaybackFailed = { reason ->
                                            viewModel.onPlayerFailed(activeToken, reason)
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                LivePlayerTransport.YOUTUBE_VIDEO_EMBED,
                                LivePlayerTransport.YOUTUBE_CHANNEL_LIVE_EMBED -> {
                                    InAppYouTubeLivePlayer(
                                        resolvedSource = activeLiveSource,
                                        language = language,
                                        onLivePlaybackConfirmed = {
                                            viewModel.onPlayerConfirmedLive(activeToken)
                                        },
                                        onReconnecting = {
                                            viewModel.onPlayerReconnecting(activeToken)
                                        },
                                        onPlaybackFailed = { reason ->
                                            viewModel.onPlayerFailed(activeToken, reason)
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                } else {
                    // Clean 16:9 video frame placeholder while probing or when offline/unavailable
                    Harameyn3DPlayerFrame(
                        backdropRes = activeNightArt,
                        testTagName = "live_status_card"
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.72f))
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            when (uiState.phase) {
                                LiveConnectionPhase.CONNECTING,
                                LiveConnectionPhase.RECONNECTING -> {
                                    val phaseText = if (uiState.phase == LiveConnectionPhase.RECONNECTING) {
                                        AppLocalization.get("live_phase_reconnecting", language)
                                    } else {
                                        AppLocalization.get("live_phase_connecting", language)
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.testTag(
                                            if (uiState.phase == LiveConnectionPhase.RECONNECTING) {
                                                "live_phase_reconnecting_banner"
                                            } else {
                                                "live_phase_connecting_banner"
                                            }
                                        )
                                    ) {
                                        CircularProgressIndicator(
                                            color = Feature3DGoldAccent,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = phaseText,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = Color.White.copy(alpha = 0.92f),
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                LiveConnectionPhase.OFFLINE -> {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.testTag("live_phase_offline_banner")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CloudOff,
                                            contentDescription = null,
                                            tint = Color(0xFFFECACA),
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = AppLocalization.get("live_status_offline", language),
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = Color.White,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        OutlinedButton(
                                            onClick = { viewModel.retryAllSources() },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = Color(0x88062218),
                                                contentColor = Feature3DGoldAccent
                                            ),
                                            border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.7f)),
                                            modifier = Modifier
                                                .sizeIn(minHeight = 48.dp)
                                                .testTag("live_retry_btn")
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = AppLocalization.get("retry", language),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                LiveConnectionPhase.SOURCE_UNAVAILABLE -> {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.testTag("live_phase_unavailable_banner")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.WarningAmber,
                                            contentDescription = null,
                                            tint = Feature3DGoldAccent,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = AppLocalization.get("live_phase_source_unavailable", language),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedButton(
                                                onClick = { openExternalUrl(context, HarameynLiveSources.QURAN_HAYAT_PAGE_URL) },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = Color(0x88062218),
                                                    contentColor = Color.White
                                                ),
                                                border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.6f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .sizeIn(minHeight = 48.dp)
                                                    .testTag("live_open_quranhayat_btn")
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = AppLocalization.get("live_open_quranhayat", language),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { openExternalUrl(context, HarameynLiveSources.HARAMAIN_VOICE_PAGE_URL) },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = Color(0x88062218),
                                                    contentColor = Color.White
                                                ),
                                                border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.6f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .sizeIn(minHeight = 48.dp)
                                                    .testTag("live_open_haramainvoice_btn")
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = AppLocalization.get("live_open_haramainvoice", language),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                                LiveConnectionPhase.LIVE -> Unit
                            }
                        }
                    }
                }

                // Recent Recorded Uploads from Official Channel RSS (Explicitly labeled Recorded, NOT Live)
                if (uiState.recentRecordedUploads.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 4.dp, height = 18.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Feature3DGoldBorder)
                        )
                        Text(
                            text = AppLocalization.get("live_recorded_uploads_title", language),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Feature3DGoldAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    uiState.recentRecordedUploads.forEach { upload ->
                        val isSelected = uiState.selectedRecordedVideo?.id == upload.id
                        Feature3DScrimCard(
                            artworkRes = R.drawable.img_btn_live_harameyn_3d,
                            contentDescription = upload.title,
                            shape = RoundedCornerShape(16.dp),
                            borderAlpha = if (isSelected) 0.95f else 0.42f,
                            elevation = if (isSelected) 6.dp else 3.dp,
                            scrimStartAlpha = 0.93f,
                            scrimMidAlpha = 0.85f,
                            scrimEndAlpha = 0.45f,
                            onClick = { viewModel.selectRecordedVideo(upload) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("live_recorded_card_${upload.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .width(108.dp)
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(Color.Black)
                                        .border(
                                            1.dp,
                                            Feature3DGoldBorder.copy(alpha = if (isSelected) 0.9f else 0.55f),
                                            RoundedCornerShape(11.dp)
                                        )
                                ) {
                                    AsyncImage(
                                        model = upload.thumbnail,
                                        contentDescription = upload.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Feature3DEmeraldBase.copy(alpha = 0.78f))
                                            .border(1.2.dp, Feature3DGoldBorder, CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = AppLocalization.get("live_watch_recorded", language),
                                            tint = Feature3DGoldAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Feature3DGoldBorder.copy(alpha = 0.2f),
                                        border = BorderStroke(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.65f))
                                    ) {
                                        Text(
                                            text = AppLocalization.get("live_recorded_badge", language),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Feature3DGoldAccent,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = upload.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (upload.publishedDisplay.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = upload.publishedDisplay,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.72f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Harameyn3DChannelCard(
    title: String,
    @DrawableRes artworkRes: Int,
    selected: Boolean,
    isLiveActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Feature3DEmeraldBase),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) Feature3DGoldBorder else Feature3DGoldBorder.copy(alpha = 0.3f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 8.dp else 2.dp),
        modifier = modifier
            .height(92.dp)
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = artworkRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (selected) {
                                listOf(
                                    Color(0x33041912),
                                    Color(0x7A041912),
                                    Color(0xE6041912)
                                )
                            } else {
                                listOf(
                                    Color(0x99041912),
                                    Color(0xB8041912),
                                    Color(0xEE041912)
                                )
                            }
                        )
                    )
            )

            // Active status dot in top-end corner
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (isLiveActive) Color(0xFFEF4444) else Feature3DGoldAccent)
                        .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                )
            }

            Column(
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                    ),
                    color = if (selected) Feature3DGoldAccent else Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (selected) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Feature3DGoldBorder)
                    )
                }
            }
        }
    }
}

@Composable
private fun Harameyn3DPlayerFrame(
    @DrawableRes backdropRes: Int,
    testTagName: String,
    content: @Composable () -> Unit
) {
    val outerShape = RoundedCornerShape(20.dp)
    val innerShape = RoundedCornerShape(16.dp)
    Card(
        shape = outerShape,
        colors = CardDefaults.cardColors(containerColor = Feature3DEmeraldBase),
        border = BorderStroke(1.6.dp, Feature3DGoldBorder.copy(alpha = 0.72f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(248.dp)
            .testTag(testTagName)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle 3D Harameyn bezel glow behind the player viewport
            Image(
                painter = painterResource(id = backdropRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Feature3DEmeraldBase.copy(alpha = 0.72f))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .clip(innerShape)
                    .background(Color.Black)
                    .border(0.8.dp, Feature3DGoldBorder.copy(alpha = 0.35f), innerShape)
            ) {
                content()
            }
        }
    }
}

private fun openExternalUrl(context: android.content.Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
