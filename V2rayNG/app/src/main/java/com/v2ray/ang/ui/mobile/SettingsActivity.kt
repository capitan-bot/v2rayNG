package com.v2ray.ang.ui.mobile

import androidx.compose.ui.res.stringResource

import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.v2ray.ang.AppConfig
import com.v2ray.ang.AppConfig.VPN
import com.v2ray.ang.R
import com.v2ray.ang.handler.AppLocaleManager
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.handler.MmkvManager.rememberMmkvBool
import com.v2ray.ang.handler.MmkvManager.rememberMmkvString
import com.v2ray.ang.ui.mobile.base.BaseComponentActivity
import com.v2ray.ang.ui.mobile.compose.AppTopBar
import com.v2ray.ang.ui.mobile.compose.CollapsiblePreferenceGroupHeader
import com.v2ray.ang.ui.mobile.compose.NavigationBarsSpacer
import com.v2ray.ang.ui.mobile.compose.SettingsEditItem
import com.v2ray.ang.ui.mobile.compose.SettingsListItem
import com.v2ray.ang.ui.mobile.compose.SettingsMenuItem
import com.v2ray.ang.ui.mobile.compose.SettingsSwitchItem
import com.v2ray.ang.ui.mobile.compose.ThemeManager
import com.v2ray.ang.ui.mobile.compose.verticalScrollbar
import com.v2ray.ang.vm.SettingsViewModel
import kotlinx.coroutines.launch

class SettingsActivity : BaseComponentActivity() {

    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.refreshSystemVpnSettingsAvailability()
            }
        }
    }

    @Composable
    override fun ScreenContent() {
        SettingsScreen(
            viewModel = viewModel,
            onBackClick = { finish() },
            onModeHelpClicked = { viewModel.openModeHelp(this) },
            onSystemVpnSettingsClicked = { viewModel.openSystemVpnSettings(this) }
        )
    }
}

@Composable
private fun SettingsCardBody(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
    ) {
        content()
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 8.dp)
    )
    SettingsCardBody(content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBackClick: () -> Unit,
    onModeHelpClicked: () -> Unit,
    onSystemVpnSettingsClicked: () -> Unit
) {
    val scrollState = rememberScrollState()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val systemVpnSettingsAvailable by viewModel.systemVpnSettingsAvailable.collectAsStateWithLifecycle()
    var advancedExpanded by rememberSaveable { mutableStateOf(false) }

    var mode by rememberMmkvString(AppConfig.PREF_MODE, VPN)
    var isBooted by rememberMmkvBool(AppConfig.PREF_IS_BOOTED, false)
    var ipv6Enabled by rememberMmkvBool(AppConfig.PREF_IPV6_ENABLED, false)

    var enableLocalProxy by rememberMmkvBool(AppConfig.PREF_ENABLE_LOCAL_PROXY, true)
    var socksPort by rememberMmkvString(AppConfig.PREF_SOCKS_PORT, "")
    var dynamicSocksPort by rememberMmkvBool(AppConfig.PREF_DYNAMIC_SOCKS_PORT, false)
    var proxySharing by rememberMmkvBool(AppConfig.PREF_PROXY_SHARING, false)
    var appendHttpProxy by rememberMmkvBool(AppConfig.PREF_APPEND_HTTP_PROXY, false)
    var useHevTun by rememberMmkvBool(AppConfig.PREF_USE_HEV_TUNNEL, true)

    var remoteDns by rememberMmkvString(AppConfig.PREF_REMOTE_DNS, "")
    var domesticDns by rememberMmkvString(AppConfig.PREF_DOMESTIC_DNS, "")
    var localDns by rememberMmkvBool(AppConfig.PREF_LOCAL_DNS_ENABLED, false)

    var delayTestUrl by rememberMmkvString(AppConfig.PREF_DELAY_TEST_URL, "")
    var realPingConcurrency by rememberMmkvString(AppConfig.PREF_REAL_PING_CONCURRENCY, "16")

    var uiModeNight by rememberMmkvString(AppConfig.PREF_UI_MODE_NIGHT, "0")
    var language by remember {
        mutableStateOf(MmkvManager.decodeSettingsString(AppConfig.PREF_LANGUAGE, "auto") ?: "auto")
    }
    var speedEnabled by rememberMmkvBool(AppConfig.PREF_SPEED_ENABLED, false)
    var confirmRemove by rememberMmkvBool(AppConfig.PREF_CONFIRM_REMOVE, false)

    var fragment by rememberMmkvBool(AppConfig.PREF_FRAGMENT_ENABLED, false)
    var fragmentLength by rememberMmkvString(AppConfig.PREF_FRAGMENT_LENGTH, "50-100")
    var fragmentInterval by rememberMmkvString(AppConfig.PREF_FRAGMENT_INTERVAL, "10-20")
    var mux by rememberMmkvBool(AppConfig.PREF_MUX_ENABLED, false)

    val isVpn = mode == VPN
    val localProxyForced = isVpn && useHevTun
    val effectiveLocalProxy = enableLocalProxy || localProxyForced

    val languageEntries = stringArrayResource(R.array.language_select).toList()
    val languageValues = stringArrayResource(R.array.language_select_value).toList()
    val modeEntries = stringArrayResource(R.array.mode_entries).toList()
    val modeValues = stringArrayResource(R.array.mode_value).toList()
    val themeEntries = listOf(stringResource(R.string.cap_theme_dark), stringResource(R.string.cap_theme_light), stringResource(R.string.cap_theme_auto))
    val themeValues = listOf("0", "1", "2")

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.cap_settings),
                onBackClick = onBackClick,
                isLoading = isLoading
            )
        }
    ) { innerPadding ->
        CompositionLocalProvider(LocalLayoutDirection provides LocalLayoutDirection.current) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScrollbar(scrollState)
                    .verticalScroll(scrollState)
            ) {
                SettingsCard(stringResource(R.string.cap_set_connection)) {
                    SettingsSwitchItem(
                        title = stringResource(R.string.cap_boot),
                        checked = isBooted,
                        onCheckedChange = { isBooted = it }
                    )
                    SettingsListItem(
                        title = stringResource(R.string.cap_mode),
                        entries = modeEntries,
                        values = modeValues,
                        selectedValue = mode,
                        onSelected = { mode = it }
                    )
                    SettingsMenuItem(
                        title = stringResource(R.string.cap_mode_help),
                        onClick = onModeHelpClicked
                    )
                    SettingsSwitchItem(
                        title = stringResource(R.string.cap_ipv6),
                        checked = ipv6Enabled,
                        onCheckedChange = { ipv6Enabled = it }
                    )
                    if (systemVpnSettingsAvailable) {
                        SettingsMenuItem(
                            title = stringResource(R.string.cap_sys_vpn),
                            onClick = onSystemVpnSettingsClicked
                        )
                    }
                }

                SettingsCard(stringResource(R.string.cap_proxy)) {
                    SettingsSwitchItem(
                        title = stringResource(R.string.cap_local_proxy),
                        checked = enableLocalProxy,
                        enabled = !localProxyForced,
                        onCheckedChange = {
                            if (!localProxyForced) {
                                enableLocalProxy = it
                                if (!it && appendHttpProxy) {
                                    appendHttpProxy = false
                                }
                            }
                        }
                    )
                    SettingsEditItem(
                        title = stringResource(R.string.cap_socks_port),
                        value = socksPort,
                        enabled = effectiveLocalProxy && !dynamicSocksPort,
                        keyboardNumber = true,
                        onValueChanged = { socksPort = it }
                    )
                    SettingsSwitchItem(
                        title = stringResource(R.string.cap_proxy_share),
                        checked = proxySharing,
                        enabled = effectiveLocalProxy,
                        onCheckedChange = { proxySharing = it }
                    )
                }

                SettingsCard("DNS") {
                    SettingsEditItem(
                        title = stringResource(R.string.cap_dns_remote),
                        value = remoteDns,
                        onValueChanged = { remoteDns = it }
                    )
                    SettingsEditItem(
                        title = stringResource(R.string.cap_dns_domestic),
                        value = domesticDns,
                        onValueChanged = { domesticDns = it }
                    )
                    SettingsSwitchItem(
                        title = stringResource(R.string.cap_dns_local),
                        checked = localDns,
                        enabled = isVpn,
                        onCheckedChange = { localDns = it }
                    )
                }

                SettingsCard(stringResource(R.string.cap_ping)) {
                    SettingsEditItem(
                        title = stringResource(R.string.cap_ping_url),
                        value = delayTestUrl,
                        onValueChanged = { delayTestUrl = it }
                    )
                    SettingsEditItem(
                        title = stringResource(R.string.cap_ping_conc),
                        value = realPingConcurrency,
                        keyboardNumber = true,
                        onValueChanged = { realPingConcurrency = it }
                    )
                }

                SettingsCard(stringResource(R.string.cap_ui)) {
                    SettingsListItem(
                        title = stringResource(R.string.cap_theme),
                        entries = themeEntries,
                        values = themeValues,
                        selectedValue = uiModeNight,
                        onSelected = {
                            uiModeNight = it
                            ThemeManager.setThemeMode(it)
                        }
                    )
                    SettingsListItem(
                        title = stringResource(R.string.cap_language),
                        entries = languageEntries,
                        values = languageValues,
                        selectedValue = language,
                        onSelected = {
                            language = it
                            AppLocaleManager.setApplicationLanguage(it)
                        }
                    )
                    SettingsSwitchItem(
                        title = stringResource(R.string.cap_speed_notif),
                        checked = speedEnabled,
                        onCheckedChange = { speedEnabled = it }
                    )
                    SettingsSwitchItem(
                        title = stringResource(R.string.cap_confirm_del),
                        checked = confirmRemove,
                        onCheckedChange = { confirmRemove = it }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                CollapsiblePreferenceGroupHeader(
                    title = stringResource(R.string.cap_advanced),
                    expanded = advancedExpanded,
                    onExpandedChange = { advancedExpanded = it }
                )
                if (advancedExpanded) {
                    SettingsCardBody {
                        SettingsSwitchItem(
                            title = stringResource(R.string.cap_fragment),
                            checked = fragment,
                            onCheckedChange = { fragment = it }
                        )
                        SettingsEditItem(
                            title = stringResource(R.string.cap_frag_len),
                            value = fragmentLength,
                            enabled = fragment,
                            onValueChanged = { fragmentLength = it }
                        )
                        SettingsEditItem(
                            title = stringResource(R.string.cap_frag_int),
                            value = fragmentInterval,
                            enabled = fragment,
                            onValueChanged = { fragmentInterval = it }
                        )
                        SettingsSwitchItem(
                            title = stringResource(R.string.cap_mux),
                            checked = mux,
                            onCheckedChange = { mux = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                NavigationBarsSpacer()
            }
        }
    }
}
