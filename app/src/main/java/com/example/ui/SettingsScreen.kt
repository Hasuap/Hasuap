package com.example.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.AltRoute
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.core.AppUpdateChecker
import com.example.core.AppUpdateState
import com.example.core.CompiledSingBoxResult
import com.example.data.CoreEnginePreference
import com.example.data.HwidConfig
import com.example.data.LocalAppPrefs
import com.example.data.StealthKeepAliveConfig
import com.example.data.TunnelMode
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.model.AutoSelectStrategy
import com.example.model.CoreEngineStatus
import com.example.model.IncyPreset
import com.example.model.InstalledAppInfo
import com.example.model.LogEntry
import com.example.model.RoutingRule
import com.example.model.SplitTunnelMode
import com.example.model.TunnelSettings
import com.example.model.VpnProfile
import com.example.model.WarpEndpointResult
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.liquidGlassBorder
import com.example.ui.theme.ThemeMode
import com.example.vpn.HasuapQuickSettingsTileService
import com.example.vpn.RootProbeStatus
import com.google.firebase.auth.FirebaseUser

enum class SettingsSection {
    MAIN,
    TUNING,
    HWID,
    AUTO_SELECT,
    ROUTING,
    SPLIT_TUNNEL,
    CORE_NETWORK,
    STEALTH_KEEPALIVE,
    APPEARANCE,
    BACKUP,
    ACCOUNT,
    LOGS,
    JSON_INSPECTOR,
    GUIDE
}

@Composable
fun SettingsScreen(
    user: FirebaseUser?,
    localPrefs: LocalAppPrefs,
    settings: TunnelSettings,
    profiles: List<VpnProfile> = emptyList(),
    isPingingAll: Boolean = false,
    routingRules: List<RoutingRule>,
    installedApps: List<InstalledAppInfo>,
    coreStatus: CoreEngineStatus,
    compiledConfig: CompiledSingBoxResult,
    logs: List<LogEntry>,
    hasLocalDataToMigrate: Boolean,
    isMigratingLocal: Boolean,
    rootStatus: RootProbeStatus,
    isRunningRootAction: Boolean,
    requestedSection: SettingsSection? = null,
    onConsumeRequestedSection: () -> Unit = {},
    onUpdateSettings: ((TunnelSettings) -> TunnelSettings) -> Unit,
    onSaveAutoSelectSettings: ((TunnelSettings) -> TunnelSettings) -> Unit = onUpdateSettings,
    onSavePingAutoRefresh: (Boolean, Int) -> Unit = { _, _ -> },
    onAutoPickForService: (serviceId: String, customUrl: String) -> Unit = { _, _ -> },
    onPingAll: () -> Unit = {},
    onMeasureDownloadSpeeds: () -> Unit = onPingAll,
    onAddRule: (RoutingRule) -> Unit,
    onToggleRule: (RoutingRule) -> Unit,
    onDeleteRule: (RoutingRule) -> Unit,
    onLoadInstalledApps: () -> Unit,
    onToggleSplitPackage: (String) -> Unit,
    onUpdateHwid: ((HwidConfig) -> HwidConfig) -> Unit,
    onRegenerateHwid: () -> Unit,
    onCoreEngineChange: (CoreEnginePreference) -> Unit,
    onSelectTunnelMode: (TunnelMode) -> Unit,
    onUpdateStealth: ((StealthKeepAliveConfig) -> StealthKeepAliveConfig) -> Unit,
    onCheckRoot: () -> Unit,
    onSetRootVpnIconHidden: (Boolean) -> Unit,
    onClearRootGlobalProxy: () -> Unit,
    onApplyRootDozeWhitelist: (Boolean) -> Unit,
    onApplyRootBgUnrestricted: (Boolean) -> Unit,
    onApplyRootOomNow: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onThemePaletteChange: (AppThemePalette) -> Unit = {},
    onDynamicColorChange: (Boolean) -> Unit,
    onNewYearThemeChange: (Boolean) -> Unit = {},
    onOpenTileEditor: (TileEditorTab) -> Unit = {},
    onExportSingBoxJson: () -> Unit,
    onExportUriPlain: () -> Unit,
    onExportUriBase64: () -> Unit,
    onExportZipBackup: () -> Unit,
    onExportLogs: () -> Unit,
    onImportBackupFile: () -> Unit,
    onClearLogs: () -> Unit,
    onAuthSuccess: () -> Unit,
    onSignOut: () -> Unit,
    onMigrateLocalToCloud: () -> Unit,
    onClearData: () -> Unit,
    onNotify: (String) -> Unit,
    updateState: AppUpdateState = AppUpdateState.Idle,
    onCheckForUpdates: () -> Unit = {},
    isRegisteringWarp: Boolean = false,
    isScanningWarp: Boolean = false,
    warpScanResults: List<WarpEndpointResult> = emptyList(),
    requestedTuningTab: Int? = null,
    onConsumeRequestedTuningTab: () -> Unit = {},
    onApplyPreset: (IncyPreset) -> Unit = {},
    onRegisterWarp: () -> Unit = {},
    onScanWarpEndpoints: () -> Unit = {},
    onSaveWarpAsNode: () -> Unit = {},
    onRunSetupWizard: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var section by remember { mutableStateOf(SettingsSection.MAIN) }
    var activeTuningTab by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(requestedSection) {
        if (requestedSection != null) {
            section = requestedSection
            onConsumeRequestedSection()
        }
    }

    when (section) {
        SettingsSection.TUNING -> {
            BackHandler { section = SettingsSection.MAIN }
            TuningScreen(
                settings = settings,
                isRegisteringWarp = isRegisteringWarp,
                isScanningWarp = isScanningWarp,
                warpScanResults = warpScanResults,
                onApplyPreset = onApplyPreset,
                onUpdateSettings = onUpdateSettings,
                onRegisterWarp = onRegisterWarp,
                onScanWarpEndpoints = onScanWarpEndpoints,
                onSaveWarpAsNode = onSaveWarpAsNode,
                requestedTab = activeTuningTab ?: requestedTuningTab,
                onConsumeRequestedTab = {
                    activeTuningTab = null
                    onConsumeRequestedTuningTab()
                },
                onBack = { section = SettingsSection.MAIN },
                modifier = modifier
            )
        }

        SettingsSection.HWID -> {
            BackHandler { section = SettingsSection.MAIN }
            HwidSettingsSubScreen(
                hwidConfig = localPrefs.hwid,
                onUpdateHwid = onUpdateHwid,
                onRegenerateHwid = onRegenerateHwid,
                onBack = { section = SettingsSection.MAIN },
                onNotify = onNotify,
                modifier = modifier
            )
        }

        SettingsSection.AUTO_SELECT -> {
            BackHandler { section = SettingsSection.MAIN }
            AutoSelectSettingsSubScreen(
                settings = settings,
                profiles = profiles,
                selectedProfileId = localPrefs.selectedProfileId,
                customServiceTiles = localPrefs.customServiceTiles,
                isPingingAll = isPingingAll,
                pingAutoRefreshEnabled = localPrefs.pingAutoRefreshEnabled,
                pingAutoRefreshMinutes = localPrefs.sanitizedPingAutoRefreshMinutes,
                onPingAll = onPingAll,
                onMeasureDownloadSpeeds = onMeasureDownloadSpeeds,
                onSaveAutoSelectSettings = onSaveAutoSelectSettings,
                onSavePingAutoRefresh = onSavePingAutoRefresh,
                onAutoPickForService = onAutoPickForService,
                onBack = { section = SettingsSection.MAIN },
                onNotify = onNotify,
                modifier = modifier
            )
        }

        SettingsSection.ROUTING -> {
            BackHandler { section = SettingsSection.MAIN }
            RoutingSettingsSubScreen(
                settings = settings,
                rules = routingRules,
                onUpdateSettings = onUpdateSettings,
                onAddRule = onAddRule,
                onToggleRule = onToggleRule,
                onDeleteRule = onDeleteRule,
                onBack = { section = SettingsSection.MAIN },
                onNotify = onNotify,
                modifier = modifier
            )
        }

        SettingsSection.SPLIT_TUNNEL -> {
            BackHandler { section = SettingsSection.MAIN }
            SplitTunnelSubScreen(
                settings = settings,
                installedApps = installedApps,
                onUpdateSettings = onUpdateSettings,
                onLoadInstalledApps = onLoadInstalledApps,
                onToggleSplitPackage = onToggleSplitPackage,
                onBack = { section = SettingsSection.MAIN },
                modifier = modifier
            )
        }

        SettingsSection.CORE_NETWORK -> {
            BackHandler { section = SettingsSection.MAIN }
            CoreNetworkSubScreen(
                settings = settings,
                coreEngine = localPrefs.coreEngine,
                coreStatus = coreStatus,
                compiledConfig = compiledConfig,
                logs = logs,
                coreMemoryLimit = localPrefs.stealth.coreMemoryLimit,
                onToggleCoreMemoryLimit = { enabled ->
                    onUpdateStealth { it.copy(coreMemoryLimit = enabled) }
                },
                onCoreEngineChange = onCoreEngineChange,
                onUpdateSettings = onUpdateSettings,
                onOpenJsonInspector = { section = SettingsSection.JSON_INSPECTOR },
                onOpenLogs = { section = SettingsSection.LOGS },
                onOpenAutoSelect = { section = SettingsSection.AUTO_SELECT },
                onBack = { section = SettingsSection.MAIN },
                onNotify = onNotify,
                modifier = modifier
            )
        }

        SettingsSection.STEALTH_KEEPALIVE -> {
            BackHandler { section = SettingsSection.MAIN }
            AdvancedStealthSubScreen(
                stealth = localPrefs.stealth,
                rootStatus = rootStatus,
                isRunningRootAction = isRunningRootAction,
                onSelectTunnelMode = onSelectTunnelMode,
                onUpdateStealth = onUpdateStealth,
                onCheckRoot = onCheckRoot,
                onSetRootVpnIconHidden = onSetRootVpnIconHidden,
                onClearRootGlobalProxy = onClearRootGlobalProxy,
                onApplyRootDozeWhitelist = onApplyRootDozeWhitelist,
                onApplyRootBgUnrestricted = onApplyRootBgUnrestricted,
                onApplyRootOomNow = onApplyRootOomNow,
                onBack = { section = SettingsSection.MAIN },
                onNotify = onNotify,
                modifier = modifier
            )
        }

        SettingsSection.APPEARANCE -> {
            BackHandler { section = SettingsSection.MAIN }
            val screenContext = LocalContext.current
            val screenStrings = LocalStrings.current
            AppearanceSubScreen(
                localPrefs = localPrefs,
                rootStatus = rootStatus,
                onLanguageChange = onLanguageChange,
                onThemeModeChange = onThemeModeChange,
                onThemePaletteChange = onThemePaletteChange,
                onDynamicColorChange = onDynamicColorChange,
                onNewYearThemeChange = onNewYearThemeChange,
                onUpdateStealth = onUpdateStealth,
                onSetRootVpnIconHidden = onSetRootVpnIconHidden,
                onOpenTileEditor = onOpenTileEditor,
                onRunSetupWizard = onRunSetupWizard,
                onRequestAddSystemTile = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        HasuapQuickSettingsTileService.requestAddSystemTile(screenContext) { outcome ->
                            when (outcome) {
                                HasuapQuickSettingsTileService.TileAddOutcome.ADDED ->
                                    onNotify(screenStrings.qsSystemTileAdded)
                                HasuapQuickSettingsTileService.TileAddOutcome.ALREADY_ADDED ->
                                    onNotify(screenStrings.qsSystemTileAlreadyAdded)
                                HasuapQuickSettingsTileService.TileAddOutcome.DECLINED ->
                                    onNotify(screenStrings.qsSystemTileDeclined)
                                HasuapQuickSettingsTileService.TileAddOutcome.UNAVAILABLE ->
                                    onNotify(screenStrings.qsSystemTileDescLegacy)
                            }
                        }
                    } else {
                        onNotify(screenStrings.qsSystemTileDescLegacy)
                    }
                },
                onBack = { section = SettingsSection.MAIN },
                onNotify = onNotify,
                modifier = modifier
            )
        }

        SettingsSection.BACKUP -> {
            BackHandler { section = SettingsSection.MAIN }
            BackupSubScreen(
                onExportSingBoxJson = onExportSingBoxJson,
                onExportUriPlain = onExportUriPlain,
                onExportUriBase64 = onExportUriBase64,
                onExportZipBackup = onExportZipBackup,
                onImportBackupFile = onImportBackupFile,
                onBack = { section = SettingsSection.MAIN },
                modifier = modifier
            )
        }

        SettingsSection.ACCOUNT -> {
            BackHandler { section = SettingsSection.MAIN }
            AccountSubScreen(
                user = user,
                hasLocalDataToMigrate = hasLocalDataToMigrate,
                isMigratingLocal = isMigratingLocal,
                onAuthSuccess = onAuthSuccess,
                onSignOut = onSignOut,
                onMigrateLocalToCloud = onMigrateLocalToCloud,
                onClearData = onClearData,
                onBack = { section = SettingsSection.MAIN },
                modifier = modifier
            )
        }

        SettingsSection.LOGS -> {
            BackHandler { section = SettingsSection.MAIN }
            LiveLogsSubScreen(
                logs = logs,
                onBack = { section = SettingsSection.MAIN },
                onClear = onClearLogs,
                onExport = onExportLogs,
                onNotify = onNotify,
                modifier = modifier
            )
        }

        SettingsSection.JSON_INSPECTOR -> {
            BackHandler { section = SettingsSection.MAIN }
            JsonInspectorSubScreen(
                compiled = compiledConfig,
                onBack = { section = SettingsSection.MAIN },
                onExport = onExportSingBoxJson,
                onNotify = onNotify,
                modifier = modifier
            )
        }

        SettingsSection.GUIDE -> {
            BackHandler { section = SettingsSection.MAIN }
            SettingsGuideSubScreen(
                onBack = { section = SettingsSection.MAIN },
                onNavigateToSection = { target, tuningTab ->
                    activeTuningTab = tuningTab
                    section = target
                },
                modifier = modifier
            )
        }

        SettingsSection.MAIN -> {
            MainSettingsHub(
                user = user,
                localPrefs = localPrefs,
                settings = settings,
                routingRulesCount = routingRules.size,
                coreStatus = coreStatus,
                compiledConfig = compiledConfig,
                logCount = logs.size,
                hasLocalDataToMigrate = hasLocalDataToMigrate,
                updateState = updateState,
                onCheckForUpdates = onCheckForUpdates,
                onNotify = onNotify,
                onOpenSection = { section = it },
                onOpenTuningTab = { tab ->
                    activeTuningTab = tab
                    section = SettingsSection.TUNING
                },
                onToggleHwid = { enabled -> onUpdateHwid { it.copy(enabled = enabled) } },
                modifier = modifier
            )
        }
    }
}

private data class SettingsSearchItem(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val section: SettingsSection,
    val icon: ImageVector,
    val iconBg: Color? = null,
    val iconTint: Color? = null,
    val tuningTab: Int? = null,
    val keywords: List<String> = emptyList(),
    val directAction: (() -> Unit)? = null
)

@Composable
private fun MainSettingsHub(
    user: FirebaseUser?,
    localPrefs: LocalAppPrefs,
    settings: TunnelSettings,
    routingRulesCount: Int,
    coreStatus: CoreEngineStatus,
    compiledConfig: CompiledSingBoxResult,
    logCount: Int,
    hasLocalDataToMigrate: Boolean,
    updateState: AppUpdateState,
    onCheckForUpdates: () -> Unit,
    onNotify: (String) -> Unit,
    onOpenSection: (SettingsSection) -> Unit,
    onOpenTuningTab: (Int) -> Unit = {},
    onToggleHwid: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = searchQuery.isNotBlank()) {
        searchQuery = ""
    }

    var showCoreDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    if (showCoreDialog) {
        CoreEngineInfoDialog(status = coreStatus, onDismiss = { showCoreDialog = false })
    }

    if (showAboutDialog) {
        val openBrowser: (String) -> Unit = { url ->
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        }
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            icon = {
                Icon(
                    Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text(strings.aboutTitle) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.aboutSubtitle.replace("1.0.0", BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = strings.aboutLicense,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.aboutCredits,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = { openBrowser(AppUpdateChecker.GITHUB_REPO_URL) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("about_github_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(strings.aboutGithubButton)
                    }
                    OutlinedButton(
                        onClick = {
                            openBrowser(
                                AppUpdateChecker.githubGuideUrl(
                                    isRussian = strings.lang == com.example.i18n.AppLanguage.RU
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("about_github_guide_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(strings.aboutGithubGuideButton)
                    }
                    FilledTonalButton(
                        onClick = onCheckForUpdates,
                        enabled = updateState !is AppUpdateState.Checking,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("about_check_updates_button")
                    ) {
                        if (updateState is AppUpdateState.Checking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(strings.updateChecking)
                        } else {
                            Icon(
                                Icons.Outlined.SystemUpdate,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(strings.updateCheckButton)
                        }
                    }
                    when (val upd = updateState) {
                        is AppUpdateState.UpdateAvailable -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = String.format(
                                            strings.updateAvailableInline,
                                            upd.info.latestTag,
                                            BuildConfig.VERSION_NAME
                                        ),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    if (upd.info.releaseNotes.isNotBlank()) {
                                        Text(
                                            text = upd.info.releaseNotes.take(240),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            openBrowser(upd.info.apkDownloadUrl ?: upd.info.releaseUrl)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("about_download_update_button")
                                    ) {
                                        Text(strings.updateDownloadButton)
                                    }
                                }
                            }
                        }
                        is AppUpdateState.UpToDate -> {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = String.format(strings.updateUpToDate, upd.info.latestTag),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                        is AppUpdateState.Error -> {
                            Text(
                                text = "${strings.updateCheckFailed}: ${upd.message}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        else -> {
                            Text(
                                text = strings.updateLatestTagOnlyNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = {
                            showAboutDialog = false
                            showCoreDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("about_libbox_guide_button")
                    ) {
                        Icon(Icons.Outlined.Memory, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.aboutLibboxGuide)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text(strings.close) }
            }
        )
    }

    val currentThemeLabel = when (localPrefs.themeMode) {
        ThemeMode.SYSTEM -> strings.themeSystem
        ThemeMode.LIGHT -> strings.themeLight
        ThemeMode.DARK -> strings.themeDark
    }
    val currentPaletteLabel = if (localPrefs.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        "Material You"
    } else {
        when (localPrefs.themePalette) {
            AppThemePalette.JADE -> strings.themePaletteJade
            AppThemePalette.LIQUID_GLASS -> strings.themePaletteLiquidGlass
            AppThemePalette.AMOLED -> strings.themePaletteAmoled
            AppThemePalette.COBALT -> strings.themePaletteCobalt
            AppThemePalette.AMBER -> strings.themePaletteAmber
            AppThemePalette.VIOLET -> strings.themePaletteViolet
            AppThemePalette.SAKURA -> strings.themePaletteSakura
        }
    }

    val hwidSubtitle = if (localPrefs.hwid.enabled) {
        String.format(strings.hwidNavSubtitleOn, localPrefs.hwid.maskedHwid())
    } else {
        strings.hwidNavSubtitleOff
    }

    val engineLabel = when (localPrefs.coreEngine) {
        CoreEnginePreference.AUTO -> "${strings.coreEngineAuto} (sing-box + Xray)"
        CoreEnginePreference.XRAY -> strings.coreEngineXray
        CoreEnginePreference.SING_BOX -> strings.coreEngineSingBox
    }
    val coreSummary = buildString {
        append(engineLabel)
        append(" • ")
        append(settings.tunStack.uppercase())
        append(" • MTU ")
        append(settings.mtu)
        if (settings.fakeIp) append(" • FakeIP")
    }

    val routingSummary = remember(settings.routingFlags, routingRulesCount, strings.lang) {
        val f = settings.routingFlags
        val activeFlags = buildList {
            if (f.globalProxy) {
                add(strings.presetGlobal)
            } else {
                if (f.bypassLan) add("LAN")
                if (f.bypassRegion) add(f.regionCode.uppercase().ifBlank { "RU" })
                if (f.blockAds) add("AdBlock")
                if (f.blockQuic) add("No-QUIC")
            }
        }
        val parts = buildList {
            if (activeFlags.isNotEmpty()) add(activeFlags.joinToString(", "))
            add("$routingRulesCount ${strings.jsonRules}")
        }
        parts.joinToString(" • ")
    }

    val splitAppsSummary = when (settings.splitModeEnum) {
        SplitTunnelMode.ALL -> strings.splitAllAppsSummary
        SplitTunnelMode.BYPASS -> "${strings.splitModeBypass} • ${settings.splitTunnelPackages.size}"
        SplitTunnelMode.ONLY -> "${strings.splitModeOnly} • ${settings.splitTunnelPackages.size}"
    }

    val stealthSummary = remember(localPrefs.stealth, strings.lang) {
        buildList {
            add(
                if (localPrefs.stealth.tunnelMode == TunnelMode.PROXY)
                    "${strings.tunnelModeProxy} :${localPrefs.stealth.sanitizedPort}"
                else strings.tunnelModeTun
            )
            if (localPrefs.stealth.autoDetectDrop) {
                add(String.format(strings.stealthBadgeWatchdog, localPrefs.stealth.sanitizedDropCheckIntervalSec))
            }
            if (localPrefs.stealth.discreetNotification) add(strings.stealthBadgeSilent)
            if (localPrefs.stealth.excludeFromRecents) add(strings.stealthBadgeHidden)
            if (localPrefs.stealth.holdWakeLock) add(strings.stealthBadgeWakeLock)
            if (localPrefs.stealth.rootOomProtect || localPrefs.stealth.rootGlobalProxy) {
                add(strings.stealthBadgeRoot)
            }
        }.joinToString(" • ")
    }

    val autoSelectSummary = remember(
        settings.urlTestToleranceMs,
        settings.autoSelectConfig,
        settings.urlTestIntervalSec,
        localPrefs.pingAutoRefreshEnabled,
        localPrefs.sanitizedPingAutoRefreshMinutes,
        localPrefs.customServiceTiles,
        strings.lang
    ) {
        val strategyLabel = when (settings.autoSelectConfig.strategyEnum) {
            AutoSelectStrategy.DEFAULT -> strings.autoSelectStrategyDefaultTitle
            AutoSelectStrategy.HIDDIFY -> strings.autoSelectStrategyHiddifyTitle
            AutoSelectStrategy.FASTEST -> strings.autoSelectStrategyFastestTitle
        }
        val base = String.format(
            strings.autoSelectRulesSummary,
            settings.urlTestToleranceMs,
            settings.autoSelectConfig.fallbackToleranceMs,
            settings.urlTestIntervalSec
        )
        val autoPingNote = if (localPrefs.pingAutoRefreshEnabled) {
            String.format(strings.autoPingSummaryEvery, localPrefs.sanitizedPingAutoRefreshMinutes)
        } else {
            strings.autoPingSummaryOff
        }
        val svcTarget = settings.autoSelectConfig.resolveTargetService(localPrefs.customServiceTiles)
        buildString {
            append(strategyLabel)
            append(" • ")
            append(base)
            append(" • ")
            append(autoPingNote)
            if (svcTarget != null) {
                append(" • ")
                append(String.format(strings.autoSelectServiceActiveSummary, svcTarget.name))
            }
        }
    }

    val tuningSummary = remember(settings.presetEnum, settings.tlsConfig, settings.warpConfig.enabled, strings.lang) {
        val presetLabel = when (settings.presetEnum) {
            IncyPreset.BALANCED -> strings.presetBalanced
            IncyPreset.ANTI_DPI -> strings.presetAntiDpi
            IncyPreset.WARP_CHAIN -> strings.presetWarpChain
            IncyPreset.REGIONAL -> strings.presetRegional
            IncyPreset.GLOBAL -> strings.presetGlobal
            IncyPreset.CUSTOM -> strings.presetCustom
        }
        val tls = settings.tlsConfig
        val tricks = buildList {
            if (tls.fragmentEnabled) add("Fragment")
            if (tls.recordFragmentEnabled) add("RecordFrag")
            if (tls.mixedCaseSni) add("MixedSNI")
            if (tls.paddingEnabled) add("Padding")
            if (tls.echEnabled) add("ECH")
            if (tls.muxEnabled) add("Mux")
            if (settings.warpConfig.enabled) add("WARP")
        }
        buildList {
            add(presetLabel)
            if (tricks.isNotEmpty()) {
                add(tricks.take(3).joinToString(" • "))
            } else {
                add("uTLS ${tls.utlsFingerprint}")
            }
        }.joinToString(" • ")
    }

    val searchableItems = remember(
        strings,
        localPrefs,
        settings,
        currentThemeLabel,
        hwidSubtitle,
        engineLabel,
        coreSummary,
        routingSummary,
        splitAppsSummary,
        stealthSummary,
        autoSelectSummary,
        tuningSummary,
        compiledConfig,
        logCount,
        user
    ) {
        listOf(
            // Appearance
            SettingsSearchItem(
                id = "appearance_hub",
                title = strings.settingsGroupAppearance,
                description = strings.appearanceSubtitle,
                category = strings.settingsGroupAppearance,
                section = SettingsSection.APPEARANCE,
                icon = Icons.Outlined.Palette,
                keywords = listOf("внешний вид", "дизайн", "ui", "appearance", "интерфейс")
            ),
            SettingsSearchItem(
                id = "app_theme",
                title = strings.themeLabel,
                description = "$currentThemeLabel • $currentPaletteLabel",
                category = strings.settingsGroupAppearance,
                section = SettingsSection.APPEARANCE,
                icon = Icons.Outlined.Palette,
                keywords = listOf("тема", "theme", "темная", "светлая", "dark", "light", "оформление", "ночной", "amoled", "палитра", "цвета")
            ),
            SettingsSearchItem(
                id = "app_theme_palette",
                title = strings.themePaletteLabel,
                description = currentPaletteLabel,
                category = strings.settingsGroupAppearance,
                section = SettingsSection.APPEARANCE,
                icon = Icons.Outlined.ColorLens,
                keywords = listOf("палитра", "цветовая тема", "жидкое стекло", "liquid glass", "стекло", "amoled", "океан", "янтарь", "сакура", "фиолет", "изумруд", "palette", "glass", "cobalt", "amber", "violet", "sakura")
            ),
            SettingsSearchItem(
                id = "app_lang",
                title = strings.languageLabel,
                description = localPrefs.language.nativeName,
                category = strings.settingsGroupAppearance,
                section = SettingsSection.APPEARANCE,
                icon = Icons.Outlined.Language,
                keywords = listOf("язык", "language", "перевод", "русский", "english", "локализация")
            ),
            SettingsSearchItem(
                id = "app_dynamic_color",
                title = strings.dynamicColorLabel,
                description = strings.dynamicColorDesc,
                category = strings.settingsGroupAppearance,
                section = SettingsSection.APPEARANCE,
                icon = Icons.Outlined.ColorLens,
                keywords = listOf("динамические цвета", "material you", "цвета", "dynamic color", "monet", "палитра")
            ),
            SettingsSearchItem(
                id = "app_new_year_theme",
                title = strings.newYearThemeTitle,
                description = strings.newYearThemeDesc,
                category = strings.settingsGroupAppearance,
                section = SettingsSection.APPEARANCE,
                icon = Icons.Outlined.AcUnit,
                keywords = listOf("новый год", "новогодняя", "снег", "снежинки", "гирлянда", "зима", "праздник", "new year", "snow", "snowfall", "winter", "garland", "festive")
            ),
            SettingsSearchItem(
                id = "app_dashboard_tiles",
                title = strings.appearanceDashboardTilesTitle,
                description = strings.appearanceDashboardTilesDesc,
                category = strings.settingsGroupAppearance,
                section = SettingsSection.APPEARANCE,
                icon = Icons.Outlined.DashboardCustomize,
                keywords = listOf("плитки", "tiles", "дашборд", "dashboard", "быстрые настройки", "виджеты", "порядок", "кнопки", "сервисы")
            ),
            SettingsSearchItem(
                id = "app_system_qs_tile",
                title = strings.qsSystemTileTitle,
                description = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                    strings.qsSystemTileDescApi33 else strings.qsSystemTileDescLegacy,
                category = strings.settingsGroupAppearance,
                section = SettingsSection.APPEARANCE,
                icon = Icons.Outlined.DashboardCustomize,
                keywords = listOf("шторка", "quick settings", "плитка", "qs", "статусбар", "уведомления", "system tile")
            ),
            SettingsSearchItem(
                id = "app_exclude_recents",
                title = strings.stealthExcludeRecentsTitle,
                description = strings.stealthExcludeRecentsDesc,
                category = strings.settingsGroupAppearance,
                section = SettingsSection.APPEARANCE,
                icon = Icons.Outlined.Smartphone,
                keywords = listOf("недавние", "recents", "скрыть", "задачи", "маскировка", "exclude", "task")
            ),
            SettingsSearchItem(
                id = "app_block_screenshots",
                title = strings.stealthBlockScreenshotsTitle,
                description = strings.stealthBlockScreenshotsDesc,
                category = strings.settingsGroupAppearance,
                section = SettingsSection.APPEARANCE,
                icon = Icons.Outlined.Shield,
                keywords = listOf("скриншот", "снимок", "экран", "screenshot", "flag_secure", "запись", "защита")
            ),
            SettingsSearchItem(
                id = "app_discreet_notification",
                title = strings.stealthDiscreetNotifTitle,
                description = strings.stealthDiscreetNotifDesc,
                category = strings.settingsGroupAppearance,
                section = SettingsSection.APPEARANCE,
                icon = Icons.Outlined.NotificationsOff,
                keywords = listOf("уведомление", "notification", "скрытное", "тихое", "silent", "discreet")
            ),
            SettingsSearchItem(
                id = "app_root_vpn_icon",
                title = strings.stealthRootHideVpnIconTitle,
                description = strings.stealthRootHideVpnIconDesc,
                category = strings.settingsGroupAppearance,
                section = SettingsSection.APPEARANCE,
                icon = Icons.Outlined.VpnKey,
                keywords = listOf("значок", "иконка", "ключ", "vpn icon", "root", "строка состояния", "status bar", "key")
            ),

            // Core
            SettingsSearchItem(
                id = "core_engine_hub",
                title = strings.coreNetworkTitle,
                description = coreSummary,
                category = strings.coreNetworkTitle,
                section = SettingsSection.CORE_NETWORK,
                icon = Icons.Outlined.Memory,
                keywords = listOf("ядро", "core", "sing-box", "xray", "dns", "tun", "mtu", "fakeip", "память", "движок")
            ),
            SettingsSearchItem(
                id = "core_engine_selection",
                title = strings.settingsItemCoreEngine,
                description = engineLabel,
                category = strings.coreNetworkTitle,
                section = SettingsSection.CORE_NETWORK,
                icon = Icons.Outlined.Memory,
                keywords = listOf("выбор ядра", "движок", "engine", "sing-box", "xray", "libbox", "auto")
            ),
            SettingsSearchItem(
                id = "core_memory_limit",
                title = strings.memoryCoreLimitTitle,
                description = strings.memoryCoreLimitDesc,
                category = strings.coreNetworkTitle,
                section = SettingsSection.CORE_NETWORK,
                icon = Icons.Outlined.Memory,
                keywords = listOf("память", "лимит", "ram", "memory", "gc", "сборщик", "озу")
            ),
            SettingsSearchItem(
                id = "core_dns_remote",
                title = strings.dnsRemote,
                description = "DoH / DoT DNS: ${settings.dnsRemote}",
                category = strings.coreNetworkTitle,
                section = SettingsSection.CORE_NETWORK,
                icon = Icons.Outlined.Router,
                keywords = listOf("dns", "remote dns", "doh", "dot", "cloudflare", "google", "резолвер", "домены")
            ),
            SettingsSearchItem(
                id = "core_dns_direct",
                title = strings.dnsDirect,
                description = "Прямой DNS: ${settings.dnsDirect}",
                category = strings.coreNetworkTitle,
                section = SettingsSection.CORE_NETWORK,
                icon = Icons.Outlined.Router,
                keywords = listOf("dns", "direct dns", "локальный dns", "провайдер", "системный")
            ),
            SettingsSearchItem(
                id = "core_fake_ip",
                title = strings.dnsFakeIp,
                description = strings.coreDnsFakeIpDesc,
                category = strings.coreNetworkTitle,
                section = SettingsSection.CORE_NETWORK,
                icon = Icons.Outlined.Router,
                keywords = listOf("fakeip", "fake-ip", "fake ip", "пул", "198.18", "задержка")
            ),
            SettingsSearchItem(
                id = "core_tun_stack",
                title = strings.tunStack,
                description = "TUN стек: ${settings.tunStack.uppercase()} (System, gVisor, Mixed)",
                category = strings.coreNetworkTitle,
                section = SettingsSection.CORE_NETWORK,
                icon = Icons.Outlined.Router,
                keywords = listOf("tun", "стек", "stack", "gvisor", "system", "mixed", "сеть")
            ),
            SettingsSearchItem(
                id = "core_tun_mtu",
                title = strings.tunMtu,
                description = "Размер MTU: ${settings.mtu}",
                category = strings.coreNetworkTitle,
                section = SettingsSection.CORE_NETWORK,
                icon = Icons.Outlined.Router,
                keywords = listOf("mtu", "пакет", "размер", "9000", "1500", "буфер")
            ),
            SettingsSearchItem(
                id = "core_ipv6",
                title = strings.ipv6Mode,
                description = "Маршрутизация IPv6 пакетов в туннеле",
                category = strings.coreNetworkTitle,
                section = SettingsSection.CORE_NETWORK,
                icon = Icons.Outlined.Router,
                keywords = listOf("ipv6", "ipv4", "dual stack", "протокол")
            ),
            SettingsSearchItem(
                id = "core_json_inspector",
                title = strings.jsonInspectorTitle,
                description = "${compiledConfig.outboundCount} ${strings.jsonOutbounds} • ${compiledConfig.routeRuleCount} ${strings.jsonRules}",
                category = strings.coreNetworkTitle,
                section = SettingsSection.JSON_INSPECTOR,
                icon = Icons.Outlined.Code,
                keywords = listOf("json", "инспектор", "конфиг", "outbounds", "правила", "compile", "структура")
            ),
            SettingsSearchItem(
                id = "core_logs",
                title = strings.openLiveLogs,
                description = "$logCount ${strings.settingsEventsCount} • Журнал в реальном времени",
                category = strings.coreNetworkTitle,
                section = SettingsSection.LOGS,
                icon = Icons.Outlined.Terminal,
                keywords = listOf("логи", "журнал", "logs", "ошибки", "отладка", "события", "трассировка")
            ),

            // Tuning & Tricks
            SettingsSearchItem(
                id = "tuning_hub",
                title = strings.navTuning,
                description = tuningSummary,
                category = strings.settingsGroupConnection,
                section = SettingsSection.TUNING,
                tuningTab = 0,
                icon = Icons.Outlined.Tune,
                keywords = listOf("тюнинг", "трюки", "tuning", "anti-dpi", "обход", "блокировки", "пресеты")
            ),
            SettingsSearchItem(
                id = "tuning_fragment",
                title = "Фрагментация TLS (Anti-DPI)",
                description = "Дробление Client Hello пакетов для обхода ТСПУ",
                category = strings.settingsGroupConnection,
                section = SettingsSection.TUNING,
                tuningTab = 1,
                icon = Icons.Outlined.Tune,
                keywords = listOf("fragment", "фрагментация", "dpi", "тспу", "обход", "блокировки", "client hello", "трюки")
            ),
            SettingsSearchItem(
                id = "tuning_record_fragment",
                title = "Фрагментация записей (Record Fragment)",
                description = "Дробление TLS записей для защиты от сигнатурного анализа",
                category = strings.settingsGroupConnection,
                section = SettingsSection.TUNING,
                tuningTab = 1,
                icon = Icons.Outlined.Tune,
                keywords = listOf("record fragment", "записи", "дробление", "tls", "анализ")
            ),
            SettingsSearchItem(
                id = "tuning_mixed_sni",
                title = "Смешанный регистр SNI (Mixed-case SNI)",
                description = "Случайный регистр символов домена в handshake (yOuTuBe.cOm)",
                category = strings.settingsGroupConnection,
                section = SettingsSection.TUNING,
                tuningTab = 1,
                icon = Icons.Outlined.Tune,
                keywords = listOf("mixed case", "sni", "регистр", "буквы", "обход", "домен", "трюки")
            ),
            SettingsSearchItem(
                id = "tuning_padding",
                title = "Заполнение пакетов (TLS Padding)",
                description = "Случайный размер пакетов для предотвращения анализа трафика",
                category = strings.settingsGroupConnection,
                section = SettingsSection.TUNING,
                tuningTab = 1,
                icon = Icons.Outlined.Tune,
                keywords = listOf("padding", "паддинг", "заполнение", "размер", "трафик")
            ),
            SettingsSearchItem(
                id = "tuning_ech",
                title = "Шифрованный Client Hello (ECH)",
                description = "Шифрование SNI через DNS ECHConfig",
                category = strings.settingsGroupConnection,
                section = SettingsSection.TUNING,
                tuningTab = 1,
                icon = Icons.Outlined.Tune,
                keywords = listOf("ech", "encrypted client hello", "шифрование", "sni", "tls 1.3")
            ),
            SettingsSearchItem(
                id = "tuning_utls",
                title = "uTLS Fingerprint (Маскировка браузера)",
                description = "Отпечатки Chrome, iOS, Safari, Firefox: ${settings.tlsConfig.utlsFingerprint}",
                category = strings.settingsGroupConnection,
                section = SettingsSection.TUNING,
                tuningTab = 1,
                icon = Icons.Outlined.Tune,
                keywords = listOf("utls", "fingerprint", "отпечаток", "chrome", "firefox", "safari")
            ),
            SettingsSearchItem(
                id = "tuning_mux",
                title = "TCP Мультиплексирование (Mux)",
                description = "Объединение параллельных TCP потоков в единый туннель",
                category = strings.settingsGroupConnection,
                section = SettingsSection.TUNING,
                tuningTab = 1,
                icon = Icons.Outlined.Tune,
                keywords = listOf("mux", "мультиплексирование", "потоки", "tcp")
            ),
            SettingsSearchItem(
                id = "tuning_warp",
                title = "Cloudflare WARP и поиск эндпоинтов",
                description = "Бесплатный WARP аккаунт, поиск чистых IP адресов и цепочка узлов",
                category = strings.settingsGroupConnection,
                section = SettingsSection.TUNING,
                tuningTab = 2,
                icon = Icons.Outlined.Tune,
                keywords = listOf("warp", "cloudflare", "warp+", "чистый warp", "сканер", "эндпоинт")
            ),

            // Auto-Select & Auto-Ping
            SettingsSearchItem(
                id = "auto_select_hub",
                title = strings.autoSelectSettingsTitle,
                description = autoSelectSummary,
                category = strings.settingsGroupConnection,
                section = SettingsSection.AUTO_SELECT,
                icon = Icons.Outlined.Speed,
                keywords = listOf("автовыбор", "auto select", "fallback", "tolerance", "задержка", "пинг", "переключение")
            ),
            SettingsSearchItem(
                id = "auto_select_strategy",
                title = strings.autoSelectStrategySection,
                description = when (settings.autoSelectConfig.strategyEnum) {
                    AutoSelectStrategy.DEFAULT -> strings.autoSelectStrategyDefaultTitle
                    AutoSelectStrategy.HIDDIFY -> strings.autoSelectStrategyHiddifyTitle
                    AutoSelectStrategy.FASTEST -> strings.autoSelectStrategyFastestTitle
                },
                category = strings.settingsGroupConnection,
                section = SettingsSection.AUTO_SELECT,
                icon = Icons.Outlined.Speed,
                keywords = listOf("стратегия", "автовыбор", "по умолчанию", "hiddify", "hiddfy", "по скорости сервера", "скорость", "strategy", "fastest", "default")
            ),
            SettingsSearchItem(
                id = "auto_ping_refresh",
                title = strings.autoPingTitle,
                description = if (localPrefs.pingAutoRefreshEnabled)
                    String.format(strings.autoPingSummaryEvery, localPrefs.sanitizedPingAutoRefreshMinutes)
                else strings.autoPingSummaryOff,
                category = strings.settingsGroupConnection,
                section = SettingsSection.AUTO_SELECT,
                icon = Icons.Outlined.Speed,
                keywords = listOf("auto-ping", "автопинг", "фоновый пинг", "периодичность", "обновление")
            ),

            // Stealth & Keep-Alive
            SettingsSearchItem(
                id = "stealth_hub",
                title = strings.stealthSettingsTitle,
                description = stealthSummary,
                category = strings.settingsGroupConnection,
                section = SettingsSection.STEALTH_KEEPALIVE,
                icon = Icons.Outlined.Shield,
                keywords = listOf("стелс", "stealth", "watchdog", "обрыв", "wakelock", "doze", "proxy", "root")
            ),
            SettingsSearchItem(
                id = "stealth_tunnel_mode",
                title = strings.tunnelModeLabel,
                description = if (localPrefs.stealth.tunnelMode == TunnelMode.PROXY)
                    "${strings.tunnelModeProxy} :${localPrefs.stealth.sanitizedPort}"
                else strings.tunnelModeTun,
                category = strings.settingsGroupConnection,
                section = SettingsSection.STEALTH_KEEPALIVE,
                icon = Icons.Outlined.Shield,
                keywords = listOf("socks5", "http", "proxy", "прокси", "порт", "локальный прокси", "tunnel mode")
            ),

            // Routing & Apps
            SettingsSearchItem(
                id = "routing_hub",
                title = strings.settingsItemRoutingTitle,
                description = routingSummary,
                category = strings.settingsGroupRoutingSystem,
                section = SettingsSection.ROUTING,
                icon = Icons.Outlined.AltRoute,
                keywords = listOf("маршрутизация", "routing", "adblock", "реклама", "quic", "lan", "россия", "правила")
            ),
            SettingsSearchItem(
                id = "split_tunnel_hub",
                title = strings.settingsItemAppsTitle,
                description = splitAppsSummary,
                category = strings.settingsGroupRoutingSystem,
                section = SettingsSection.SPLIT_TUNNEL,
                icon = Icons.Outlined.Apps,
                keywords = listOf("split tunnel", "раздельное", "приложения", "apps", "исключения", "белый список")
            ),
            SettingsSearchItem(
                id = "system_vpn_row",
                title = strings.openSystemVpn,
                description = strings.openSystemVpnDesc,
                category = strings.settingsGroupRoutingSystem,
                section = SettingsSection.MAIN,
                icon = Icons.Outlined.VpnKey,
                keywords = listOf("системный vpn", "android vpn", "всегда включен", "always on"),
                directAction = {
                    runCatching { context.startActivity(Intent(Settings.ACTION_VPN_SETTINGS)) }
                }
            ),

            // Profile & Data
            SettingsSearchItem(
                id = "account_hub",
                title = strings.settingsGroupProfileData,
                description = if (user != null) user.email ?: strings.cloudSynced else strings.localModeBadge,
                category = strings.settingsGroupProfileData,
                section = SettingsSection.ACCOUNT,
                icon = Icons.Outlined.CloudDone,
                keywords = listOf("аккаунт", "google", "account", "синхронизация", "облако", "миграция", "вход")
            ),
            SettingsSearchItem(
                id = "hwid_hub",
                title = strings.hwidTitle,
                description = hwidSubtitle,
                category = strings.settingsGroupProfileData,
                section = SettingsSection.HWID,
                icon = Icons.Outlined.Fingerprint,
                keywords = listOf("hwid", "железо", "идентификатор", "подписка", "user-agent", "marzban", "3x-ui")
            ),
            SettingsSearchItem(
                id = "backup_hub",
                title = strings.exportTitle,
                description = strings.settingsItemBackupDesc,
                category = strings.settingsGroupProfileData,
                section = SettingsSection.BACKUP,
                icon = Icons.Outlined.Archive,
                keywords = listOf("резервная копия", "экспорт", "импорт", "backup", "восстановление", "zip", "json")
            ),
            SettingsSearchItem(
                id = "about_dialog_row",
                title = strings.aboutTitle,
                description = strings.settingsItemAboutDesc.replace("1.0.0", BuildConfig.VERSION_NAME),
                category = strings.settingsGroupDiagnosticsAbout,
                section = SettingsSection.MAIN,
                icon = Icons.Outlined.Info,
                keywords = listOf("о приложении", "about", "версия", "обновления", "update", "github", "лицензия"),
                directAction = { showAboutDialog = true }
            ),
            SettingsSearchItem(
                id = "settings_guide_row",
                title = strings.settingsGuideTitle,
                description = strings.settingsGuideDesc,
                category = strings.settingsGroupDiagnosticsAbout,
                section = SettingsSection.GUIDE,
                icon = Icons.AutoMirrored.Outlined.MenuBook,
                keywords = listOf("инструкция", "справочник", "гайд", "руководство", "помощь", "описание", "guide", "manual", "help", "faq", "что делает")
            )
        )
    }

    val searchResults = remember(searchQuery, searchableItems) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) emptyList()
        else {
            val terms = q.split(" ").filter { it.isNotBlank() }
            searchableItems.filter { item ->
                terms.all { term ->
                    item.title.lowercase().contains(term) ||
                    item.description.lowercase().contains(term) ||
                    item.category.lowercase().contains(term) ||
                    item.keywords.any { it.lowercase().contains(term) }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = strings.navSettings,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = strings.settingsSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = { onOpenSection(SettingsSection.GUIDE) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("settings_header_guide_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.settingsGuideBadge,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = strings.settingsSearchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = if (searchQuery.isNotBlank())
                                MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("settings_search_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = strings.close
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_search_input")
                )
            }

            if (searchQuery.isNotBlank()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = String.format(strings.settingsSearchResultsCount, searchResults.size),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(onClick = { searchQuery = "" }) {
                            Text(strings.cancel)
                        }
                    }
                }

                if (searchResults.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            border = liquidGlassBorder(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp, horizontal = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SearchOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(44.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = strings.settingsSearchEmptyTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = strings.settingsSearchEmptyDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            border = liquidGlassBorder(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                searchResults.forEachIndexed { idx, searchItem ->
                                    if (idx > 0) {
                                        SettingsRowDivider()
                                    }
                                    SettingsGroupRow(
                                        icon = searchItem.icon,
                                        iconBg = searchItem.iconBg ?: MaterialTheme.colorScheme.primaryContainer,
                                        iconTint = searchItem.iconTint ?: MaterialTheme.colorScheme.onPrimaryContainer,
                                        title = searchItem.title,
                                        subtitle = "${searchItem.category} • ${searchItem.description}",
                                        onClick = {
                                            if (searchItem.directAction != null) {
                                                searchItem.directAction.invoke()
                                            } else if (searchItem.tuningTab != null) {
                                                onOpenTuningTab(searchItem.tuningTab)
                                            } else {
                                                onOpenSection(searchItem.section)
                                            }
                                        },
                                        modifier = Modifier.testTag("settings_search_result_${searchItem.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                if (updateState is AppUpdateState.UpdateAvailable) {
                item {
                    Surface(
                        onClick = { showAboutDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_update_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            SettingsIconBadge(
                                icon = Icons.Outlined.SystemUpdate,
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = String.format(strings.updateAvailableTitle, updateState.info.latestTag),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = strings.updateBannerDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // 1. Profile & Data (Account, Subscription HWID, Backup/Import)
            item {
                SettingsGroupBlock(label = strings.settingsGroupProfileData) {
                    Surface(
                        onClick = { onOpenSection(SettingsSection.ACCOUNT) },
                        color = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .testTag("settings_account_row")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (user != null) {
                                if (user.photoUrl != null) {
                                    AsyncImage(
                                        model = user.photoUrl,
                                        contentDescription = user.displayName,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = (user.displayName?.firstOrNull()
                                                ?: user.email?.firstOrNull() ?: 'H').uppercase(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = user.displayName?.ifBlank { null } ?: "Google Account",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.CloudDone,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = if (hasLocalDataToMigrate)
                                                strings.migrateLocalTitle
                                            else user.email?.takeIf { it.isNotBlank() } ?: strings.cloudSynced,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (hasLocalDataToMigrate)
                                                MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Smartphone,
                                        contentDescription = strings.localModeBadge,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.localModeBadge,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = strings.localModeSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    SettingsRowDivider()
                    SettingsGroupRow(
                        icon = Icons.Outlined.Fingerprint,
                        iconBg = if (localPrefs.hwid.enabled)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHighest,
                        iconTint = if (localPrefs.hwid.enabled)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        title = strings.hwidTitle,
                        subtitle = hwidSubtitle,
                        onClick = { onOpenSection(SettingsSection.HWID) },
                        trailing = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Switch(
                                    checked = localPrefs.hwid.enabled,
                                    onCheckedChange = onToggleHwid,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("settings_hwid_quick_switch")
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        modifier = Modifier.testTag("settings_hwid_row")
                    )
                    SettingsRowDivider()
                    SettingsGroupRow(
                        icon = Icons.Outlined.Archive,
                        iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                        title = strings.exportTitle,
                        subtitle = strings.settingsItemBackupDesc,
                        onClick = { onOpenSection(SettingsSection.BACKUP) },
                        modifier = Modifier.testTag("settings_backup_row")
                    )
                }
            }

            // 2. VPN & Network (Tuning / Tricks, Auto-Select & Auto-Ping, Tunnel/Stability/Stealth, Core/DNS/TUN)
            item {
                SettingsGroupBlock(label = strings.settingsGroupConnection) {
                    SettingsGroupRow(
                        icon = Icons.Outlined.Tune,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        title = strings.navTuning,
                        subtitle = tuningSummary,
                        onClick = { onOpenSection(SettingsSection.TUNING) },
                        modifier = Modifier.testTag("settings_tuning_row")
                    )
                    SettingsRowDivider()
                    SettingsGroupRow(
                        icon = Icons.Outlined.Speed,
                        iconBg = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        title = strings.autoSelectSettingsTitle,
                        subtitle = autoSelectSummary,
                        onClick = { onOpenSection(SettingsSection.AUTO_SELECT) },
                        modifier = Modifier.testTag("settings_auto_select_row")
                    )
                    SettingsRowDivider()
                    SettingsGroupRow(
                        icon = Icons.Outlined.Shield,
                        iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                        title = strings.stealthSettingsTitle,
                        subtitle = stealthSummary,
                        onClick = { onOpenSection(SettingsSection.STEALTH_KEEPALIVE) },
                        modifier = Modifier.testTag("settings_stealth_keepalive_row")
                    )
                    SettingsRowDivider()
                    SettingsGroupRow(
                        icon = Icons.Outlined.Memory,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        title = strings.coreNetworkTitle,
                        subtitle = coreSummary,
                        onClick = { onOpenSection(SettingsSection.CORE_NETWORK) },
                        modifier = Modifier.testTag("settings_core_network_row")
                    )
                }
            }

            // 3. Routing & System Integration
            item {
                SettingsGroupBlock(label = strings.settingsGroupRoutingSystem) {
                    SettingsGroupRow(
                        icon = Icons.Outlined.AltRoute,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        title = strings.settingsItemRoutingTitle,
                        subtitle = routingSummary,
                        onClick = { onOpenSection(SettingsSection.ROUTING) },
                        modifier = Modifier.testTag("settings_routing_row")
                    )
                    SettingsRowDivider()
                    SettingsGroupRow(
                        icon = Icons.Outlined.Apps,
                        iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                        title = strings.settingsItemAppsTitle,
                        subtitle = splitAppsSummary,
                        onClick = { onOpenSection(SettingsSection.SPLIT_TUNNEL) },
                        modifier = Modifier.testTag("settings_split_tunnel_row")
                    )
                    SettingsRowDivider()
                    SettingsGroupRow(
                        icon = Icons.Outlined.VpnKey,
                        iconBg = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        title = strings.openSystemVpn,
                        subtitle = strings.openSystemVpnDesc,
                        onClick = {
                            runCatching { context.startActivity(Intent(Settings.ACTION_VPN_SETTINGS)) }
                        },
                        trailing = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier.testTag("settings_system_vpn_row")
                    )
                }
            }

            // 4. Appearance
            item {
                val appearanceSummary = buildString {
                    append(localPrefs.language.nativeName)
                    append(" • ")
                    append(currentThemeLabel)
                    append(" (")
                    append(currentPaletteLabel)
                    append(")")
                    if (localPrefs.newYearTheme) {
                        append(" • ")
                        append(strings.newYearThemeBadge)
                    }
                }
                SettingsGroupBlock(label = strings.settingsGroupAppearance) {
                    SettingsGroupRow(
                        icon = Icons.Outlined.Palette,
                        iconBg = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        title = strings.settingsGroupAppearance,
                        subtitle = appearanceSummary,
                        onClick = { onOpenSection(SettingsSection.APPEARANCE) },
                        modifier = Modifier.testTag("settings_appearance_row")
                    )
                }
            }

            // 5. Diagnostics & About
            item {
                val aboutSubtitle = when (updateState) {
                    is AppUpdateState.UpdateAvailable ->
                        String.format(strings.updateAvailableTitle, updateState.info.latestTag)
                    else ->
                        strings.settingsItemAboutDesc.replace("1.0.0", BuildConfig.VERSION_NAME)
                }
                SettingsGroupBlock(label = strings.settingsGroupDiagnosticsAbout) {
                    SettingsGroupRow(
                        icon = Icons.AutoMirrored.Outlined.MenuBook,
                        iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                        title = strings.settingsGuideTitle,
                        subtitle = strings.settingsGuideDesc,
                        onClick = { onOpenSection(SettingsSection.GUIDE) },
                        modifier = Modifier.testTag("settings_guide_row")
                    )
                    SettingsRowDivider()
                    SettingsGroupRow(
                        icon = Icons.Outlined.Terminal,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        title = strings.openLiveLogs,
                        subtitle = "$logCount ${strings.settingsEventsCount}",
                        onClick = { onOpenSection(SettingsSection.LOGS) },
                        modifier = Modifier.testTag("open_live_logs_button")
                    )
                    SettingsRowDivider()
                    SettingsGroupRow(
                        icon = Icons.Outlined.Code,
                        iconBg = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        title = strings.openJsonInspector,
                        subtitle = "${compiledConfig.outboundCount} ${strings.jsonOutbounds} • ${compiledConfig.routeRuleCount} ${strings.jsonRules} • ${compiledConfig.lineCount} ${strings.jsonLines}",
                        onClick = { onOpenSection(SettingsSection.JSON_INSPECTOR) },
                        modifier = Modifier.testTag("open_json_inspector_button")
                    )
                    SettingsRowDivider()
                    SettingsGroupRow(
                        icon = Icons.Outlined.Info,
                        iconBg = if (updateState is AppUpdateState.UpdateAvailable)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHighest,
                        iconTint = if (updateState is AppUpdateState.UpdateAvailable)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        title = strings.aboutTitle,
                        subtitle = aboutSubtitle,
                        onClick = { showAboutDialog = true },
                        modifier = Modifier.testTag("settings_about_row")
                    )
                }
            }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SettingsGroupBlock(
    label: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 6.dp)
        )
        Card(
            shape = RoundedCornerShape(22.dp),
            border = liquidGlassBorder(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsGroupRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SettingsIconBadge(icon = icon, containerColor = iconBg, contentColor = iconTint)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            trailing()
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun SettingsIconBadge(
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 68.dp, end = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    )
}
