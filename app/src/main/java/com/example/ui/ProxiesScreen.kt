package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ServerSpeedProber
import com.example.core.SingBoxConfigCompiler
import com.example.core.SubscriptionQuotaEvaluator
import com.example.core.UriParser
import com.example.i18n.LocalStrings
import com.example.model.Subscription
import com.example.model.SubscriptionScopeFilter
import com.example.model.TlsTricksConfig
import com.example.model.UiState
import com.example.model.VpnProfile
import com.example.model.WarpConfig
import com.example.model.WarpMode
import com.example.ui.theme.liquidGlassBorder
import com.example.ui.theme.MonoTextStyle

private enum class NodeSort { PING, NAME, RECENT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProxiesScreen(
    profilesState: UiState<List<VpnProfile>>,
    subscriptionsState: UiState<List<Subscription>>,
    activeProfileId: String?,
    selectedSubscriptionId: String? = null,
    tlsConfig: TlsTricksConfig,
    warpConfig: WarpConfig,
    isRegisteringWarp: Boolean,
    isPingingAll: Boolean,
    pingingIds: Set<String>,
    isRefreshingSubs: Boolean,
    onSelectProfile: (VpnProfile) -> Unit,
    onSelectPureWarp: () -> Unit,
    onRegisterWarp: () -> Unit,
    onOpenWarpSettings: () -> Unit,
    onPingAll: () -> Unit,
    onPingSingle: (VpnProfile) -> Unit,
    onMeasureSpeedSingle: (VpnProfile) -> Unit = onPingSingle,
    isFastestStrategy: Boolean = false,
    onOpenServicePicker: () -> Unit,
    onToggleFavorite: (VpnProfile) -> Unit,
    onToggleLowPriority: (VpnProfile) -> Unit,
    onSaveProfile: (VpnProfile) -> Unit,
    onDeleteProfile: (VpnProfile) -> Unit,
    onImportRawText: (String) -> Unit,
    onAddSubscription: (name: String, url: String, intervalHours: Int) -> Unit,
    onSelectSubscription: (String?) -> Unit = {},
    onToggleSubscriptionPaused: (Subscription) -> Unit = {},
    onEditSubscription: (Subscription, name: String, url: String, intervalHours: Int, refreshAfterSave: Boolean) -> Unit = { _, _, _, _, _ -> },
    onRefreshSubscription: (Subscription) -> Unit,
    onRefreshAllSubscriptions: () -> Unit,
    onDeleteSubscription: (Subscription) -> Unit,
    onPickQrImage: () -> Unit,
    onImportFile: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val clipboard = LocalClipboardManager.current

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Nodes, 1 = Subscriptions
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("all") }
    var sortBy by remember { mutableStateOf(NodeSort.PING) }
    var showSortMenu by remember { mutableStateOf(false) }

    var showImportSheet by remember { mutableStateOf(false) }
    var showAddSubDialog by remember { mutableStateOf(false) }
    var editingSubscription by remember { mutableStateOf<Subscription?>(null) }
    var showQrScanner by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<VpnProfile?>(null) }
    var showCreateProfile by remember { mutableStateOf(false) }
    var qrShareProfile by remember { mutableStateOf<VpnProfile?>(null) }
    var jsonPreviewProfile by remember { mutableStateOf<VpnProfile?>(null) }

    val profiles = (profilesState as? UiState.Success)?.data ?: emptyList()
    val subscriptions = (subscriptionsState as? UiState.Success)?.data ?: emptyList()
    val pausedSubIds = remember(subscriptions) {
        subscriptions.asSequence().filter { it.paused }.map { it.id }.toSet()
    }
    val effectiveSelectedSubId = remember(subscriptions, selectedSubscriptionId) {
        SubscriptionScopeFilter.effectiveSelectedSubscriptionId(subscriptions, selectedSubscriptionId)
    }

    val filterChips = remember(profiles, strings.filterAll, strings.filterFavorites) {
        val presentProtocols = profiles.map { it.protocol.trim().lowercase() }.toSet()
        val hasReality = profiles.any { it.security.equals("reality", ignoreCase = true) }
        val knownProtocols = listOf(
            "vless" to "VLESS",
            "warp" to "WARP",
            "hysteria2" to "Hy2",
            "trojan" to "Trojan",
            "vmess" to "VMess",
            "shadowsocks" to "SS",
            "wireguard" to "WG"
        )
        buildList {
            add("all" to strings.filterAll)
            add("fav" to strings.filterFavorites)
            if (hasReality) add("reality" to "Reality")
            knownProtocols.forEach { (key, label) ->
                if (key in presentProtocols) add(key to label)
            }
            val knownKeys = knownProtocols.map { it.first }.toSet()
            presentProtocols
                .filter { it.isNotEmpty() && it !in knownKeys }
                .sorted()
                .forEach { proto -> add(proto to proto.uppercase()) }
        }
    }

    LaunchedEffect(filterChips) {
        if (filterChips.none { it.first == activeFilter }) {
            activeFilter = "all"
        }
    }

    val filteredProfiles = remember(
        profiles,
        searchQuery,
        activeFilter,
        sortBy,
        isFastestStrategy,
        effectiveSelectedSubId
    ) {
        val q = searchQuery.trim().lowercase()
        profiles
            .filter { p ->
                val matchesSub = effectiveSelectedSubId == null || p.subscriptionId == effectiveSelectedSubId
                val matchesFilter = when (activeFilter) {
                    "all" -> true
                    "fav" -> p.favorite
                    "reality" -> p.security.equals("reality", ignoreCase = true)
                    else -> p.protocol.equals(activeFilter, ignoreCase = true)
                }
                val matchesQuery = q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.address.lowercase().contains(q) ||
                    p.sni.lowercase().contains(q) ||
                    p.protocol.lowercase().contains(q)
                matchesSub && matchesFilter && matchesQuery
            }
            .sortedWith(
                when (sortBy) {
                    NodeSort.PING -> compareBy<VpnProfile>(
                        {
                            when {
                                it.favorite -> 0
                                it.lowPriority -> 2
                                else -> 1
                            }
                        },
                        { if (isFastestStrategy && it.lastSpeedKbps > 0) 0 else 1 },
                        { if (isFastestStrategy && it.lastSpeedKbps > 0) -it.lastSpeedKbps else 0 },
                        {
                            when {
                                it.lastPingMs in 1..60000 -> it.lastPingMs
                                it.lastPingMs == -1 -> 90000
                                else -> 99999
                            }
                        }
                    ).thenBy { it.name.lowercase() }
                    NodeSort.NAME -> compareBy { it.name.lowercase() }
                    NodeSort.RECENT -> compareByDescending { it.createdAt?.seconds ?: 0L }
                }
            )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Top bar: title + actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.navProxies,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalIconButton(
                        onClick = { showQrScanner = true },
                        modifier = Modifier.testTag("proxies_qr_scan_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = strings.importQrCamera
                        )
                    }
                    if (activeTab == 0) {
                        Box {
                            FilledTonalIconButton(onClick = { showSortMenu = true }) {
                                Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = strings.sortPing)
                            }
                            DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text(strings.sortPing) },
                                    onClick = { sortBy = NodeSort.PING; showSortMenu = false }
                                )
                                DropdownMenuItem(
                                    text = { Text(strings.sortName) },
                                    onClick = { sortBy = NodeSort.NAME; showSortMenu = false }
                                )
                                DropdownMenuItem(
                                    text = { Text(strings.sortRecent) },
                                    onClick = { sortBy = NodeSort.RECENT; showSortMenu = false }
                                )
                            }
                        }
                        FilledTonalIconButton(
                            onClick = onOpenServicePicker,
                            enabled = profiles.isNotEmpty(),
                            modifier = Modifier.testTag("proxies_find_for_service")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TravelExplore,
                                contentDescription = strings.servicePickerTitle
                            )
                        }
                        FilledTonalIconButton(
                            onClick = onPingAll,
                            enabled = !isPingingAll && profiles.isNotEmpty(),
                            modifier = Modifier.testTag("proxies_ping_all")
                        ) {
                            if (isPingingAll) {
                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.Speed, contentDescription = strings.pingAll)
                            }
                        }
                    } else {
                        FilledTonalIconButton(
                            onClick = onRefreshAllSubscriptions,
                            enabled = !isRefreshingSubs && subscriptions.isNotEmpty()
                        ) {
                            if (isRefreshingSubs) {
                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = strings.refreshAll)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Nodes vs Subscriptions switcher
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("tab_nodes")
                ) {
                    Text(
                        text = "${strings.tabNodes} (${profiles.size})",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                SegmentedButton(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("tab_subscriptions")
                ) {
                    Text(
                        text = "${strings.tabSubscriptions} (${subscriptions.size})",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (activeTab == 0) {
                // Search bar + filter chips
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchNodes) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.close)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("proxies_search_input")
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filterChips.forEach { (key, label) ->
                        FilterChip(
                            selected = activeFilter == key,
                            onClick = { activeFilter = key },
                            label = { Text(label, maxLines = 1, softWrap = false) },
                            modifier = Modifier.testTag("filter_chip_$key")
                        )
                    }
                }

                if (subscriptions.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    SubscriptionScopeBar(
                        subscriptions = subscriptions,
                        effectiveSelectedSubId = effectiveSelectedSubId,
                        onSelectSubscription = onSelectSubscription,
                        tagPrefix = "nodes_sub"
                    )
                }

                Spacer(Modifier.height(8.dp))

                when (profilesState) {
                    is UiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is UiState.Error -> {
                        ErrorBanner(profilesState.message)
                    }
                    is UiState.Success -> {
                        val isPureWarp = warpConfig.enabled && warpConfig.modeEnum == WarpMode.DIRECT
                        val q = searchQuery.trim().lowercase()
                        val showBuiltInWarp = (activeFilter == "all" || activeFilter == "warp") &&
                            (q.isEmpty() || "warp".contains(q) || "cloudflare".contains(q) ||
                                strings.warpPureTitle.lowercase().contains(q) ||
                                warpConfig.endpoint.lowercase().contains(q))

                        if (filteredProfiles.isEmpty() && !showBuiltInWarp) {
                            EmptyStateBox(
                                icon = Icons.Rounded.Storage,
                                title = strings.emptyNodesTitle,
                                body = strings.emptyNodesBody,
                                primaryLabel = strings.importClipboard,
                                onPrimary = {
                                    val clip = clipboard.getText()?.text.orEmpty()
                                    onImportRawText(clip)
                                },
                                secondaryLabel = strings.importManual,
                                onSecondary = { showCreateProfile = true }
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 92.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (showBuiltInWarp) {
                                    item(key = "builtin_pure_warp") {
                                        BuiltInWarpNodeCard(
                                            warpConfig = warpConfig,
                                            selected = isPureWarp,
                                            isRegistering = isRegisteringWarp,
                                            onSelect = onSelectPureWarp,
                                            onRegister = onRegisterWarp,
                                            onConfigure = onOpenWarpSettings
                                        )
                                    }
                                }
                                if (filteredProfiles.isEmpty() && activeFilter != "warp") {
                                    item(key = "empty_nodes_hint") {
                                        EmptyStateBox(
                                            icon = Icons.Rounded.Storage,
                                            title = strings.emptyNodesTitle,
                                            body = strings.emptyNodesBody,
                                            primaryLabel = strings.importClipboard,
                                            onPrimary = {
                                                val clip = clipboard.getText()?.text.orEmpty()
                                                onImportRawText(clip)
                                            },
                                            secondaryLabel = strings.importManual,
                                            onSecondary = { showCreateProfile = true },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 12.dp)
                                        )
                                    }
                                } else {
                                    items(filteredProfiles, key = { it.id }) { profile ->
                                        ProfileNodeCard(
                                            profile = profile,
                                            selected = !isPureWarp && profile.id == activeProfileId,
                                            isFromPausedSubscription = SubscriptionScopeFilter.isProfilePaused(
                                                profile = profile,
                                                pausedSubIds = pausedSubIds
                                            ),
                                            isPinging = profile.id in pingingIds,
                                            preferSpeedDisplay = isFastestStrategy,
                                            onClick = { onSelectProfile(profile) },
                                            onPing = { onPingSingle(profile) },
                                            onMeasureSpeed = { onMeasureSpeedSingle(profile) },
                                            onToggleFav = { onToggleFavorite(profile) },
                                            onToggleLowPriority = { onToggleLowPriority(profile) },
                                            onEdit = { editingProfile = profile },
                                            onShowQr = { qrShareProfile = profile },
                                            onCopyUri = {
                                                val uri = profile.rawUri.ifBlank { UriParser.buildUri(profile) }
                                                clipboard.setText(AnnotatedString(uri))
                                                onNotify(strings.copied)
                                            },
                                            onViewJson = { jsonPreviewProfile = profile },
                                            onDelete = { onDeleteProfile(profile) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                when (subscriptionsState) {
                    is UiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is UiState.Error -> ErrorBanner(subscriptionsState.message)
                    is UiState.Success -> {
                        if (subscriptions.isEmpty()) {
                            EmptyStateBox(
                                icon = Icons.Rounded.RssFeed,
                                title = strings.emptySubsTitle,
                                body = strings.emptySubsBody,
                                primaryLabel = strings.importSubscription,
                                onPrimary = { showAddSubDialog = true }
                            )
                        } else {
                            SubscriptionScopeBar(
                                subscriptions = subscriptions,
                                effectiveSelectedSubId = effectiveSelectedSubId,
                                onSelectSubscription = onSelectSubscription,
                                tagPrefix = "subs_tab_scope"
                            )
                            Spacer(Modifier.height(10.dp))
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 92.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(subscriptions, key = { it.id }) { sub ->
                                    SubscriptionCard(
                                        sub = sub,
                                        isSelected = effectiveSelectedSubId == sub.id,
                                        isRefreshing = isRefreshingSubs,
                                        onSelect = {
                                            onSelectSubscription(
                                                if (effectiveSelectedSubId == sub.id) null else sub.id
                                            )
                                        },
                                        onTogglePause = { onToggleSubscriptionPaused(sub) },
                                        onEdit = { editingSubscription = sub },
                                        onRefresh = { onRefreshSubscription(sub) },
                                        onCopyUrl = {
                                            clipboard.setText(AnnotatedString(sub.url))
                                            onNotify(strings.copied)
                                        },
                                        onDelete = { onDeleteSubscription(sub) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // FAB
        ExtendedFloatingActionButton(
            onClick = {
                if (activeTab == 1) showAddSubDialog = true else showImportSheet = true
            },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text(strings.addServer) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_server_fab")
        )
    }

    // Import ModalBottomSheet
    if (showImportSheet) {
        ModalBottomSheet(onDismissRequest = { showImportSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = strings.importSheetTitle,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )
                ImportOptionRow(Icons.Outlined.ContentPaste, strings.importClipboard, strings.importClipboardDesc) {
                    showImportSheet = false
                    onImportRawText(clipboard.getText()?.text.orEmpty())
                }
                ImportOptionRow(Icons.Outlined.Link, strings.importSubscription, strings.importSubscriptionDesc) {
                    showImportSheet = false
                    showAddSubDialog = true
                }
                ImportOptionRow(Icons.Outlined.QrCodeScanner, strings.importQrCamera, strings.importQrCameraDesc) {
                    showImportSheet = false
                    showQrScanner = true
                }
                ImportOptionRow(Icons.Outlined.PhotoLibrary, strings.importQrGallery, strings.importQrGalleryDesc) {
                    showImportSheet = false
                    onPickQrImage()
                }
                ImportOptionRow(Icons.Outlined.Edit, strings.importManual, strings.importManualDesc) {
                    showImportSheet = false
                    showCreateProfile = true
                }
                ImportOptionRow(Icons.Outlined.FolderOpen, strings.importFile, strings.importFileDesc) {
                    showImportSheet = false
                    onImportFile()
                }
            }
        }
    }

    if (showAddSubDialog || editingSubscription != null) {
        SubscriptionEditorDialog(
            initial = editingSubscription,
            onConfirm = { name, url, hours, refreshAfterSave ->
                val target = editingSubscription
                showAddSubDialog = false
                editingSubscription = null
                if (target == null) {
                    onAddSubscription(name, url, hours)
                } else {
                    onEditSubscription(target, name, url, hours, refreshAfterSave)
                }
            },
            onDismiss = {
                showAddSubDialog = false
                editingSubscription = null
            }
        )
    }

    if (showCreateProfile || editingProfile != null) {
        ProfileEditorDialog(
            initial = editingProfile,
            onSave = { p ->
                onSaveProfile(p)
                showCreateProfile = false
                editingProfile = null
            },
            onDismiss = {
                showCreateProfile = false
                editingProfile = null
            }
        )
    }

    if (showQrScanner) {
        QrScannerDialog(
            onScanned = { text ->
                showQrScanner = false
                onImportRawText(text)
            },
            onPickFromGallery = onPickQrImage,
            onDismiss = { showQrScanner = false }
        )
    }

    qrShareProfile?.let { p ->
        QrShareDialog(
            title = p.name,
            uriContent = p.rawUri.ifBlank { UriParser.buildUri(p) },
            onCopied = { onNotify(strings.copied) },
            onDismiss = { qrShareProfile = null }
        )
    }

    jsonPreviewProfile?.let { p ->
        val nodeJson = remember(p, tlsConfig) {
            SingBoxConfigCompiler.compileSingleNodeJson(p, tlsConfig)
        }
        JsonPreviewDialog(
            title = p.name,
            json = nodeJson,
            onCopied = { onNotify(strings.copied) },
            onDismiss = { jsonPreviewProfile = null }
        )
    }
}

@Composable
private fun ImportOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(onClick = onClick, color = MaterialTheme.colorScheme.surface) {
        ListItem(
            leadingContent = {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            },
            headlineContent = { Text(title, style = MaterialTheme.typography.titleSmall) },
            supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall) }
        )
    }
}

@Composable
private fun BuiltInWarpNodeCard(
    warpConfig: WarpConfig,
    selected: Boolean,
    isRegistering: Boolean,
    onSelect: () -> Unit,
    onRegister: () -> Unit,
    onConfigure: () -> Unit
) {
    val strings = LocalStrings.current
    val ready = warpConfig.hasCredentials

    Card(
        onClick = onSelect,
        shape = RoundedCornerShape(20.dp),
        border = if (selected) BorderStroke(1.8.dp, MaterialTheme.colorScheme.tertiary) else liquidGlassBorder(),
        colors = CardDefaults.cardColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("builtin_warp_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.tertiaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = strings.warpPureTitle,
                        modifier = Modifier.size(22.dp),
                        tint = if (selected) MaterialTheme.colorScheme.onTertiary
                        else MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = strings.activeNode,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Text(
                            text = strings.warpPureTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = strings.warpPureDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(5.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProtocolPill(
                            text = "WARP",
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        ProtocolPill(
                            text = "DIRECT",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        if (warpConfig.noiseEnabled) {
                            ProtocolPill(
                                text = "NOISE ${warpConfig.noiseMode}",
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ProtocolPill(
                            text = if (ready) strings.warpPureKeyReady else strings.warpPureNoKey,
                            containerColor = if (ready)
                                MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.errorContainer,
                            contentColor = if (ready)
                                MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = warpConfig.endpoint,
                        style = MonoTextStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onConfigure,
                    modifier = Modifier.testTag("builtin_warp_configure")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = strings.warpPureConfigure,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!ready) {
                FilledTonalButton(
                    onClick = onRegister,
                    enabled = !isRegistering,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("builtin_warp_register")
                ) {
                    if (isRegistering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.warpAutoRegister,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ProfileNodeCard(
    profile: VpnProfile,
    selected: Boolean,
    isFromPausedSubscription: Boolean = false,
    isPinging: Boolean,
    preferSpeedDisplay: Boolean = false,
    onClick: () -> Unit,
    onPing: () -> Unit,
    onMeasureSpeed: () -> Unit = onPing,
    onToggleFav: () -> Unit,
    onToggleLowPriority: () -> Unit,
    onEdit: () -> Unit,
    onShowQr: () -> Unit,
    onCopyUri: () -> Unit,
    onViewJson: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalStrings.current
    val haptic = LocalHapticFeedback.current
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        border = liquidGlassBorder(highlighted = selected)
            ?: if (selected) BorderStroke(1.8.dp, MaterialTheme.colorScheme.primary) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (selected)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f)
            else MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isFromPausedSubscription && !selected) 0.68f else 1f)
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    menuExpanded = true
                }
            )
            .testTag("profile_node_card_${profile.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = strings.activeNode,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    ServerPriorityIndicators(profile)
                }
                Spacer(Modifier.height(5.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProtocolPill(profile.protocol)
                    if (profile.security != "none") {
                        ProtocolPill(
                            text = profile.security,
                            containerColor = if (profile.security == "reality")
                                MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = if (profile.security == "reality")
                                MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                    if (profile.transport != "tcp" && profile.transport != "udp") {
                        ProtocolPill(
                            text = profile.transport,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isFromPausedSubscription) {
                        ProtocolPill(
                            text = strings.subPausedBadge,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = buildString {
                        append("${profile.address}:${profile.port}")
                        if (profile.sni.isNotBlank() && profile.sni != profile.address) {
                            append(" • ${profile.sni}")
                        }
                        if (profile.lastSpeedKbps > 0 && !preferSpeedDisplay) {
                            append(" • ")
                            append(
                                ServerSpeedProber.formatSpeed(
                                    profile.lastSpeedKbps,
                                    strings.speedUnitMbps,
                                    strings.speedUnitKbps
                                )
                            )
                        }
                    },
                    style = MonoTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            PingBadge(
                pingMs = profile.lastPingMs,
                isTesting = isPinging,
                modifier = Modifier.padding(horizontal = 4.dp),
                speedKbps = profile.lastSpeedKbps,
                preferSpeedDisplay = preferSpeedDisplay
            )

            IconButton(onClick = onToggleFav) {
                Icon(
                    imageVector = if (profile.favorite) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                    contentDescription = strings.filterFavorites,
                    tint = if (profile.favorite) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = null)
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    ServerPriorityMenuItems(
                        profile = profile,
                        onToggleFavorite = onToggleFav,
                        onToggleLowPriority = onToggleLowPriority,
                        onDismiss = { menuExpanded = false }
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Rounded.Speed, contentDescription = null) },
                        text = { Text(strings.ping) },
                        onClick = { menuExpanded = false; onPing() }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Rounded.Speed, contentDescription = null) },
                        text = { Text(strings.speedTestAction) },
                        onClick = { menuExpanded = false; onMeasureSpeed() },
                        modifier = Modifier.testTag("profile_node_speed_test_${profile.id}")
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                        text = { Text(strings.edit) },
                        onClick = { menuExpanded = false; onEdit() }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Outlined.QrCode2, contentDescription = null) },
                        text = { Text(strings.showQr) },
                        onClick = { menuExpanded = false; onShowQr() }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) },
                        text = { Text(strings.copyUri) },
                        onClick = { menuExpanded = false; onCopyUri() }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Outlined.Code, contentDescription = null) },
                        text = { Text(strings.viewJson) },
                        onClick = { menuExpanded = false; onViewJson() }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                        text = { Text(strings.delete, color = MaterialTheme.colorScheme.error) },
                        onClick = { menuExpanded = false; onDelete() }
                    )
                }
            }
        }
    }
}

@Composable
private fun SubscriptionScopeBar(
    subscriptions: List<Subscription>,
    effectiveSelectedSubId: String?,
    onSelectSubscription: (String?) -> Unit,
    tagPrefix: String
) {
    val strings = LocalStrings.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = effectiveSelectedSubId == null,
            onClick = { onSelectSubscription(null) },
            leadingIcon = if (effectiveSelectedSubId == null) {
                {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                null
            },
            label = { Text(strings.subAllActive, maxLines = 1, softWrap = false) },
            modifier = Modifier.testTag("${tagPrefix}_all")
        )
        subscriptions.forEach { sub ->
            val selected = effectiveSelectedSubId == sub.id
            FilterChip(
                selected = selected,
                onClick = { onSelectSubscription(sub.id) },
                leadingIcon = when {
                    sub.paused -> {
                        {
                            Icon(
                                imageVector = Icons.Outlined.PauseCircle,
                                contentDescription = strings.subPausedBadge,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    selected -> {
                        {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = strings.subSelected,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    else -> null
                },
                label = {
                    Text(
                        text = sub.name,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .widthIn(max = 160.dp)
                            .alpha(if (sub.paused) 0.65f else 1f)
                    )
                },
                modifier = Modifier.testTag("${tagPrefix}_${sub.id}")
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SubscriptionCard(
    sub: Subscription,
    isSelected: Boolean,
    isRefreshing: Boolean,
    onSelect: () -> Unit,
    onTogglePause: () -> Unit,
    onEdit: () -> Unit,
    onRefresh: () -> Unit,
    onCopyUrl: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalStrings.current
    var menuExpanded by remember { mutableStateOf(false) }
    val quotaStatus = remember(sub) { SubscriptionQuotaEvaluator.evaluate(sub) }

    Card(
        shape = RoundedCornerShape(20.dp),
        border = when {
            isSelected -> BorderStroke(1.8.dp, MaterialTheme.colorScheme.primary)
            else -> liquidGlassBorder()
        },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (sub.paused) 0.76f else 1f)
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(
                onClick = onSelect,
                onLongClick = { menuExpanded = true }
            )
            .testTag("sub_card_${sub.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = strings.subSelected,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        } else if (sub.paused) {
                            Icon(
                                imageVector = Icons.Outlined.PauseCircle,
                                contentDescription = strings.subPausedBadge,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = sub.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    Text(
                        text = "${sub.nodeCount} ${strings.nodesCount} • ${if (sub.lastUpdatedEpochSec > 0) formatEpochDate(sub.lastUpdatedEpochSec) else strings.neverUpdated}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier.testTag("sub_pause_btn_${sub.id}")
                    ) {
                        Icon(
                            imageVector = if (sub.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = if (sub.paused) strings.subResume else strings.subPause,
                            tint = if (sub.paused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        enabled = !isRefreshing && !sub.paused,
                        modifier = Modifier.testTag("sub_refresh_btn_${sub.id}")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = strings.refresh)
                    }
                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("sub_menu_btn_${sub.id}")
                        ) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = strings.editSubTitle)
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (sub.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                        contentDescription = null
                                    )
                                },
                                text = { Text(if (sub.paused) strings.subResume else strings.subPause) },
                                onClick = { menuExpanded = false; onTogglePause() }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                                text = { Text(strings.edit) },
                                onClick = { menuExpanded = false; onEdit() }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null) },
                                text = { Text(if (isSelected) strings.subAllActive else strings.subUse) },
                                onClick = { menuExpanded = false; onSelect() }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) },
                                text = { Text(strings.copy) },
                                onClick = { menuExpanded = false; onCopyUrl() }
                            )
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                },
                                text = { Text(strings.delete, color = MaterialTheme.colorScheme.error) },
                                onClick = { menuExpanded = false; onDelete() }
                            )
                        }
                    }
                }
            }

            if (quotaStatus.shouldShowQuotaSection) {
                val barColor = when {
                    quotaStatus.isExhausted || quotaStatus.isExpired -> MaterialTheme.colorScheme.error
                    quotaStatus.isNearQuota || quotaStatus.isExpiringSoon -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.primary
                }
                if (quotaStatus.hasTrafficLimit) {
                    LinearProgressIndicator(
                        progress = { quotaStatus.usageRatio },
                        color = barColor,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape)
                            .testTag("sub_quota_bar_${sub.id}")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val trafficText = if (quotaStatus.hasTrafficLimit) {
                        "${strings.trafficUsed}: ${formatBytes(quotaStatus.usedBytes)} / ${formatBytes(quotaStatus.totalBytes)} (${quotaStatus.usagePercent}%)"
                    } else if (quotaStatus.hasTrafficTelemetry) {
                        "${strings.trafficUsed}: ${formatBytes(quotaStatus.usedBytes)} • ${strings.unlimited}"
                    } else {
                        "${strings.trafficUsed}: ${strings.unlimited}"
                    }
                    Text(
                        text = trafficText,
                        style = MonoTextStyle,
                        color = if (quotaStatus.isExhausted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    val expiryText = when {
                        quotaStatus.isExpired -> "${strings.subExpiredBadge} (${formatEpochDate(quotaStatus.expireEpochSec)})"
                        quotaStatus.expireEpochSec > 0L -> {
                            val days = quotaStatus.daysRemaining
                            val base = "${strings.expiresOn}: ${formatEpochDate(quotaStatus.expireEpochSec)}"
                            if (days != null) "$base • ${String.format(strings.subDaysLeftShort, days)}" else base
                        }
                        else -> strings.unlimited
                    }
                    val expiryColor = when {
                        quotaStatus.isExpired -> MaterialTheme.colorScheme.error
                        quotaStatus.isExpiringSoon -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Text(
                        text = expiryText,
                        style = MaterialTheme.typography.labelSmall,
                        color = expiryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("sub_expiry_text_${sub.id}")
                    )
                }
                if (quotaStatus.hasTrafficLimit && !quotaStatus.isExhausted) {
                    Text(
                        text = String.format(strings.subRemainingLabel, formatBytes(quotaStatus.remainingBytes)),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (quotaStatus.isNearQuota) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Text(
                    text = sub.url,
                    style = MonoTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (sub.paused) {
                        ProtocolPill(
                            text = strings.subPausedBadge,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    } else if (isSelected) {
                        ProtocolPill(
                            text = strings.subSelected,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (quotaStatus.isExhausted) {
                        ProtocolPill(
                            text = strings.subQuotaExhaustedBadge,
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    } else if (quotaStatus.isNearQuota) {
                        ProtocolPill(
                            text = strings.subQuotaNearlyFullBadge,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                    if (quotaStatus.isExpired) {
                        ProtocolPill(
                            text = strings.subExpiredBadge,
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    if (sub.autoUpdateHours > 0) {
                        ProtocolPill(
                            text = "${sub.autoUpdateHours}h",
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sub_edit_btn_${sub.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(strings.edit, maxLines = 1, softWrap = false)
                    }
                    if (isSelected) {
                        Button(
                            onClick = onSelect,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sub_use_btn_${sub.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(strings.subSelected, maxLines = 1, softWrap = false)
                        }
                    } else {
                        FilledTonalButton(
                            onClick = onSelect,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sub_use_btn_${sub.id}")
                        ) {
                            Text(
                                text = if (sub.paused) strings.subResume else strings.subUse,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubscriptionEditorDialog(
    initial: Subscription?,
    onConfirm: (name: String, url: String, intervalHours: Int, refreshAfterSave: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    val isEdit = initial != null
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var url by remember(initial) { mutableStateOf(initial?.url.orEmpty()) }
    var interval by remember(initial) {
        mutableStateOf((initial?.autoUpdateHours ?: 12).toString())
    }
    var refreshAfterSave by remember(initial) { mutableStateOf(false) }
    val urlChanged = isEdit && url.trim() != initial?.url?.trim()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) strings.editSubTitle else strings.addSubTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.subNameLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sub_name_input")
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(strings.subUrlLabel) },
                    placeholder = { Text("https://…") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sub_url_input")
                )
                OutlinedTextField(
                    value = interval,
                    onValueChange = { interval = it.filter(Char::isDigit).take(3) },
                    label = { Text(strings.subIntervalLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sub_interval_input")
                )
                if (isEdit && initial?.paused != true) {
                    Surface(
                        onClick = { refreshAfterSave = !refreshAfterSave },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sub_refresh_on_save_row")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = refreshAfterSave || urlChanged,
                                onCheckedChange = { refreshAfterSave = it }
                            )
                            Text(
                                text = strings.subRefreshOnSave,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, maxLines = 1, softWrap = false)
            }
        },
        confirmButton = {
            Button(
                enabled = url.trim().length >= 8,
                onClick = {
                    onConfirm(
                        name,
                        url,
                        interval.toIntOrNull() ?: 12,
                        refreshAfterSave || urlChanged
                    )
                },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier.testTag("sub_save_button")
            ) {
                Text(
                    text = if (isEdit) strings.save else strings.fetchAndSave,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    )
}

@Composable
private fun EmptyStateBox(
    icon: ImageVector,
    title: String,
    body: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
    modifier: Modifier = Modifier.fillMaxSize()
) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPrimary,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(primaryLabel, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            if (secondaryLabel != null && onSecondary != null) {
                OutlinedButton(
                    onClick = onSecondary,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(secondaryLabel, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(16.dp)
        )
    }
}
