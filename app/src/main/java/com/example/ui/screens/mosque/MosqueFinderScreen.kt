package com.example.ui.screens.mosque

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationDisabled
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.mosque.MosqueGoogleMapsHelper
import com.example.data.mosque.MosqueLocationFix
import com.example.data.mosque.MosqueLocationProvider
import com.example.data.mosque.MosqueLocationStatus
import com.example.localization.AppLocalization
import com.example.ui.components.Feature3DEmeraldBase
import com.example.ui.components.Feature3DGoldAccent
import com.example.ui.components.Feature3DGoldBorder
import com.example.ui.components.Feature3DThumbnail
import com.example.ui.screens.QiblaScreen
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Locale

private val SearchDarkGlass = Color(0xEA07241A)

/**
 * Mosque & Qibla Finder screen.
 *
 * - Tab 0: Mosque Finder with **Google Maps embedded directly inside the app**, complete with
 *   an in-app search bar, quick filters, and real GPS nearby mosque discovery (never leaves the app).
 * - Tab 1: Embedded sensor-free Qibla Finder ([QiblaScreen]).
 */
@Composable
fun MosqueFinderScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    var activeSectionTab by remember { mutableIntStateOf(0) } // 0 = Mosque Finder, 1 = Qibla Finder
    var searchQuery by remember { mutableStateOf("") }
    var permissionDeniedByUser by remember { mutableStateOf(false) }
    var lastFix by remember { mutableStateOf<MosqueLocationFix?>(null) }
    var isOffline by remember { mutableStateOf(!MosqueGoogleMapsHelper.isInternetAvailable(context)) }
    var mapLoadError by remember { mutableStateOf(false) }
    var currentMapUrl by remember { mutableStateOf(MosqueGoogleMapsHelper.buildGeneralMosquesUrl()) }
    var locationStatus by remember {
        mutableStateOf(
            MosqueLocationProvider.inspectCurrentStatus(
                context = context,
                wasDeniedByUser = false,
                lastFix = null
            )
        )
    }

    val mapController = remember { EmbeddedGoogleMapsController() }
    var activeLocateJob by remember { mutableStateOf<Job?>(null) }

    val loadMapUrlInApp: (String) -> Unit = { url ->
        val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
        isOffline = !online
        if (online) {
            mapLoadError = false
            currentMapUrl = url
            mapController.loadUrl(url)
        } else {
            locationStatus = MosqueLocationStatus.Offline
        }
    }

    val fetchGpsAndLoadOnMap: (String?) -> Unit = { optionalTerm ->
        activeLocateJob?.cancel()
        val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
        isOffline = !online
        if (!online) {
            locationStatus = MosqueLocationStatus.Offline
        } else if (!MosqueLocationProvider.hasAnyLocationPermission(context)) {
            locationStatus = MosqueLocationStatus.PermissionRequired(wasDenied = permissionDeniedByUser)
        } else if (!MosqueLocationProvider.isLocationServiceEnabled(context)) {
            locationStatus = MosqueLocationStatus.GpsDisabled
        } else {
            activeLocateJob = scope.launch {
                locationStatus = MosqueLocationStatus.Locating
                val result = MosqueLocationProvider.fetchSingleMosqueLocation(
                    context = context,
                    wasDeniedByUser = permissionDeniedByUser
                )
                locationStatus = result
                if (result is MosqueLocationStatus.FixAvailable) {
                    lastFix = result.fix
                    val url = if (optionalTerm.isNullOrBlank()) {
                        MosqueGoogleMapsHelper.buildNearbyMosquesUrl(
                            result.fix.latitude,
                            result.fix.longitude
                        ) ?: MosqueGoogleMapsHelper.buildGeneralMosquesUrl()
                    } else {
                        MosqueGoogleMapsHelper.buildTermNearCoordinatesUrl(
                            term = optionalTerm,
                            latitude = result.fix.latitude,
                            longitude = result.fix.longitude
                        )
                    }
                    loadMapUrlInApp(url)
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            MosqueLocationProvider.hasAnyLocationPermission(context)
        if (granted) {
            permissionDeniedByUser = false
            fetchGpsAndLoadOnMap(null)
        } else {
            permissionDeniedByUser = true
            locationStatus = MosqueLocationStatus.PermissionRequired(wasDenied = true)
        }
    }

    val requestNearbyGpsWithPermission: (String?) -> Unit = { optionalTerm ->
        keyboardController?.hide()
        focusManager.clearFocus()
        val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
        isOffline = !online
        if (!online) {
            locationStatus = MosqueLocationStatus.Offline
        } else if (!MosqueLocationProvider.hasAnyLocationPermission(context)) {
            if (!permissionDeniedByUser) {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            } else {
                locationStatus = MosqueLocationStatus.PermissionRequired(wasDenied = true)
            }
        } else if (!MosqueLocationProvider.isLocationServiceEnabled(context)) {
            locationStatus = MosqueLocationStatus.GpsDisabled
        } else {
            fetchGpsAndLoadOnMap(optionalTerm)
        }
    }

    val submitSearchQuery: () -> Unit = {
        keyboardController?.hide()
        focusManager.clearFocus()
        val url = MosqueGoogleMapsHelper.buildSearchMosquesUrl(
            rawQuery = searchQuery,
            latitude = lastFix?.latitude,
            longitude = lastFix?.longitude
        )
        loadMapUrlInApp(url)
    }

    // Automatically acquire one-shot GPS on first open when permission + GPS + internet are ready
    LaunchedEffect(Unit) {
        val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
        isOffline = !online
        if (online &&
            MosqueLocationProvider.hasAnyLocationPermission(context) &&
            MosqueLocationProvider.isLocationServiceEnabled(context)
        ) {
            fetchGpsAndLoadOnMap(null)
        }
    }

    // Cleanly handle Back: Qibla tab -> Mosque tab; embedded map history -> step back before exiting
    BackHandler(enabled = activeSectionTab == 1 || mapController.canGoBack) {
        if (activeSectionTab == 1) {
            activeSectionTab = 0
        } else if (!mapController.goBack()) {
            onBack()
        }
    }

    // Re-check status on resume and cancel one-shot GPS when leaving screen
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
                isOffline = !online
                if (MosqueLocationProvider.hasAnyLocationPermission(context)) {
                    permissionDeniedByUser = false
                }
                if (locationStatus is MosqueLocationStatus.PermissionRequired ||
                    locationStatus is MosqueLocationStatus.GpsDisabled ||
                    locationStatus is MosqueLocationStatus.Offline
                ) {
                    locationStatus = MosqueLocationProvider.inspectCurrentStatus(
                        context = context,
                        wasDeniedByUser = permissionDeniedByUser,
                        lastFix = lastFix
                    )
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            activeLocateJob?.cancel()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MosqueHeaderWithSearchBar(
                language = language,
                activeSectionTab = activeSectionTab,
                searchQuery = searchQuery,
                isLocating = locationStatus is MosqueLocationStatus.Locating,
                lastFix = lastFix,
                onBack = {
                    if (activeSectionTab == 1) {
                        activeSectionTab = 0
                    } else if (!mapController.goBack()) {
                        onBack()
                    }
                },
                onSelectTab = { activeSectionTab = it },
                onSearchQueryChange = { searchQuery = it },
                onSubmitSearch = submitSearchQuery,
                onClearSearch = { searchQuery = "" },
                onNearbyMosquesClick = {
                    searchQuery = ""
                    requestNearbyGpsWithPermission(null)
                },
                onJamiMasjidClick = {
                    searchQuery = MosqueStrings.chipJamiMasjid(language)
                    val fix = lastFix
                    if (fix != null) {
                        loadMapUrlInApp(
                            MosqueGoogleMapsHelper.buildTermNearCoordinatesUrl(
                                term = "Jami Masjid",
                                latitude = fix.latitude,
                                longitude = fix.longitude
                            )
                        )
                    } else if (MosqueLocationProvider.hasAnyLocationPermission(context) &&
                        MosqueLocationProvider.isLocationServiceEnabled(context)
                    ) {
                        fetchGpsAndLoadOnMap("Jami Masjid")
                    } else {
                        loadMapUrlInApp(MosqueGoogleMapsHelper.buildTermNearCoordinatesUrl("Jami Masjid", null, null))
                    }
                },
                onMyGpsClick = { requestNearbyGpsWithPermission(null) },
                onReloadClick = {
                    val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
                    isOffline = !online
                    if (online) {
                        mapLoadError = false
                        mapController.reload()
                    }
                }
            )
        }
    ) { innerPadding ->
        if (activeSectionTab == 1) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .testTag("mosque_embedded_qibla_pane")
            ) {
                QiblaScreen(
                    language = language,
                    onBack = { activeSectionTab = 0 },
                    embeddedMode = true
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Compact contextual GPS / Permission status bar (non-blocking — map stays visible below)
                CompactLocationStatusBanner(
                    language = language,
                    status = locationStatus,
                    onAllowPermission = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    onOpenAppSettings = { MosqueGoogleMapsHelper.openAppSettings(context) },
                    onOpenLocationSettings = { MosqueGoogleMapsHelper.openLocationSettings(context) },
                    onRetryGps = { requestNearbyGpsWithPermission(null) }
                )

                // Full-screen embedded Google Maps WebView (or clean offline/retry state)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (isOffline || mapLoadError) {
                        OfflineMapState(
                            language = language,
                            onRetry = {
                                val online = MosqueGoogleMapsHelper.isInternetAvailable(context)
                                isOffline = !online
                                if (online) {
                                    mapLoadError = false
                                    if (lastFix == null &&
                                        MosqueLocationProvider.hasAnyLocationPermission(context) &&
                                        MosqueLocationProvider.isLocationServiceEnabled(context)
                                    ) {
                                        fetchGpsAndLoadOnMap(null)
                                    } else {
                                        loadMapUrlInApp(currentMapUrl)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        EmbeddedGoogleMapsWebView(
                            initialUrl = currentMapUrl,
                            controller = mapController,
                            onMapError = {
                                if (!MosqueGoogleMapsHelper.isInternetAvailable(context)) {
                                    isOffline = true
                                } else {
                                    mapLoadError = true
                                }
                            },
                            onMapLoaded = { mapLoadError = false },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MosqueHeaderWithSearchBar(
    language: AppLanguage,
    activeSectionTab: Int,
    searchQuery: String,
    isLocating: Boolean,
    lastFix: MosqueLocationFix?,
    onBack: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onNearbyMosquesClick: () -> Unit,
    onJamiMasjidClick: () -> Unit,
    onMyGpsClick: () -> Unit,
    onReloadClick: () -> Unit
) {
    Surface(
        color = Feature3DEmeraldBase,
        contentColor = Color.White,
        shadowElevation = 8.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_btn_mosque_finder_3d),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xE8041711),
                                Color(0xDC062118),
                                Color(0xF2041510)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Row 1: Back + Thumbnail + Title + GPS Shortcut
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("top_bar_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = AppLocalization.get("back_cd", language),
                            tint = Feature3DGoldAccent
                        )
                    }

                    Feature3DThumbnail(
                        artworkRes = if (activeSectionTab == 1) {
                            R.drawable.img_btn_qibla_3d
                        } else {
                            R.drawable.img_btn_mosque_finder_3d
                        },
                        contentDescription = null,
                        size = 32.dp,
                        cornerRadius = 9.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (activeSectionTab == 1) {
                                AppLocalization.get("qibla", language)
                            } else {
                                MosqueStrings.title(language)
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("mosque_header_title")
                        )
                        val sub = if (activeSectionTab == 1) {
                            AppLocalization.get("app_name", language)
                        } else if (lastFix != null) {
                            val coords = String.format(Locale.US, "%.4f, %.4f", lastFix.latitude, lastFix.longitude)
                            MosqueStrings.gpsReadyCoords(language, coords)
                        } else {
                            MosqueStrings.subtitle(language)
                        }
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = Feature3DGoldAccent.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (activeSectionTab == 0) {
                        IconButton(
                            onClick = onMyGpsClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("mosque_use_gps_btn")
                        ) {
                            if (isLocating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Feature3DGoldAccent
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = MosqueStrings.chipMyLocation(language),
                                    tint = Feature3DGoldAccent
                                )
                            }
                        }
                    }
                }

                // Row 2: Emerald & Gold 2-Tab Switcher (Mosque Finder | Qibla Finder)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xB803150F),
                    border = BorderStroke(1.dp, Feature3DGoldBorder.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .testTag("mosque_qibla_switcher")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp)
                    ) {
                        HeaderTabChip(
                            label = MosqueStrings.title(language),
                            icon = Icons.Default.Mosque,
                            isSelected = activeSectionTab == 0,
                            onClick = { onSelectTab(0) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mosque_tab_finder")
                        )
                        HeaderTabChip(
                            label = AppLocalization.get("qibla", language),
                            icon = Icons.Default.Explore,
                            isSelected = activeSectionTab == 1,
                            onClick = { onSelectTab(1) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mosque_tab_qibla")
                        )
                    }
                }

                // Row 3 & 4 (Mosque Finder Tab only): In-App Search Bar + Quick Action Chips
                if (activeSectionTab == 0) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SearchDarkGlass,
                        border = BorderStroke(1.2.dp, Feature3DGoldBorder.copy(alpha = 0.65f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 4.dp)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = Feature3DGoldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = MosqueStrings.searchPlaceholder(language),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.62f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = Color.White,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    cursorBrush = SolidColor(Feature3DGoldAccent),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("mosque_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = onClearSearch,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("mosque_search_clear_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = MosqueStrings.clearSearchCd(language),
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = onSubmitSearch,
                                shape = RoundedCornerShape(20.dp),
                                color = Feature3DGoldBorder,
                                modifier = Modifier
                                    .padding(vertical = 4.dp, horizontal = 2.dp)
                                    .defaultMinSize(minWidth = 44.dp, minHeight = 40.dp)
                                    .testTag("mosque_search_submit_btn")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = MosqueStrings.searchButtonCd(language),
                                        tint = Feature3DEmeraldBase,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Quick Action Strip (Nearby Mosques, Jami Masjid, My GPS, Reload)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        QuickMapActionChip(
                            label = MosqueStrings.chipNearbyMosques(language),
                            icon = Icons.Default.NearMe,
                            highlighted = true,
                            onClick = onNearbyMosquesClick,
                            modifier = Modifier.testTag("mosque_chip_nearby")
                        )
                        QuickMapActionChip(
                            label = MosqueStrings.chipJamiMasjid(language),
                            icon = Icons.Default.Mosque,
                            highlighted = false,
                            onClick = onJamiMasjidClick,
                            modifier = Modifier.testTag("mosque_chip_jami")
                        )
                        QuickMapActionChip(
                            label = MosqueStrings.chipMyLocation(language),
                            icon = Icons.Default.MyLocation,
                            highlighted = false,
                            onClick = onMyGpsClick,
                            modifier = Modifier.testTag("mosque_chip_my_location")
                        )
                        QuickMapActionChip(
                            label = MosqueStrings.chipReload(language),
                            icon = Icons.Default.Refresh,
                            highlighted = false,
                            onClick = onReloadClick,
                            modifier = Modifier.testTag("mosque_chip_reload")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderTabChip(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) Feature3DGoldBorder else Color.Transparent,
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .semantics { selected = isSelected }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Feature3DEmeraldBase else Feature3DGoldAccent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    fontSize = 12.5.sp
                ),
                color = if (isSelected) Feature3DEmeraldBase else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickMapActionChip(
    label: String,
    icon: ImageVector,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (highlighted) Feature3DGoldBorder else Color(0xCC0A2E21),
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) Feature3DGoldAccent else Feature3DGoldBorder.copy(alpha = 0.45f)
        ),
        modifier = modifier.defaultMinSize(minHeight = 36.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlighted) Feature3DEmeraldBase else Feature3DGoldAccent,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp
                ),
                color = if (highlighted) Feature3DEmeraldBase else Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CompactLocationStatusBanner(
    language: AppLanguage,
    status: MosqueLocationStatus,
    onAllowPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onRetryGps: () -> Unit
) {
    when (status) {
        is MosqueLocationStatus.Locating -> {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mosque_locating_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = MosqueStrings.locatingGps(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        is MosqueLocationStatus.PermissionRequired -> {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mosque_permission_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = MosqueStrings.permissionBannerText(language, status.wasDenied),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = if (status.wasDenied) onOpenAppSettings else onAllowPermission,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag(
                            if (status.wasDenied) "mosque_open_app_settings_btn" else "mosque_grant_permission_btn"
                        )
                    ) {
                        Text(
                            text = if (status.wasDenied) {
                                MosqueStrings.openSettingsAction(language)
                            } else {
                                MosqueStrings.allowLocationAction(language)
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        is MosqueLocationStatus.GpsDisabled -> {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mosque_gps_disabled_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationDisabled,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = MosqueStrings.gpsOffBannerText(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onOpenLocationSettings,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("mosque_open_location_settings_btn")
                    ) {
                        Text(
                            text = MosqueStrings.openSettingsAction(language),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        is MosqueLocationStatus.Error -> {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mosque_error_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = MosqueStrings.locationTimeoutBannerText(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onRetryGps,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("mosque_retry_btn")
                    ) {
                        Text(
                            text = MosqueStrings.retryAction(language),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        else -> Unit
    }
}

@Composable
private fun OfflineMapState(
    language: AppLanguage,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.padding(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mosque_offline_card")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.WifiOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = MosqueStrings.offlineTitle(language),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = MosqueStrings.offlineBody(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("mosque_retry_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = MosqueStrings.retryAction(language))
                }
            }
        }
    }
}
