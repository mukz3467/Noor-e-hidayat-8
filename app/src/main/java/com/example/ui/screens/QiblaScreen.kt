package com.example.ui.screens

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsNotFixed
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationDisabled
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.location.AppLocationManager
import com.example.data.location.QiblaCalculator
import com.example.data.location.QiblaGoogleMapsHelper
import com.example.data.location.QiblaLocationErrorReason
import com.example.data.location.QiblaLocationFix
import com.example.data.location.QiblaLocationPrecision
import com.example.data.location.QiblaLocationProvider
import com.example.data.location.QiblaLocationState
import com.example.data.model.AppLanguage
import com.example.ui.components.Feature3DEmeraldBase
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.NoorTopBar
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Sensor-free, GPS-based Qibla Finder connected to official Google Maps URLs.
 *
 * - Uses zero magnetic, gyroscope, or rotation sensors.
 * - Requests location on demand (one-shot) and releases all location resources immediately.
 * - Never fabricates compass headings or falls back to hardcoded city coordinates.
 * - Keeps compatibility with both standalone navigation and embeddedMode inside Mosque & Qibla Finder.
 */
@Composable
fun QiblaScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    embeddedMode: Boolean = false
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var locationState by remember { mutableStateOf<QiblaLocationState>(QiblaLocationState.Loading) }
    var refreshTrigger by remember { mutableIntStateOf(0) }
    var permissionDeniedByUser by remember { mutableStateOf(false) }
    var isOnline by remember { mutableStateOf(QiblaGoogleMapsHelper.isInternetAvailable(context)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            QiblaLocationProvider.hasAnyLocationPermission(context)
        permissionDeniedByUser = !granted
        isOnline = QiblaGoogleMapsHelper.isInternetAvailable(context)
        refreshTrigger += 1
    }

    val requestLocationPermission: () -> Unit = {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    // Re-check status cleanly when returning from system Location Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isOnline = QiblaGoogleMapsHelper.isInternetAvailable(context)
                val current = locationState
                if (current is QiblaLocationState.GpsDisabled || current is QiblaLocationState.PermissionRequired) {
                    refreshTrigger += 1
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // One-shot GPS location fetch; automatically cancelled if user leaves or refreshes
    LaunchedEffect(refreshTrigger) {
        isOnline = QiblaGoogleMapsHelper.isInternetAvailable(context)
        locationState = QiblaLocationState.Loading
        locationState = QiblaLocationProvider.fetchSingleQiblaLocation(
            context = context,
            wasDeniedByUser = permissionDeniedByUser
        )
    }

    val handleOpenKaabaOnMaps: () -> Unit = {
        isOnline = QiblaGoogleMapsHelper.isInternetAvailable(context)
        val result = QiblaGoogleMapsHelper.openKaabaInGoogleMaps(context)
        if (result == QiblaGoogleMapsHelper.MapsLaunchResult.NO_HANDLER_AVAILABLE) {
            Toast.makeText(
                context,
                QiblaStrings.noBrowserOrMapsToast(language),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val handleOpenRoadRoute: (QiblaLocationFix) -> Unit = { fix ->
        isOnline = QiblaGoogleMapsHelper.isInternetAvailable(context)
        val result = QiblaGoogleMapsHelper.openRoadDirectionsToKaaba(
            context = context,
            originLat = fix.latitude,
            originLon = fix.longitude
        )
        if (result == QiblaGoogleMapsHelper.MapsLaunchResult.NO_HANDLER_AVAILABLE) {
            Toast.makeText(
                context,
                QiblaStrings.noBrowserOrMapsToast(language),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Scaffold(
        contentWindowInsets = if (embeddedMode) WindowInsets(0, 0, 0, 0) else ScaffoldDefaults.contentWindowInsets,
        topBar = {
            if (!embeddedMode) {
                NoorTopBar(
                    title = QiblaStrings.headerTitle(language),
                    language = language,
                    onBackClick = onBack,
                    actions = {
                        IconButton(
                            onClick = {
                                if (QiblaLocationProvider.hasAnyLocationPermission(context)) {
                                    refreshTrigger += 1
                                } else {
                                    requestLocationPermission()
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("qibla_topbar_refresh_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = QiblaStrings.refreshLocation(language),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("qibla_screen_container")
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                // Header card (especially prominent when embedded inside Mosque & Qibla Finder)
                QiblaHeaderBanner(
                    language = language,
                    isLoading = locationState is QiblaLocationState.Loading,
                    onRefreshClick = {
                        if (QiblaLocationProvider.hasAnyLocationPermission(context)) {
                            refreshTrigger += 1
                        } else {
                            requestLocationPermission()
                        }
                    }
                )

                // Offline notice (GPS calculation still works 100% locally; Google Maps needs internet)
                if (!isOnline) {
                    QiblaOfflineBanner(language = language)
                }

                when (val state = locationState) {
                    is QiblaLocationState.Loading -> {
                        QiblaLoadingCard(language = language)
                    }

                    is QiblaLocationState.PermissionRequired -> {
                        QiblaPermissionCard(
                            language = language,
                            wasDenied = state.wasDenied,
                            onAllowClick = requestLocationPermission
                        )
                    }

                    is QiblaLocationState.GpsDisabled -> {
                        QiblaGpsDisabledCard(
                            language = language,
                            onOpenSettings = { AppLocationManager.openLocationSettings(context) },
                            onRetry = { refreshTrigger += 1 }
                        )
                    }

                    is QiblaLocationState.Error -> {
                        QiblaErrorCard(
                            language = language,
                            reason = state.reason,
                            onRetry = { refreshTrigger += 1 }
                        )
                    }

                    is QiblaLocationState.Ready -> {
                        QiblaLocationStatusCard(
                            fix = state.fix,
                            language = language
                        )

                        QiblaDirectionMainCard(
                            calculation = state.calculation,
                            language = language
                        )
                    }
                }

                // Prominent official Google Maps action card (zero API key, Maps app preferred)
                QiblaGoogleMapsCard(
                    language = language,
                    readyFix = (locationState as? QiblaLocationState.Ready)?.fix,
                    onViewKaabaOnMaps = handleOpenKaabaOnMaps,
                    onOpenRoadRoute = handleOpenRoadRoute
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun QiblaHeaderBanner(
    language: AppLanguage,
    isLoading: Boolean,
    onRefreshClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Feature3DEmeraldBase,
        border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_header_card")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Explore,
                    contentDescription = null,
                    tint = Feature3DGoldAccent,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = QiblaStrings.headerTitle(language),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("qibla_header_title")
                    )
                    Text(
                        text = QiblaStrings.staticDisplayBadge(language),
                        style = MaterialTheme.typography.labelSmall,
                        color = Feature3DGoldAccent.copy(alpha = 0.92f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            FilledTonalButton(
                onClick = onRefreshClick,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = Feature3DGoldAccent,
                    contentColor = Feature3DEmeraldBase
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("qibla_refresh_location_btn")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = Feature3DEmeraldBase,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = QiblaStrings.refreshLocation(language),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun QiblaOfflineBanner(language: AppLanguage) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_offline_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.WifiOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = QiblaStrings.offlineNotice(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun QiblaLoadingCard(language: AppLanguage) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_loading_card")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp, horizontal = 16.dp)
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = QiblaStrings.locatingStatus(language),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun QiblaPermissionCard(
    language: AppLanguage,
    wasDenied: Boolean,
    onAllowClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_permission_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = QiblaStrings.permissionTitle(language),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Text(
                text = QiblaStrings.permissionBody(language, wasDenied),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f)
            )
            Button(
                onClick = onAllowClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("qibla_allow_permission_btn")
            ) {
                Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = QiblaStrings.allowLocationButton(language), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun QiblaGpsDisabledCard(
    language: AppLanguage,
    onOpenSettings: () -> Unit,
    onRetry: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_gps_off_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationDisabled,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = QiblaStrings.gpsOffTitle(language),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Text(
                text = QiblaStrings.gpsOffBody(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("qibla_enable_gps_btn")
                ) {
                    Text(text = QiblaStrings.turnOnGpsButton(language), fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("qibla_gps_retry_btn")
                ) {
                    Text(text = QiblaStrings.tryAgainButton(language))
                }
            }
        }
    }
}

@Composable
private fun QiblaErrorCard(
    language: AppLanguage,
    reason: QiblaLocationErrorReason,
    onRetry: () -> Unit
) {
    val isTimeout = reason == QiblaLocationErrorReason.TIMEOUT
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_error_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isTimeout) {
                        QiblaStrings.errorTimeoutTitle(language)
                    } else {
                        QiblaStrings.errorUnavailableTitle(language)
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Text(
                text = if (isTimeout) {
                    QiblaStrings.errorTimeoutBody(language)
                } else {
                    QiblaStrings.errorUnavailableBody(language)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f)
            )
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("qibla_retry_btn")
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = QiblaStrings.tryAgainButton(language), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun QiblaLocationStatusCard(
    fix: QiblaLocationFix,
    language: AppLanguage
) {
    val isPrecise = fix.precision == QiblaLocationPrecision.PRECISE
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_location_status_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = QiblaStrings.locationUsedLabel(language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isPrecise) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    modifier = Modifier.testTag("qibla_location_precision_badge")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isPrecise) Icons.Default.GpsFixed else Icons.Default.GpsNotFixed,
                            contentDescription = null,
                            tint = if (isPrecise) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPrecise) {
                                QiblaStrings.preciseLocationBadge(language)
                            } else {
                                QiblaStrings.approximateLocationBadge(language)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isPrecise) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                    }
                }
            }

            if (!fix.placeLabel.isNullOrBlank()) {
                Text(
                    text = fix.placeLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("qibla_place_label")
                )
            }

            val coordsFormatted = String.format(
                Locale.US,
                "%.5f°, %.5f°",
                fix.latitude,
                fix.longitude
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = coordsFormatted,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("qibla_coordinates_text")
                )
                fix.accuracyMeters?.let { acc ->
                    Text(
                        text = QiblaStrings.accuracyFormat(language, acc.roundToInt()),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (fix.isPoorAccuracy) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.testTag("qibla_accuracy_text")
                    )
                }
            }

            if (fix.isPoorAccuracy && fix.accuracyMeters != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qibla_poor_accuracy_warning")
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = QiblaStrings.poorAccuracyWarning(language, fix.accuracyMeters.roundToInt()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            } else if (!isPrecise) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qibla_approximate_notice")
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = QiblaStrings.approximatePermissionNotice(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaDirectionMainCard(
    calculation: QiblaCalculator.QiblaCalculation,
    language: AppLanguage
) {
    val bearingText = calculation.formattedBearing()
    val distanceFormatted = remember(calculation.distanceKm) {
        NumberFormat.getIntegerInstance(Locale.US).format(calculation.distanceKm.roundToInt())
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_result_card")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = QiblaStrings.qiblaDirectionLabel(language),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            // Large, unambiguous true-north Qibla degree readout
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = bearingText,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 38.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("qibla_bearing_value")
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Feature3DEmeraldBase,
                    border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.7f)),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Text(
                        text = calculation.cardinalSector,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Feature3DGoldAccent,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("qibla_cardinal_sector")
                    )
                }
            }

            Text(
                text = if (calculation.isAtKaaba) {
                    QiblaStrings.atKaabaNotice(language)
                } else {
                    QiblaStrings.distanceToKaaba(language, distanceFormatted)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("qibla_distance_value")
            )

            // Static True-North Direction Diagram (N / E / S / W + Bearing Arrow)
            QiblaStaticDirectionDiagram(
                bearingDegrees = calculation.bearingDegrees,
                cardinalSector = calculation.cardinalSector,
                accessibilityDescription = QiblaStrings.diagramContentDescription(
                    lang = language,
                    bearingFormatted = bearingText,
                    sector = calculation.cardinalSector
                ),
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Text(
                text = QiblaStrings.calculationExplanation(language),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("qibla_explanation_text")
            )

            // Clear instruction explaining static true-north display (not live electronic compass)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("qibla_static_north_guidance")
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = QiblaStrings.staticNorthGuidance(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QiblaGoogleMapsCard(
    language: AppLanguage,
    readyFix: QiblaLocationFix?,
    onViewKaabaOnMaps: () -> Unit,
    onOpenRoadRoute: (QiblaLocationFix) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("qibla_google_maps_card")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Button(
                onClick = onViewKaabaOnMaps,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Feature3DEmeraldBase,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("qibla_open_google_maps_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = null,
                    tint = Feature3DGoldAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = QiblaStrings.viewKaabaOnGoogleMaps(language),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.OpenInNew,
                    contentDescription = null,
                    tint = Feature3DGoldAccent,
                    modifier = Modifier.size(16.dp)
                )
            }

            if (readyFix != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                OutlinedButton(
                    onClick = { onOpenRoadRoute(readyFix) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("qibla_open_google_maps_route_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Directions,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = QiblaStrings.openRoadRouteButton(language),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 2
                    )
                }

                Text(
                    text = QiblaStrings.roadRouteDisclaimer(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("qibla_road_route_disclaimer")
                )
            }
        }
    }
}
