package com.example.ui

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ScreenshotMonitor
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.LocalAppPrefs
import com.example.data.StealthKeepAliveConfig
import com.example.i18n.AppLanguage
import com.example.model.CoreEngineStatus
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.NewYearFrost
import com.example.ui.theme.NewYearGold
import com.example.ui.theme.NewYearMiniPreview
import com.example.ui.theme.liquidGlassBorder
import com.example.ui.theme.liquidGlassTopBarColors
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.spec
import com.example.vpn.HasuapVpnService
import com.example.vpn.RootProbeStatus
import com.example.vpn.RootSystemHelper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.core.CompiledSingBoxResult
import com.example.core.LiveLogBuffer
import com.example.data.AuthManager
import com.example.data.CoreEnginePreference
import com.example.data.HwidConfig
import com.example.i18n.LocalStrings
import com.example.model.Ipv6Mode
import com.example.model.LogEntry
import com.example.model.LogLevel
import com.example.model.TunStack
import com.example.model.TunnelSettings
import com.example.ui.theme.MonoTextStyle
import com.example.vpn.SingBoxCoreBridge
import com.example.vpn.XrayCoreBridge
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CancellationException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HwidSettingsSubScreen(
    hwidConfig: HwidConfig,
    onUpdateHwid: ((HwidConfig) -> HwidConfig) -> Unit,
    onRegenerateHwid: () -> Unit,
    onBack: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val clipboard = LocalClipboardManager.current

    var enabled by remember(hwidConfig.enabled) { mutableStateOf(hwidConfig.enabled) }
    var hwidValue by remember(hwidConfig.hwid) { mutableStateOf(hwidConfig.hwid) }
    var sendDeviceInfo by remember(hwidConfig.sendDeviceInfo) { mutableStateOf(hwidConfig.sendDeviceInfo) }
    var sendLocale by remember(hwidConfig.sendLocale) { mutableStateOf(hwidConfig.sendLocale) }
    var deviceModelOverride by remember(hwidConfig.deviceModelOverride) { mutableStateOf(hwidConfig.deviceModelOverride) }
    var userAgent by remember(hwidConfig.userAgent) { mutableStateOf(hwidConfig.userAgent) }

    val draft = remember(enabled, hwidValue, sendDeviceInfo, sendLocale, deviceModelOverride, userAgent) {
        HwidConfig(
            enabled = enabled,
            hwid = hwidValue,
            sendDeviceInfo = sendDeviceInfo,
            sendLocale = sendLocale,
            deviceModelOverride = deviceModelOverride,
            userAgent = userAgent
        )
    }
    val previewHeaders = remember(draft) { draft.buildHeadersMap() }
    val previewText = remember(previewHeaders) {
        previewHeaders.entries.joinToString("\n") { (k, v) -> "$k: $v" }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(strings.hwidTitle) },
            colors = liquidGlassTopBarColors(),
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("hwid_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.close)
                }
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Master HWID switch & value
                item {
                    SubScreenBlockCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SettingsIconBadge(
                                    icon = Icons.Outlined.Fingerprint,
                                    containerColor = if (enabled)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = if (enabled)
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column {
                                    Text(
                                        text = strings.hwidEnableTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = strings.hwidEnableDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = enabled,
                                onCheckedChange = { checked ->
                                    enabled = checked
                                    onUpdateHwid { it.copy(enabled = checked) }
                                },
                                modifier = Modifier.testTag("hwid_enable_switch")
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        OutlinedTextField(
                            value = hwidValue,
                            onValueChange = { hwidValue = it.take(128) },
                            label = { Text(strings.hwidValueLabel) },
                            singleLine = true,
                            textStyle = MonoTextStyle,
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        val clean = HwidConfig.sanitizeHeaderValue(hwidValue)
                                        if (clean.isNotBlank()) {
                                            clipboard.setText(AnnotatedString(clean))
                                            onNotify(strings.copied)
                                        }
                                    },
                                    modifier = Modifier.testTag("hwid_copy_button")
                                ) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = strings.copy)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hwid_value_input")
                        )

                        Spacer(Modifier.height(10.dp))

                        FilledTonalButton(
                            onClick = onRegenerateHwid,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("hwid_regenerate_button")
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.hwidRegenerate, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                // Additional device headers
                item {
                    SubScreenBlockCard(title = strings.hwidHeadersSection) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(strings.hwidSendDeviceInfo, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = strings.hwidSendDeviceInfoDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = sendDeviceInfo,
                                enabled = enabled,
                                onCheckedChange = { v ->
                                    sendDeviceInfo = v
                                    onUpdateHwid { it.copy(sendDeviceInfo = v) }
                                },
                                modifier = Modifier.testTag("hwid_device_info_switch")
                            )
                        }

                        if (sendDeviceInfo) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = deviceModelOverride,
                                onValueChange = { deviceModelOverride = it.take(80) },
                                enabled = enabled,
                                label = { Text(strings.hwidDeviceModelLabel) },
                                placeholder = {
                                    Text(String.format(strings.hwidDeviceModelPlaceholder, Build.MODEL ?: "Android"))
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(strings.hwidSendLocale, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = strings.hwidSendLocaleDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = sendLocale,
                                enabled = enabled,
                                onCheckedChange = { v ->
                                    sendLocale = v
                                    onUpdateHwid { it.copy(sendLocale = v) }
                                },
                                modifier = Modifier.testTag("hwid_locale_switch")
                            )
                        }
                    }
                }

                // User-Agent presets & custom input
                item {
                    SubScreenBlockCard(title = strings.hwidUserAgentSection) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HwidConfig.USER_AGENT_PRESETS.forEach { (label, presetValue) ->
                                FilterChip(
                                    selected = userAgent.trim() == presetValue,
                                    onClick = { userAgent = presetValue },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = userAgent,
                            onValueChange = { userAgent = it.take(160) },
                            label = { Text(strings.hwidUserAgentLabel) },
                            singleLine = true,
                            textStyle = MonoTextStyle,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Save button
                item {
                    Button(
                        onClick = {
                            onUpdateHwid {
                                it.copy(
                                    enabled = enabled,
                                    hwid = hwidValue,
                                    sendDeviceInfo = sendDeviceInfo,
                                    sendLocale = sendLocale,
                                    deviceModelOverride = deviceModelOverride,
                                    userAgent = userAgent
                                )
                            }
                            onNotify(strings.msgSettingsSaved)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("hwid_save_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.save)
                    }
                }

                // Live HTTP Headers Preview
                item {
                    SubScreenBlockCard(
                        title = strings.hwidPreviewTitle,
                        subtitle = strings.hwidPreviewDesc
                    ) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "GET /sub HTTP/2",
                                        style = MonoTextStyle.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(previewText))
                                            onNotify(strings.copied)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.ContentCopy,
                                            contentDescription = strings.copy,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = previewText,
                                    style = MonoTextStyle,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.horizontalScroll(rememberScrollState())
                                )
                            }
                        }
                    }
                }

                // Privacy note
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PrivacyTip,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp).padding(top = 2.dp)
                            )
                            Text(
                                text = strings.hwidPrivacyNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CoreNetworkSubScreen(
    settings: TunnelSettings,
    coreEngine: CoreEnginePreference,
    coreStatus: CoreEngineStatus,
    compiledConfig: CompiledSingBoxResult,
    logs: List<LogEntry>,
    coreMemoryLimit: Boolean,
    onToggleCoreMemoryLimit: (Boolean) -> Unit,
    onCoreEngineChange: (CoreEnginePreference) -> Unit,
    onUpdateSettings: ((TunnelSettings) -> TunnelSettings) -> Unit,
    onOpenJsonInspector: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenAutoSelect: (() -> Unit)? = null,
    onBack: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    var showCoreInfoDialog by remember { mutableStateOf(false) }

    if (showCoreInfoDialog) {
        CoreEngineInfoDialog(status = coreStatus, onDismiss = { showCoreInfoDialog = false })
    }

    var dnsRemote by remember(settings.dnsRemote) { mutableStateOf(settings.dnsRemote) }
    var dnsDirect by remember(settings.dnsDirect) { mutableStateOf(settings.dnsDirect) }
    var mtu by remember(settings.mtu) { mutableStateOf(settings.mtu.toString()) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(strings.coreNetworkTitle) },
            colors = liquidGlassTopBarColors(),
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("core_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.close)
                }
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Движок и статус ядра
                item {
                    val singBoxVer = remember { SingBoxCoreBridge.coreVersion() ?: "—" }
                    val xrayAvailable = remember(context) { XrayCoreBridge.isAvailable(context) }
                    val xrayVer = remember(context) {
                        if (xrayAvailable) XrayCoreBridge.coreVersion(context) ?: "26.11.9" else "—"
                    }
                    val engineDesc = when (coreEngine) {
                        CoreEnginePreference.AUTO -> strings.coreEngineAutoDesc
                        CoreEnginePreference.XRAY -> strings.coreEngineXrayDesc
                        CoreEnginePreference.SING_BOX -> strings.coreEngineSingBoxDesc
                    }
                    SubScreenBlockCard(title = strings.coreEngineTitle) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val options = listOf(
                                CoreEnginePreference.AUTO to strings.coreEngineAuto,
                                CoreEnginePreference.XRAY to strings.coreEngineXray,
                                CoreEnginePreference.SING_BOX to strings.coreEngineSingBox
                            )
                            options.forEach { (pref, label) ->
                                FilterChip(
                                    selected = coreEngine == pref,
                                    onClick = { onCoreEngineChange(pref) },
                                    enabled = pref != CoreEnginePreference.XRAY || xrayAvailable,
                                    label = { Text(label, maxLines = 1, softWrap = false) },
                                    modifier = Modifier.testTag("core_engine_${pref.key}")
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = engineDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "sing-box $singBoxVer  •  Xray-core $xrayVer",
                            style = MonoTextStyle.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(10.dp))
                        FilledTonalButton(
                            onClick = { showCoreInfoDialog = true },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("core_info_dialog_button")
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${strings.coreGuideButton} (${if (coreStatus == CoreEngineStatus.NATIVE_LIBBOX) strings.coreNativeBadge else strings.coreControlBadge})",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 2. Память и сборщик мусора ядра
                item {
                    SubScreenBlockCard(title = strings.coreMemorySection) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(strings.memoryCoreLimitTitle, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = strings.memoryCoreLimitDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = coreMemoryLimit,
                                onCheckedChange = onToggleCoreMemoryLimit,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("core_memory_limit_switch")
                            )
                        }
                    }
                }

                // 3. DNS ядра
                item {
                    SubScreenBlockCard(title = "DNS") {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = dnsRemote,
                            onValueChange = { dnsRemote = it },
                            label = { Text(strings.dnsRemote) },
                            singleLine = true,
                            textStyle = MonoTextStyle,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = dnsDirect,
                            onValueChange = { dnsDirect = it },
                            label = { Text(strings.dnsDirect) },
                            singleLine = true,
                            textStyle = MonoTextStyle,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(strings.dnsFakeIp, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = strings.coreDnsFakeIpDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.fakeIp,
                                onCheckedChange = { v -> onUpdateSettings { it.copy(fakeIp = v) } },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("core_fakeip_switch")
                            )
                        }
                    }
                }

                // 4. TUN и сеть ядра
                item {
                    SubScreenBlockCard(title = "TUN & IPv6") {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = mtu,
                            onValueChange = { mtu = it.filter(Char::isDigit).take(4) },
                            label = { Text(strings.tunMtu) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(strings.tunStack, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TunStack.entries.forEach { st ->
                                FilterChip(
                                    selected = settings.tunStackEnum == st,
                                    onClick = { onUpdateSettings { it.copy(tunStack = st.key) } },
                                    label = { Text(st.key, maxLines = 1, softWrap = false) }
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(strings.ipv6Mode, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Ipv6Mode.entries.forEach { m ->
                                FilterChip(
                                    selected = settings.ipv6ModeEnum == m,
                                    onClick = { onUpdateSettings { it.copy(ipv6Mode = m.key) } },
                                    label = { Text(m.key) }
                                )
                            }
                        }
                    }
                }

                item {
                    Surface(
                        onClick = { onOpenAutoSelect?.invoke() },
                        enabled = onOpenAutoSelect != null,
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("core_autoselect_hint_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.coreAutoSelectMovedHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            if (onOpenAutoSelect != null) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                onUpdateSettings {
                                    it.copy(
                                        dnsRemote = dnsRemote.trim().ifBlank { "https://1.1.1.1/dns-query" },
                                        dnsDirect = dnsDirect.trim().ifBlank { "https://dns.google/dns-query" },
                                        mtu = mtu.toIntOrNull()?.coerceIn(1200, 9000) ?: 1400
                                    )
                                }
                                onNotify(strings.msgSettingsSaved)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("core_save_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.save, maxLines = 1, softWrap = false)
                        }

                        OutlinedButton(
                            onClick = {
                                runCatching { context.startActivity(Intent(Settings.ACTION_VPN_SETTINGS)) }
                                    .onFailure { onNotify(it.localizedMessage ?: "VPN settings unavailable") }
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.VpnKey, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.openSystemVpn, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                    }
                }

                // 5. Конфигурация и логи ядра
                item {
                    SubScreenBlockCard(title = strings.coreDiagnosticsSection) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            onClick = onOpenJsonInspector,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("core_open_json_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Code,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        strings.openJsonInspector,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium)
                                    )
                                    Text(
                                        text = "${compiledConfig.outboundCount} ${strings.jsonOutbounds} • ${compiledConfig.routeRuleCount} ${strings.jsonRules} • ${compiledConfig.lineCount} ${strings.jsonLines}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            onClick = onOpenLogs,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("core_open_logs_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Terminal,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        strings.openLiveLogs,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium)
                                    )
                                    Text(
                                        text = "${logs.size} ${strings.settingsEventsCount}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppearanceSubScreen(
    localPrefs: LocalAppPrefs,
    rootStatus: RootProbeStatus,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onThemePaletteChange: (AppThemePalette) -> Unit = {},
    onDynamicColorChange: (Boolean) -> Unit,
    onNewYearThemeChange: (Boolean) -> Unit = {},
    onUpdateStealth: ((StealthKeepAliveConfig) -> StealthKeepAliveConfig) -> Unit,
    onSetRootVpnIconHidden: (Boolean) -> Unit,
    onOpenTileEditor: (TileEditorTab) -> Unit,
    onRunSetupWizard: () -> Unit = {},
    onRequestAddSystemTile: (() -> Unit)? = null,
    onBack: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val context = LocalContext.current

    var showLanguageDialog by remember { mutableStateOf(false) }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(strings.languageLabel) },
            text = {
                Column {
                    AppLanguage.entries.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onLanguageChange(lang)
                                    showLanguageDialog = false
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                .testTag("appearance_lang_${lang.code}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = localPrefs.language == lang,
                                onClick = null
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(lang.nativeName, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    val systemDark = isSystemInDarkTheme()
    val effectiveDark = when (localPrefs.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(strings.settingsGroupAppearance) },
            colors = liquidGlassTopBarColors(),
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("appearance_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.close)
                }
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Тема, цветовая палитра и язык
                item {
                    SubScreenBlockCard(
                        title = strings.appearanceThemeSection,
                        subtitle = strings.appearanceSubtitle
                    ) {
                        Spacer(Modifier.height(8.dp))
                        AppearanceActionRow(
                            icon = Icons.Outlined.Language,
                            iconBg = MaterialTheme.colorScheme.primaryContainer,
                            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                            title = strings.languageLabel,
                            subtitle = localPrefs.language.nativeName,
                            onClick = { showLanguageDialog = true },
                            testTag = "appearance_language_row"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 54.dp, top = 6.dp, bottom = 10.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )

                        // Theme Mode (System / Light / Dark)
                        Text(
                            text = strings.themeLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        val themeModes = listOf(
                            ThemeMode.SYSTEM to strings.themeSystem,
                            ThemeMode.LIGHT to strings.themeLight,
                            ThemeMode.DARK to strings.themeDark
                        )
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            themeModes.forEachIndexed { idx, (mode, label) ->
                                SegmentedButton(
                                    selected = localPrefs.themeMode == mode,
                                    onClick = { onThemeModeChange(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(idx, themeModes.size),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("appearance_theme_${mode.name.lowercase()}")
                                ) {
                                    Text(label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Color Theme Palettes
                        Text(
                            text = strings.themePaletteLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (localPrefs.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = strings.themePaletteDynamicNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        val dynamicActive = localPrefs.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AppThemePalette.entries.forEach { palette ->
                                val selected = !dynamicActive && localPrefs.themePalette == palette
                                val paletteName = when (palette) {
                                    AppThemePalette.JADE -> strings.themePaletteJade
                                    AppThemePalette.LIQUID_GLASS -> strings.themePaletteLiquidGlass
                                    AppThemePalette.AMOLED -> strings.themePaletteAmoled
                                    AppThemePalette.COBALT -> strings.themePaletteCobalt
                                    AppThemePalette.AMBER -> strings.themePaletteAmber
                                    AppThemePalette.VIOLET -> strings.themePaletteViolet
                                    AppThemePalette.SAKURA -> strings.themePaletteSakura
                                }
                                val previewSpec = palette.spec()
                                val previewScheme = if (effectiveDark || palette == AppThemePalette.AMOLED) {
                                    previewSpec.darkScheme
                                } else {
                                    previewSpec.lightScheme
                                }
                                ThemePalettePreviewCard(
                                    name = paletteName,
                                    selected = selected,
                                    bgColor = previewScheme.background,
                                    surfaceColor = previewScheme.surfaceContainerHigh,
                                    primaryColor = previewScheme.primary,
                                    secondaryColor = previewScheme.secondaryContainer,
                                    tertiaryColor = previewScheme.tertiary,
                                    onSurfaceColor = previewScheme.onSurface,
                                    isGlass = palette == AppThemePalette.LIQUID_GLASS,
                                    onClick = { onThemePaletteChange(palette) },
                                    modifier = Modifier.testTag("appearance_palette_${palette.key}")
                                )
                            }
                        }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 54.dp, top = 4.dp, bottom = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                            AppearanceSwitchRow(
                                icon = Icons.Outlined.ColorLens,
                                iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                                iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                                title = strings.dynamicColorLabel,
                                subtitle = strings.dynamicColorDesc,
                                checked = localPrefs.dynamicColor,
                                onCheckedChange = onDynamicColorChange,
                                testTag = "appearance_dynamic_color_switch"
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        Surface(
                            onClick = { onNewYearThemeChange(!localPrefs.newYearTheme) },
                            shape = RoundedCornerShape(18.dp),
                            color = if (localPrefs.newYearTheme) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.42f)
                            },
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(
                                width = if (localPrefs.newYearTheme) 1.5.dp else 1.dp,
                                brush = if (localPrefs.newYearTheme) {
                                    Brush.linearGradient(
                                        colors = listOf(
                                            NewYearGold.copy(alpha = 0.85f),
                                            NewYearFrost.copy(alpha = 0.72f)
                                        )
                                    )
                                } else {
                                    Brush.linearGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                        )
                                    )
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 68.dp)
                                .testTag("appearance_new_year_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 62.dp, height = 46.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    MaterialTheme.colorScheme.background
                                                )
                                            )
                                        )
                                        .border(
                                            width = 0.9.dp,
                                            color = if (localPrefs.newYearTheme) {
                                                NewYearGold.copy(alpha = 0.65f)
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                ) {
                                    NewYearMiniPreview(
                                        isDark = effectiveDark || localPrefs.themePalette == AppThemePalette.AMOLED,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AcUnit,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = strings.newYearThemeTitle,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = strings.newYearThemeDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = localPrefs.newYearTheme,
                                    onCheckedChange = onNewYearThemeChange,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("appearance_new_year_switch")
                                )
                            }
                        }
                    }
                }

                // 2. Плитки и панель управления
                item {
                    SubScreenBlockCard(
                        title = strings.appearanceTilesSection
                    ) {
                        Spacer(Modifier.height(8.dp))
                        AppearanceActionRow(
                            icon = Icons.Outlined.DashboardCustomize,
                            iconBg = MaterialTheme.colorScheme.primaryContainer,
                            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                            title = strings.appearanceDashboardTilesTitle,
                            subtitle = strings.appearanceDashboardTilesDesc,
                            onClick = { onOpenTileEditor(TileEditorTab.QUICK_SETUP) },
                            testTag = "appearance_dashboard_tiles_row"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 54.dp, top = 4.dp, bottom = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                        AppearanceActionRow(
                            icon = Icons.Outlined.Smartphone,
                            iconBg = MaterialTheme.colorScheme.secondaryContainer,
                            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                            title = strings.qsSystemTileTitle,
                            subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                                strings.qsSystemTileDescApi33
                            else strings.qsSystemTileDescLegacy,
                            onClick = { onRequestAddSystemTile?.invoke() },
                            testTag = "appearance_system_tile_row"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 54.dp, top = 4.dp, bottom = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                        AppearanceActionRow(
                            icon = Icons.Outlined.AutoAwesome,
                            iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                            iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                            title = strings.setupWizardReplayTitle,
                            subtitle = strings.setupWizardReplayDesc,
                            onClick = onRunSetupWizard,
                            testTag = "appearance_run_wizard_row"
                        )
                    }
                }

                // 3. Отображение и маскировка интерфейса
                item {
                    SubScreenBlockCard(
                        title = strings.appearanceStealthSection
                    ) {
                        Spacer(Modifier.height(8.dp))
                        AppearanceSwitchRow(
                            icon = Icons.Outlined.VisibilityOff,
                            iconBg = MaterialTheme.colorScheme.primaryContainer,
                            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                            title = strings.stealthExcludeRecentsTitle,
                            subtitle = strings.stealthExcludeRecentsDesc,
                            checked = localPrefs.stealth.excludeFromRecents,
                            onCheckedChange = { v -> onUpdateStealth { it.copy(excludeFromRecents = v) } },
                            testTag = "appearance_exclude_recents_switch"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 54.dp, top = 4.dp, bottom = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                        AppearanceSwitchRow(
                            icon = Icons.Outlined.ScreenshotMonitor,
                            iconBg = MaterialTheme.colorScheme.secondaryContainer,
                            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                            title = strings.stealthBlockScreenshotsTitle,
                            subtitle = strings.stealthBlockScreenshotsDesc,
                            checked = localPrefs.stealth.blockScreenshots,
                            onCheckedChange = { v -> onUpdateStealth { it.copy(blockScreenshots = v) } },
                            testTag = "appearance_block_screenshots_switch"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 54.dp, top = 4.dp, bottom = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                        AppearanceSwitchRow(
                            icon = Icons.Outlined.NotificationsOff,
                            iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                            iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                            title = strings.stealthDiscreetNotifTitle,
                            subtitle = strings.stealthDiscreetNotifDesc,
                            checked = localPrefs.stealth.discreetNotification,
                            onCheckedChange = { v -> onUpdateStealth { it.copy(discreetNotification = v) } },
                            testTag = "appearance_discreet_notif_switch"
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 54.dp, top = 4.dp, bottom = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                        AppearanceActionRow(
                            icon = Icons.Outlined.Security,
                            iconBg = MaterialTheme.colorScheme.surfaceContainerHighest,
                            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                            title = strings.stealthOpenNotifChannel,
                            subtitle = strings.stealthOpenNotifChannelDesc,
                            onClick = {
                                val targetChannel = if (localPrefs.stealth.discreetNotification) {
                                    HasuapVpnService.SILENT_CHANNEL_ID
                                } else {
                                    HasuapVpnService.CHANNEL_ID
                                }
                                RootSystemHelper.openNotificationChannelSettings(context, targetChannel)
                            },
                            testTag = "appearance_open_notif_channel_row"
                        )
                        if (rootStatus.granted) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 54.dp, top = 4.dp, bottom = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SettingsIconBadge(
                                    icon = Icons.Outlined.VpnKey,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(strings.stealthRootHideVpnIconTitle, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        strings.stealthRootHideVpnIconDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilledTonalButton(
                                        onClick = { onSetRootVpnIconHidden(true) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) { Text(strings.stealthRootHideBtn, style = MaterialTheme.typography.labelSmall) }
                                    OutlinedButton(
                                        onClick = { onSetRootVpnIconHidden(false) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) { Text(strings.stealthRootShowBtn, style = MaterialTheme.typography.labelSmall) }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun AppearanceActionRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(icon = icon, containerColor = iconBg, contentColor = iconTint)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AppearanceSwitchRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(icon = icon, containerColor = iconBg, contentColor = iconTint)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        )
    }
}

@Composable
internal fun ThemePalettePreviewCard(
    name: String,
    selected: Boolean,
    bgColor: Color,
    surfaceColor: Color,
    primaryColor: Color,
    secondaryColor: Color,
    tertiaryColor: Color,
    onSurfaceColor: Color,
    isGlass: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
            }
        ),
        modifier = modifier
            .width(114.dp)
            .heightIn(min = 104.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // Mini app UI preview box
            val previewBgModifier = if (isGlass) {
                Modifier
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                bgColor,
                                primaryColor.copy(alpha = 0.34f),
                                tertiaryColor.copy(alpha = 0.34f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.85f),
                                primaryColor.copy(alpha = 0.35f)
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
            } else {
                Modifier.background(bgColor)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .then(previewBgModifier)
                    .padding(7.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(onSurfaceColor.copy(alpha = 0.72f))
                        )
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(primaryColor)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(surfaceColor)
                            .then(
                                if (isGlass) {
                                    Modifier.border(
                                        width = 0.75.dp,
                                        color = Color.White.copy(alpha = 0.58f),
                                        shape = RoundedCornerShape(7.dp)
                                    )
                                } else Modifier
                            )
                            .padding(horizontal = 5.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(7.dp)
                                .clip(RoundedCornerShape(3.5.dp))
                                .background(primaryColor)
                        )
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(secondaryColor)
                        )
                    }
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(16.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(primaryColor)
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BackupSubScreen(
    onExportSingBoxJson: () -> Unit,
    onExportUriPlain: () -> Unit,
    onExportUriBase64: () -> Unit,
    onExportZipBackup: () -> Unit,
    onImportBackupFile: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(strings.exportTitle) },
            colors = liquidGlassTopBarColors(),
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.close)
                }
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    SubScreenBlockCard(title = strings.exportTitle, subtitle = strings.exportDesc) {
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = onExportSingBoxJson,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_json_button")
                            ) {
                                Icon(Icons.Outlined.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.exportSingBoxJson, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                            FilledTonalButton(
                                onClick = onExportZipBackup,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_zip_button")
                            ) {
                                Icon(Icons.Outlined.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.exportZipBackup, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onExportUriPlain,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_uri_button")
                            ) {
                                Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.exportUriPlain, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = onExportUriBase64,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.exportUriBase64, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onImportBackupFile,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("import_backup_button")
                        ) {
                            Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.importBackupFile, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AccountSubScreen(
    user: FirebaseUser?,
    hasLocalDataToMigrate: Boolean,
    isMigratingLocal: Boolean,
    onAuthSuccess: () -> Unit,
    onSignOut: () -> Unit,
    onMigrateLocalToCloud: () -> Unit,
    onClearData: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val isSignedIn = user != null

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            icon = {
                Icon(
                    Icons.Outlined.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(if (isSignedIn) strings.deleteCloudConfirmTitle else strings.deleteLocalConfirmTitle)
            },
            text = {
                Text(if (isSignedIn) strings.deleteCloudConfirmBody else strings.deleteLocalConfirmBody)
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text(strings.cancel) }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        showClearConfirm = false
                        onClearData()
                    }
                ) { Text(strings.confirm) }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(strings.settingsGroupAccount) },
            colors = liquidGlassTopBarColors(),
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.close)
                }
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (user == null) {
                    item {
                        SubScreenBlockCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Smartphone,
                                        contentDescription = strings.localModeBadge,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.accountSignedOutTitle,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = strings.localModeSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = strings.accountSignedOutDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = strings.accountOptionalNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )

                            if (authError != null) {
                                Spacer(Modifier.height(12.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = authError.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    authError = null
                                    isSigningIn = true
                                    AuthManager.onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        missingConfigMessage = strings.authErrorMissingConfig,
                                        onAuthSuccess = {
                                            isSigningIn = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isSigningIn = false
                                            authError = msg
                                        },
                                        onAuthCancelled = {
                                            isSigningIn = false
                                        }
                                    )
                                },
                                enabled = !isSigningIn,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("settings_google_signin_button")
                            ) {
                                if (isSigningIn) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(strings.authSigningIn, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                } else {
                                    Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.authSignInGoogle, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }

                    item {
                        SubScreenBlockCard {
                            OutlinedButton(
                                onClick = { showClearConfirm = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("clear_local_data_button")
                            ) {
                                Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(strings.deleteLocalData, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                } else {
                    item {
                        SubScreenBlockCard {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (user.photoUrl != null) {
                                    AsyncImage(
                                        model = user.photoUrl,
                                        contentDescription = user.displayName,
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = (user.displayName?.firstOrNull()
                                                ?: user.email?.firstOrNull() ?: 'H').uppercase(),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = user.displayName?.ifBlank { null } ?: "Google Account",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!user.email.isNullOrBlank()) {
                                        Text(
                                            text = user.email.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.CloudDone,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = strings.accountCloudActiveDesc,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(strings.signOut)
                            }
                        }
                    }

                    if (hasLocalDataToMigrate) {
                        item {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                border = liquidGlassBorder(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.CloudUpload,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = strings.migrateLocalTitle,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Text(
                                        text = strings.migrateLocalDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Button(
                                        onClick = onMigrateLocalToCloud,
                                        enabled = !isMigratingLocal,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("migrate_local_button")
                                    ) {
                                        if (isMigratingLocal) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(strings.migratingLocal, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                        } else {
                                            Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(strings.migrateLocalButton, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SubScreenBlockCard {
                            OutlinedButton(
                                onClick = { showClearConfirm = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("clear_cloud_data_button")
                            ) {
                                Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(strings.deleteCloudData, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LiveLogsSubScreen(
    logs: List<LogEntry>,
    onBack: () -> Unit,
    onClear: () -> Unit,
    onExport: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val clipboard = LocalClipboardManager.current
    var levelFilter by remember { mutableStateOf<LogLevel?>(null) }
    var search by remember { mutableStateOf("") }
    var paused by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val timeFmt = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }

    val visible = remember(logs, levelFilter, search) {
        val q = search.trim().lowercase()
        logs.filter { entry ->
            (levelFilter == null || entry.level == levelFilter) &&
                (q.isEmpty() || entry.message.lowercase().contains(q) || entry.source.lowercase().contains(q))
        }
    }

    LaunchedEffect(visible.size, paused) {
        if (!paused && visible.isNotEmpty()) {
            try {
                listState.animateScrollToItem(visible.lastIndex)
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(strings.liveLogsTitle) },
            colors = liquidGlassTopBarColors(),
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.close)
                }
            },
            actions = {
                IconButton(onClick = { paused = !paused }) {
                    Icon(
                        imageVector = if (paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (paused) strings.logsResume else strings.logsPause
                    )
                }
                IconButton(onClick = {
                    clipboard.setText(AnnotatedString(LiveLogBuffer.formatAsText(visible)))
                    onNotify(strings.copied)
                }) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = strings.copy)
                }
                IconButton(onClick = onExport) {
                    Icon(Icons.Outlined.Download, contentDescription = strings.logsExport)
                }
                IconButton(onClick = onClear) {
                    Icon(Icons.Outlined.DeleteSweep, contentDescription = strings.logsClear)
                }
            }
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(strings.logsSearch) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = levelFilter == null,
                    onClick = { levelFilter = null },
                    label = { Text("ALL") }
                )
                LogLevel.entries.forEach { lvl ->
                    FilterChip(
                        selected = levelFilter == lvl,
                        onClick = { levelFilter = lvl },
                        label = { Text(lvl.tag) }
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        if (visible.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(strings.logsEmpty, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(visible, key = { it.id }) { entry ->
                    val lvlColor = when (entry.level) {
                        LogLevel.ERROR -> MaterialTheme.colorScheme.error
                        LogLevel.WARN -> MaterialTheme.colorScheme.tertiary
                        LogLevel.INFO -> MaterialTheme.colorScheme.primary
                        LogLevel.DEBUG -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = timeFmt.format(Date(entry.timestampMs)),
                            style = MonoTextStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = entry.level.tag.take(1),
                            style = MonoTextStyle.copy(fontWeight = FontWeight.Bold),
                            color = lvlColor
                        )
                        Text(
                            text = "[${entry.source}] ${entry.message}",
                            style = MonoTextStyle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun JsonInspectorSubScreen(
    compiled: CompiledSingBoxResult,
    onBack: () -> Unit,
    onExport: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val clipboard = LocalClipboardManager.current

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(strings.jsonInspectorTitle) },
            colors = liquidGlassTopBarColors(),
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.close)
                }
            },
            actions = {
                IconButton(onClick = {
                    clipboard.setText(AnnotatedString(compiled.json))
                    onNotify(strings.copied)
                }) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = strings.copy)
                }
                IconButton(onClick = onExport) {
                    Icon(Icons.Outlined.Download, contentDescription = strings.exportSingBoxJson)
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProtocolPill("${compiled.outboundCount} ${strings.jsonOutbounds}")
            ProtocolPill("${compiled.routeRuleCount} ${strings.jsonRules}")
            ProtocolPill("${compiled.lineCount} ${strings.jsonLines}")
        }

        if (compiled.warnings.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = compiled.warnings.joinToString("\n"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .verticalScroll(rememberScrollState())
                .horizontalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            Text(
                text = compiled.json,
                style = MonoTextStyle,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
internal fun SubScreenBlockCard(
    title: String? = null,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        border = liquidGlassBorder(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}
