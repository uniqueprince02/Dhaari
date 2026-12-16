package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AiStreamState
import com.example.data.DhaariStrings
import com.example.data.Institution
import com.example.data.InstitutionLevel
import com.example.data.InstitutionType
import com.example.data.ReviewDoc
import com.example.ui.DiscoverFilterState
import com.example.ui.DiscoverSortOption
import com.example.ui.components.FooterDisclaimerCard
import com.example.util.LocationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiscoverScreen(
    strings: DhaariStrings,
    institutions: List<Institution>,
    filterState: DiscoverFilterState,
    shortlistedIds: Set<String>,
    userLatLng: Pair<Double, Double>,
    locationLabel: String,
    studentCity: String,
    isSignedIn: Boolean,
    reviews: List<ReviewDoc>,
    aiState: AiStreamState,
    onUpdateFilter: ((DiscoverFilterState) -> DiscoverFilterState) -> Unit,
    onSetUserLocation: (Pair<Double, Double>, String, Boolean) -> Unit,
    onSelectCityAnchor: (String) -> Unit,
    onToggleShortlist: (String) -> Unit,
    onOpenInstitutionReviews: (String) -> Unit,
    onSubmitReview: (instId: String, rating: Int, course: String, year: Int, text: String, pros: String, cons: String) -> Unit,
    onReportReview: (reviewId: String, instId: String, reason: String) -> Unit,
    onAddGoalFromInstitution: (title: String) -> Unit,
    onAddExamFromInstitution: (examName: String) -> Unit,
    onAskAi: (question: String, contextList: List<Institution>) -> Unit,
    onResetAi: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedInstitution by remember { mutableStateOf<Institution?>(null) }
    var showCompare by remember { mutableStateOf(false) }
    var showMapView by remember { mutableStateOf(false) }
    var showFiltersSheet by remember { mutableStateOf(false) }
    var showLocationSheet by remember { mutableStateOf(false) }
    var showAiSheet by remember { mutableStateOf(false) }
    var pageSize by remember { mutableIntStateOf(10) }

    var rawSearch by remember(filterState.query) { mutableStateOf(filterState.query) }
    LaunchedEffect(rawSearch) {
        delay(250)
        if (rawSearch != filterState.query) {
            onUpdateFilter { it.copy(query = rawSearch) }
        }
    }

    LaunchedEffect(Unit) {
        if (LocationHelper.hasLocationPermission(context)) {
            LocationHelper.getLastKnownLatLng(context)?.let { latLng ->
                onSetUserLocation(latLng, "Live GPS", false)
            }
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch {
                val latLng = LocationHelper.getLastKnownLatLng(context)
                if (latLng != null) {
                    onSetUserLocation(latLng, "Live GPS", true)
                    onShowMessage("Sorted by distance from your GPS location")
                } else {
                    val fallbackCity = studentCity.ifBlank { "Bengaluru" }
                    onSelectCityAnchor(fallbackCity)
                }
            }
        } else {
            val fallbackCity = studentCity.ifBlank { "Bengaluru" }
            onSelectCityAnchor(fallbackCity)
            onShowMessage("Location denied — showing nearby results from $fallbackCity")
        }
    }

    BackHandler(enabled = selectedInstitution != null || showCompare || showMapView) {
        when {
            selectedInstitution != null -> selectedInstitution = null
            showCompare -> showCompare = false
            showMapView -> showMapView = false
        }
    }

    if (selectedInstitution != null) {
        val inst = institutions.find { it.id == selectedInstitution?.id } ?: selectedInstitution!!
        LaunchedEffect(inst.id) {
            onOpenInstitutionReviews(inst.id)
        }
        InstitutionDetailScreen(
            strings = strings,
            institution = inst,
            isShortlisted = inst.id in shortlistedIds,
            isSignedIn = isSignedIn,
            reviews = reviews,
            onBack = { selectedInstitution = null },
            onToggleShortlist = { onToggleShortlist(inst.id) },
            onAddToPlanner = { onAddGoalFromInstitution("Apply to ${inst.name}") },
            onAddToExams = { exam -> onAddExamFromInstitution(exam) },
            onSubmitReview = { rating, course, year, text, pros, cons ->
                onSubmitReview(inst.id, rating, course, year, text, pros, cons)
            },
            onReportReview = { revId, reason -> onReportReview(revId, inst.id, reason) }
        )
        return
    }

    if (showCompare) {
        val shortlisted = institutions.filter { it.id in shortlistedIds }
        CompareInstitutionsScreen(
            strings = strings,
            shortlisted = shortlisted,
            onBack = { showCompare = false },
            onRemove = onToggleShortlist,
            onOpenDetail = {
                showCompare = false
                selectedInstitution = it
            }
        )
        return
    }

    val filtered by remember(institutions, filterState, userLatLng) {
        derivedStateOf {
            val q = filterState.query.trim().lowercase()
            val list = institutions.filter { inst ->
                val matchesQ = q.isEmpty() ||
                    inst.name.lowercase().contains(q) ||
                    inst.city.lowercase().contains(q) ||
                    inst.district.lowercase().contains(q) ||
                    inst.topCourses.any { it.lowercase().contains(q) } ||
                    inst.streams.any { it.lowercase().contains(q) }
                val matchesState = filterState.state == "All" || inst.state == filterState.state
                val matchesDistrict = filterState.district == "All" || inst.district == filterState.district
                val matchesCity = filterState.city == "All" || inst.city == filterState.city
                val matchesType = filterState.type == null || inst.type == filterState.type
                val matchesLevel = filterState.level == null || filterState.level in inst.levels
                val matchesBoard = filterState.boardOrAffiliation == "All" ||
                    inst.boardOrAffiliation.contains(filterState.boardOrAffiliation, ignoreCase = true)
                val matchesStream = filterState.stream == "All" ||
                    inst.streams.any { it.equals(filterState.stream, ignoreCase = true) } ||
                    inst.topCourses.any { it.contains(filterState.stream, ignoreCase = true) }
                val matchesFee = inst.minFeeInr <= filterState.maxFeeInr
                val matchesRating = inst.rating >= filterState.minRating
                val matchesNirf = !filterState.nirfOnly || inst.nirfRank > 0
                val matchesHostel = !filterState.hostelOnly || inst.hostelAvailable
                val matchesMedium = filterState.medium == "All" ||
                    inst.medium.contains(filterState.medium, ignoreCase = true)
                val distKm = LocationHelper.haversineKm(userLatLng.first, userLatLng.second, inst.latitude, inst.longitude)
                val matchesDistance = filterState.maxDistanceKm == null || distKm <= filterState.maxDistanceKm

                matchesQ && matchesState && matchesDistrict && matchesCity && matchesType &&
                    matchesLevel && matchesBoard && matchesStream && matchesFee &&
                    matchesRating && matchesNirf && matchesHostel && matchesMedium && matchesDistance
            }

            when (filterState.sortBy) {
                DiscoverSortOption.RATING -> list.sortedByDescending { it.rating }
                DiscoverSortOption.FEES_LOW -> list.sortedBy { it.minFeeInr }
                DiscoverSortOption.NIRF_RANK -> list.sortedBy { if (it.nirfRank > 0) it.nirfRank else 9999 }
                DiscoverSortOption.DISTANCE -> {
                    val (uLat, uLng) = userLatLng
                    list.sortedBy { LocationHelper.haversineKm(uLat, uLng, it.latitude, it.longitude) }
                }
            }
        }
    }

    val autocompleteSuggestions by remember(rawSearch, institutions) {
        derivedStateOf {
            val q = rawSearch.trim().lowercase()
            if (q.length < 2) emptyList()
            else institutions
                .filter { it.name.lowercase().contains(q) || it.city.lowercase().contains(q) }
                .take(4)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search + Action Bar
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            OutlinedTextField(
                value = rawSearch,
                onValueChange = { rawSearch = it },
                placeholder = { Text("Search college, school, city or course...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (rawSearch.isNotEmpty()) {
                        IconButton(onClick = {
                            rawSearch = ""
                            onUpdateFilter { it.copy(query = "") }
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("discover_search_input")
            )

            if (autocompleteSuggestions.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    autocompleteSuggestions.forEach { sug ->
                        AssistChip(
                            onClick = {
                                rawSearch = sug.name
                                selectedInstitution = sug
                            },
                            label = { Text("${sug.name.take(22)}… (${sug.city})") }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = false,
                    onClick = { showFiltersSheet = true },
                    label = { Text("Filters") },
                    leadingIcon = { Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("discover_filters_button")
                )
                FilterChip(
                    selected = filterState.sortBy == DiscoverSortOption.DISTANCE,
                    onClick = {
                        if (LocationHelper.hasLocationPermission(context)) {
                            scope.launch {
                                val latLng = LocationHelper.getLastKnownLatLng(context)
                                if (latLng != null) {
                                    onSetUserLocation(latLng, "Live GPS", true)
                                    onShowMessage("Sorted by distance from your GPS location")
                                } else {
                                    onSelectCityAnchor(studentCity.ifBlank { "Bengaluru" })
                                }
                            }
                        } else {
                            locationLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    label = { Text(strings.nearMe) },
                    leadingIcon = { Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("discover_near_me_button")
                )
                FilterChip(
                    selected = showMapView,
                    onClick = { showMapView = !showMapView },
                    label = { Text(if (showMapView) "List" else "Map") },
                    leadingIcon = {
                        Icon(
                            if (showMapView) Icons.Default.ViewList else Icons.Default.Map,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.testTag("discover_map_toggle")
                )
                FilterChip(
                    selected = shortlistedIds.isNotEmpty(),
                    onClick = { showCompare = true },
                    label = { Text("${strings.compare} (${shortlistedIds.size})") },
                    leadingIcon = { Icon(Icons.Default.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("discover_compare_button")
                )
                FilterChip(
                    selected = false,
                    onClick = { showAiSheet = true },
                    label = { Text(strings.askDhaariAi) },
                    leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("discover_ai_button")
                )
            }

            // Quick level chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filterState.level == null,
                    onClick = { onUpdateFilter { it.copy(level = null) } },
                    label = { Text("All Levels") }
                )
                InstitutionLevel.entries.forEach { lvl ->
                    FilterChip(
                        selected = filterState.level == lvl,
                        onClick = {
                            onUpdateFilter { it.copy(level = if (it.level == lvl) null else lvl) }
                        },
                        label = { Text(lvl.label) }
                    )
                }
            }

            // Nearby location anchor + radius chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(
                    onClick = { showLocationSheet = true },
                    leadingIcon = {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    label = { Text(locationLabel) },
                    modifier = Modifier.testTag("discover_location_anchor_chip")
                )
                listOf(null to "Any km", 15 to "≤15 km", 50 to "≤50 km", 150 to "≤150 km").forEach { (rad, label) ->
                    FilterChip(
                        selected = filterState.maxDistanceKm == rad,
                        onClick = {
                            onUpdateFilter {
                                it.copy(
                                    maxDistanceKm = rad,
                                    sortBy = if (rad != null) DiscoverSortOption.DISTANCE else it.sortBy
                                )
                            }
                        },
                        label = { Text(label) },
                        modifier = Modifier.testTag("discover_radius_${rad ?: "any"}")
                    )
                }
            }
        }

        if (showMapView) {
            InstitutionInteractiveMapView(
                institutions = filtered,
                userLatLng = userLatLng,
                onSelectInstitution = { selectedInstitution = it }
            )
        } else {
            val paged = filtered.take(pageSize)
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${filtered.size} institutions found",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Sort: ${filterState.sortBy.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (paged.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("No matching institutions", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Try clearing some filters or switching State/Level.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(Modifier.height(10.dp))
                                OutlinedButton(onClick = {
                                    rawSearch = ""
                                    onUpdateFilter { DiscoverFilterState() }
                                }) {
                                    Text("Clear all filters")
                                }
                            }
                        }
                    }
                } else {
                    items(paged, key = { it.id }) { inst ->
                        val distKm = LocationHelper.haversineKm(userLatLng.first, userLatLng.second, inst.latitude, inst.longitude)
                        InstitutionCard(
                            institution = inst,
                            distanceKm = distKm,
                            isShortlisted = inst.id in shortlistedIds,
                            onShortlist = { onToggleShortlist(inst.id) },
                            onClick = { selectedInstitution = inst }
                        )
                    }

                    if (paged.size < filtered.size) {
                        item {
                            OutlinedButton(
                                onClick = { pageSize += 10 },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("discover_load_more")
                            ) {
                                Text("Load more (${filtered.size - paged.size} remaining)")
                            }
                        }
                    }
                }

                item { FooterDisclaimerCard(strings.footerDisclaimer) }
            }
        }
    }

    if (showLocationSheet) {
        ModalBottomSheet(onDismissRequest = { showLocationSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Choose Location for Nearby Results", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Active: $locationLabel. Pick live GPS or any city to find schools & colleges nearby.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = {
                        showLocationSheet = false
                        locationLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("location_sheet_use_gps")
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Use My Live GPS Location")
                }

                Text("Quick City / District Centers", style = MaterialTheme.typography.titleSmall)
                val quickCities = listOf(
                    "Bengaluru", "Mysuru", "Mangaluru", "Hubballi",
                    "Belagavi", "Kalaburagi", "Tumakuru", "Manipal",
                    "Shivamogga", "Davangere", "Ballari", "Madikeri",
                    "Sirsi", "Hassan", "Mumbai", "New Delhi"
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickCities.forEach { city ->
                        FilterChip(
                            selected = locationLabel == "Near $city",
                            onClick = {
                                onSelectCityAnchor(city)
                                showLocationSheet = false
                            },
                            label = { Text(city) }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showFiltersSheet) {
        ModalBottomSheet(onDismissRequest = { showFiltersSheet = false }) {
            DiscoverFiltersSheetContent(
                institutions = institutions,
                filterState = filterState,
                onUpdateFilter = onUpdateFilter,
                onClose = { showFiltersSheet = false }
            )
        }
    }

    if (showAiSheet) {
        ModalBottomSheet(onDismissRequest = {
            showAiSheet = false
            onResetAi()
        }) {
            val contextInsts = remember(institutions, shortlistedIds, filtered) {
                val short = institutions.filter { it.id in shortlistedIds }
                if (short.isNotEmpty()) short else filtered.take(5)
            }
            DhaariAiHelperSheet(
                aiState = aiState,
                shortlistedCount = shortlistedIds.size,
                onAsk = { q -> onAskAi(q, contextInsts) },
                onClose = {
                    showAiSheet = false
                    onResetAi()
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InstitutionCard(
    institution: Institution,
    distanceKm: Double?,
    isShortlisted: Boolean,
    onShortlist: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("institution_card_${institution.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = institution.type.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        if (institution.nirfRank > 0) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "NIRF #${institution.nirfRank}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(institution.name, style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(3.dp))
                        val distLabel = if (distanceKm != null) " • ${distanceKm.roundToInt()} km" else ""
                        Text(
                            text = "${institution.city}, ${institution.district}, ${institution.state}$distLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onShortlist,
                    modifier = Modifier.testTag("shortlist_${institution.id}")
                ) {
                    Icon(
                        imageVector = if (isShortlisted) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Shortlist institution",
                        tint = if (isShortlisted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${institution.rating}/5",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Approx. ₹${institution.minFeeInr}–₹${institution.maxFeeInr}/yr",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                institution.topCourses.take(3).forEach { course ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = course,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = "Source: ${institution.source} • Updated ${institution.lastUpdated}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InstitutionInteractiveMapView(
    institutions: List<Institution>,
    userLatLng: Pair<Double, Double>?,
    onSelectInstitution: (Institution) -> Unit
) {
    var focused by remember(institutions) { mutableStateOf(institutions.firstOrNull()) }
    val primary = MaterialTheme.colorScheme.primary
    val accent = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val outline = MaterialTheme.colorScheme.outline

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "India & Karnataka Campus Map (Tap a pin or list chip)",
            style = MaterialTheme.typography.titleSmall
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val minLat = 8.0
                    val maxLat = 30.0
                    val minLng = 72.0
                    val maxLng = 86.0
                    // Grid lines
                    for (i in 1..4) {
                        val y = size.height * i / 5f
                        drawLine(outline.copy(alpha = 0.25f), Offset(0f, y), Offset(size.width, y))
                        val x = size.width * i / 5f
                        drawLine(outline.copy(alpha = 0.25f), Offset(x, 0f), Offset(x, size.height))
                    }
                    // Plot institutions
                    institutions.forEach { inst ->
                        val nx = ((inst.longitude - minLng) / (maxLng - minLng)).toFloat().coerceIn(0.08f, 0.92f)
                        val ny = (1f - ((inst.latitude - minLat) / (maxLat - minLat)).toFloat()).coerceIn(0.08f, 0.92f)
                        val isFocused = inst.id == focused?.id
                        drawCircle(
                            color = if (isFocused) accent else primary,
                            radius = if (isFocused) 18f else 11f,
                            center = Offset(nx * size.width, ny * size.height)
                        )
                    }
                    userLatLng?.let { (uLat, uLng) ->
                        val ux = ((uLng - minLng) / (maxLng - minLng)).toFloat().coerceIn(0.08f, 0.92f)
                        val uy = (1f - ((uLat - minLat) / (maxLat - minLat)).toFloat()).coerceIn(0.08f, 0.92f)
                        drawCircle(
                            color = tertiary,
                            radius = 14f,
                            center = Offset(ux * size.width, uy * size.height)
                        )
                    }
                }
                Text(
                    "OpenStreetMap-style Offline Pin Radar",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            institutions.forEach { inst ->
                FilterChip(
                    selected = focused?.id == inst.id,
                    onClick = { focused = inst },
                    label = { Text("${inst.city}: ${inst.name.take(18)}") }
                )
            }
        }

        focused?.let { inst ->
            InstitutionCard(
                institution = inst,
                distanceKm = userLatLng?.let { (uLat, uLng) ->
                    LocationHelper.haversineKm(uLat, uLng, inst.latitude, inst.longitude)
                },
                isShortlisted = false,
                onShortlist = {},
                onClick = { onSelectInstitution(inst) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiscoverFiltersSheetContent(
    institutions: List<Institution>,
    filterState: DiscoverFilterState,
    onUpdateFilter: ((DiscoverFilterState) -> DiscoverFilterState) -> Unit,
    onClose: () -> Unit
) {
    val states = remember(institutions) { listOf("All") + institutions.map { it.state }.distinct().sorted() }
    val districts = remember(institutions, filterState.state) {
        val base = if (filterState.state == "All") institutions else institutions.filter { it.state == filterState.state }
        listOf("All") + base.map { it.district }.distinct().sorted()
    }
    val cities = remember(institutions, filterState.district) {
        val base = if (filterState.district == "All") institutions else institutions.filter { it.district == filterState.district }
        listOf("All") + base.map { it.city }.distinct().sorted()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Filter & Sort Institutions", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = { onUpdateFilter { DiscoverFilterState() } }) {
                Text("Reset")
            }
        }

        Text("Sort By", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DiscoverSortOption.entries.forEach { opt ->
                FilterChip(
                    selected = filterState.sortBy == opt,
                    onClick = { onUpdateFilter { it.copy(sortBy = opt) } },
                    label = { Text(opt.label) }
                )
            }
        }

        Text("Distance Radius", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(null to "Any Distance", 15 to "Within 15 km", 50 to "Within 50 km", 150 to "Within 150 km", 300 to "Within 300 km").forEach { (rad, label) ->
                FilterChip(
                    selected = filterState.maxDistanceKm == rad,
                    onClick = {
                        onUpdateFilter {
                            it.copy(
                                maxDistanceKm = rad,
                                sortBy = if (rad != null) DiscoverSortOption.DISTANCE else it.sortBy
                            )
                        }
                    },
                    label = { Text(label) }
                )
            }
        }

        Text("State", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            states.forEach { st ->
                FilterChip(
                    selected = filterState.state == st,
                    onClick = { onUpdateFilter { it.copy(state = st, district = "All", city = "All") } },
                    label = { Text(st) }
                )
            }
        }

        Text("District", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            districts.forEach { d ->
                FilterChip(
                    selected = filterState.district == d,
                    onClick = { onUpdateFilter { it.copy(district = d, city = "All") } },
                    label = { Text(d) }
                )
            }
        }

        Text("City", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            cities.forEach { c ->
                FilterChip(
                    selected = filterState.city == c,
                    onClick = { onUpdateFilter { it.copy(city = c) } },
                    label = { Text(c) }
                )
            }
        }

        Text("Institution Type", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InstitutionType.entries.forEach { t ->
                FilterChip(
                    selected = filterState.type == t,
                    onClick = { onUpdateFilter { it.copy(type = if (it.type == t) null else t) } },
                    label = { Text(t.label) }
                )
            }
        }

        Text("Max Annual Tuition Fee: ₹${filterState.maxFeeInr}", style = MaterialTheme.typography.titleSmall)
        Slider(
            value = filterState.maxFeeInr.toFloat(),
            onValueChange = { v -> onUpdateFilter { it.copy(maxFeeInr = v.roundToInt()) } },
            valueRange = 5000f..300000f
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hostel Available Only", style = MaterialTheme.typography.bodyMedium)
            Switch(
                checked = filterState.hostelOnly,
                onCheckedChange = { v -> onUpdateFilter { it.copy(hostelOnly = v) } }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("NIRF Ranked Only", style = MaterialTheme.typography.bodyMedium)
            Switch(
                checked = filterState.nirfOnly,
                onCheckedChange = { v -> onUpdateFilter { it.copy(nirfOnly = v) } }
            )
        }

        Button(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Apply Filters")
        }
        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DhaariAiHelperSheet(
    aiState: AiStreamState,
    shortlistedCount: Int,
    onAsk: (String) -> Unit,
    onClose: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val presets = listOf(
        "Compare fees of my shortlisted or top 3 Karnataka colleges",
        "Should I pick Government Polytechnic or PUC after 10th?",
        "Which Karnataka colleges accept DCET lateral entry?"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Dhaari AI Helper (Gemini)", style = MaterialTheme.typography.titleLarge)
        Text(
            if (shortlistedCount > 0) "Using your $shortlistedCount shortlisted institutions for grounded comparison."
            else "Grounded with Dhaari's Karnataka & India institution data and official links.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            presets.forEach { p ->
                AssistChip(
                    onClick = {
                        query = p
                        onAsk(p)
                    },
                    label = { Text(p, maxLines = 1) }
                )
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Ask a question about fees, cut-offs or colleges") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { if (query.isNotBlank()) onAsk(query) },
            enabled = query.isNotBlank() && aiState !is AiStreamState.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_ask_submit_button")
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Ask Gemini")
        }

        when (aiState) {
            AiStreamState.Idle -> {}
            AiStreamState.Loading -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Thinking with Dhaari college data...")
                }
            }
            is AiStreamState.Streaming -> {
                Card(shape = RoundedCornerShape(14.dp)) {
                    Text(
                        text = aiState.text,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            is AiStreamState.Success -> {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = aiState.text,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            is AiStreamState.Error -> {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = aiState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        TextButton(onClick = onClose, modifier = Modifier.align(Alignment.End)) {
            Text("Close")
        }
        Spacer(Modifier.height(16.dp))
    }
}
