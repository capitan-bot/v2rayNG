package com.v2ray.ang.ui.mobile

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
    val themeEntries = listOf("تیره", "روشن", "خودکار (مثل گوشی)")
    val themeValues = listOf("0", "1", "2")

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            AppTopBar(
                title = "تنظیمات",
                onBackClick = onBackClick,
                isLoading = isLoading
            )
        }
    ) { innerPadding ->
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScrollbar(scrollState)
                    .verticalScroll(scrollState)
            ) {
                SettingsCard("تنظیمات اتصال") {
                    SettingsSwitchItem(
                        title = "اتصال خودکار هنگام روشن شدن گوشی",
                        checked = isBooted,
                        onCheckedChange = { isBooted = it }
                    )
                    SettingsListItem(
                        title = "حالت اتصال",
                        entries = modeEntries,
                        values = modeValues,
                        selectedValue = mode,
                        onSelected = { mode = it }
                    )
                    SettingsMenuItem(
                        title = "راهنمای حالت اتصال",
                        onClick = onModeHelpClicked
                    )
                    SettingsSwitchItem(
                        title = "پشتیبانی از IPv6",
                        checked = ipv6Enabled,
                        onCheckedChange = { ipv6Enabled = it }
                    )
                    if (systemVpnSettingsAvailable) {
                        SettingsMenuItem(
                            title = "تنظیمات VPN سیستم (اتصال همیشه روشن)",
                            onClick = onSystemVpnSettingsClicked
                        )
                    }
                }

                SettingsCard("پروکسی") {
                    SettingsSwitchItem(
                        title = "پروکسی محلی",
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
                        title = "پورت SOCKS",
                        value = socksPort,
                        enabled = effectiveLocalProxy && !dynamicSocksPort,
                        keyboardNumber = true,
                        onValueChanged = { socksPort = it }
                    )
                    SettingsSwitchItem(
                        title = "اشتراک پروکسی با دستگاه‌های شبکه",
                        checked = proxySharing,
                        enabled = effectiveLocalProxy,
                        onCheckedChange = { proxySharing = it }
                    )
                }

                SettingsCard("DNS") {
                    SettingsEditItem(
                        title = "DNS راه دور",
                        value = remoteDns,
                        onValueChanged = { remoteDns = it }
                    )
                    SettingsEditItem(
                        title = "DNS داخلی",
                        value = domesticDns,
                        onValueChanged = { domesticDns = it }
                    )
                    SettingsSwitchItem(
                        title = "DNS محلی",
                        checked = localDns,
                        enabled = isVpn,
                        onCheckedChange = { localDns = it }
                    )
                }

                SettingsCard("تست پینگ") {
                    SettingsEditItem(
                        title = "آدرس تست پینگ",
                        value = delayTestUrl,
                        onValueChanged = { delayTestUrl = it }
                    )
                    SettingsEditItem(
                        title = "تعداد تست هم‌زمان",
                        value = realPingConcurrency,
                        keyboardNumber = true,
                        onValueChanged = { realPingConcurrency = it }
                    )
                }

                SettingsCard("نمایش و رابط کاربری") {
                    SettingsListItem(
                        title = "تم برنامه",
                        entries = themeEntries,
                        values = themeValues,
                        selectedValue = uiModeNight,
                        onSelected = {
                            uiModeNight = it
                            ThemeManager.setThemeMode(it)
                        }
                    )
                    SettingsListItem(
                        title = "زبان برنامه",
                        entries = languageEntries,
                        values = languageValues,
                        selectedValue = language,
                        onSelected = {
                            language = it
                            AppLocaleManager.setApplicationLanguage(it)
                        }
                    )
                    SettingsSwitchItem(
                        title = "نمایش سرعت در اعلان",
                        checked = speedEnabled,
                        onCheckedChange = { speedEnabled = it }
                    )
                    SettingsSwitchItem(
                        title = "تأیید قبل از حذف",
                        checked = confirmRemove,
                        onCheckedChange = { confirmRemove = it }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                CollapsiblePreferenceGroupHeader(
                    title = "پیشرفته",
                    expanded = advancedExpanded,
                    onExpandedChange = { advancedExpanded = it }
                )
                if (advancedExpanded) {
                    SettingsCardBody {
                        SettingsSwitchItem(
                            title = "فرگمنت (کمک به عبور از فیلترینگ)",
                            checked = fragment,
                            onCheckedChange = { fragment = it }
                        )
                        SettingsEditItem(
                            title = "طول فرگمنت",
                            value = fragmentLength,
                            enabled = fragment,
                            onValueChanged = { fragmentLength = it }
                        )
                        SettingsEditItem(
                            title = "فاصله‌ی فرگمنت",
                            value = fragmentInterval,
                            enabled = fragment,
                            onValueChanged = { fragmentInterval = it }
                        )
                        SettingsSwitchItem(
                            title = "Mux (چندگانه‌سازی اتصال)",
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
