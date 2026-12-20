package com.wasimaster.wmpass.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import com.wasimaster.wmpass.ui.vault.page
import com.wasimaster.wmpass.core.ImportPreview
import com.wasimaster.wmpass.core.NativeFailure
import com.wasimaster.wmpass.core.Pass
import com.wasimaster.wmpass.core.QuickUnlock
import com.wasimaster.wmpass.core.SlotView
import com.wasimaster.wmpass.core.Summary
import com.wasimaster.wmpass.ui.door.PasswordPill
import com.wasimaster.wmpass.ui.help.Help
import com.wasimaster.wmpass.ui.help.helpAnchor
import com.wasimaster.wmpass.ui.icons.PassIcons
import com.wasimaster.wmpass.ui.parts.GlyphTile
import com.wasimaster.wmpass.ui.parts.Pill
import com.wasimaster.wmpass.ui.parts.PrimaryButton
import com.wasimaster.wmpass.ui.parts.QuietButton
import com.wasimaster.wmpass.ui.parts.SiteTile
import com.wasimaster.wmpass.ui.theme.Accent
import com.wasimaster.wmpass.ui.theme.Look
import com.wasimaster.wmpass.ui.theme.palette
import com.wasimaster.wmpass.ui.vault.AllTabs
import com.wasimaster.wmpass.ui.vault.ConfirmSheet
import com.wasimaster.wmpass.ui.vault.LocalShell
import com.wasimaster.wmpass.ui.vault.PassSheet
import com.wasimaster.wmpass.ui.vault.SheetField
import com.wasimaster.wmsuite.settings.ActionRow
import com.wasimaster.wmsuite.settings.ChoiceSetting
import com.wasimaster.wmsuite.settings.NavRow
import com.wasimaster.wmsuite.settings.ReorderableColumn
import com.wasimaster.wmsuite.settings.SettingsGroup
import com.wasimaster.wmsuite.settings.ToggleSetting
import com.wasimaster.wmsuite.settings.WmScreen
import com.wasimaster.wmsuite.settings.routeAccent
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

/** Çark simgesinin arkasındaki her sayfa. */
fun NavGraphBuilder.settingsGraph() {
    page("settings") { SettingsRoot() }
    page("settings/security") { SecurityScreen() }
    page("settings/look") { LookScreen() }
    page("settings/appearance") { AppearanceHub() }
    page("settings/editing") { EditingHub() }
    page("settings/tools") { ToolsHub() }
    page("settings/trash") { TrashScreen() }
    page("settings/shelf") { ShelfScreen() }
    page("settings/folders") { FoldersScreen() }
    page("settings/import") { ImportScreen() }
    page("settings/export") { ExportScreen() }
    page("settings/compare") { CompareScreen() }
    page("settings/about") { AboutScreen() }
    page("settings/breaches") { BreachScreen() }
    page("settings/backup") { BackupScreen() }
    page("settings/sync") { SyncScreen() }
    page("settings/aliases") { AliasScreen() }
    page("settings/usernames") { UsernameScreen() }
    page("settings/inbox") { InboxScreen() }
    page("settings/inbox/{id}") { entry -> InboxSessionScreen(entry.arguments?.getString("id").orEmpty()) }
    page("settings/inbox/{id}/{message}") { entry ->
        MailScreen(entry.arguments?.getString("id").orEmpty(), entry.arguments?.getString("message").orEmpty())
    }
    page("settings/hardware") { HardwareScreen() }
    page("settings/vaults") { VaultsScreen() }
    page("settings/receive") { ReceiveScreen() }
    page("settings/shortcuts") { ShortcutsScreen() }
    page("settings/themes") { ThemesScreen() }
    page("settings/icons") { IconsScreen() }
    page("settings/list") { ListSettingsScreen() }
    page("settings/navigation") { NavigationSettingsScreen() }
    page("settings/add") { AddMenuScreen() }
    page("settings/editor") { EditorSettingsScreen() }
    page("settings/tags") { BulkTagsScreen() }
    page("settings/entry") { EntrySettingsScreen() }
    page("settings/codes") { CodesSettingsScreen() }
    page("settings/widgets") { WidgetSettingsScreen() }
    page("settings/generator") { GeneratorSettingsScreen() }
    page("settings/health") { HealthSettingsScreen() }
    page("settings/file") { SettingsFileScreen() }
    page("settings/search") { SettingsSearchScreen() }
    page("settings/guide") { com.wasimaster.wmpass.ui.help.GuideScreen() }
    page("settings/theme_edit/{id}") { entry -> ThemeEditor(entry.arguments?.getString("id").orEmpty()) }
}

@Composable
private fun back(): () -> Unit {
    val shell = LocalShell.current
    return { shell.nav.popBackStack() }
}

@Composable
fun SettingsRoot() {
    var searching by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    androidx.compose.animation.AnimatedContent(
        searching,
        transitionSpec = {
            androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(180)) togetherWith
                androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(120))
        },
        label = "settingsSearch",
    ) { open ->
        if (open) SettingsSearchPane { searching = false } else SettingsHome { searching = true }
    }
}

@Composable
private fun SettingsHome(onSearch: () -> Unit) {
    val shell = LocalShell.current
    val nav = shell.nav
    WmScreen(
        "Ayarlar",
        onBack = back(),
        actions = {
            androidx.compose.material3.IconButton(onClick = onSearch) { Icon(PassIcons.Search, "Ayarlarda ara") }
        },
    ) {
        SettingsGroup("Koruma") {
            item {
                NavRow("Güvenlik", "Otomatik kilitleme, biyometrik, zorlama ve acil durum erişimi", route = "settings/security", accent = routeAccent("settings/security"), icon = PassIcons.Shield) { nav.navigate("settings/security") }
            }
            item {
                NavRow("Gizli raf", "Kayıtları listelerden ve otomatik doldurmadan gizle", route = "settings/shelf", accent = routeAccent("settings/shelf"), icon = PassIcons.VisibilityLock) { nav.navigate("settings/shelf") }
            }
            item {
                NavRow("İhlaller", "Şifreleri ve e-posta adreslerini bilinen sızıntılara karşı kontrol et", route = "settings/breaches", accent = routeAccent("settings/breaches"), icon = PassIcons.LocalFireDepartment) { nav.navigate("settings/breaches") }
            }
            item {
                NavRow("Sağlık kontrolleri", "Hangi sorunların listeleneceğini seç", route = "settings/health", accent = routeAccent("settings/health"), icon = PassIcons.EcgHeart) { nav.navigate("settings/health") }
            }
        }
        SettingsGroup("Kasanız") {
            item {
                NavRow("Klasörler", route = "settings/folders", accent = routeAccent("settings/folders"), icon = PassIcons.Folder) { nav.navigate("settings/folders") }
            }
            item {
                NavRow("Çöp Kutusu", route = "settings/trash", accent = routeAccent("settings/trash"), icon = PassIcons.Delete) { nav.navigate("settings/trash") }
            }
            item {
                NavRow("İçe aktar", "1Password, Bitwarden, Chrome, KeePass ve daha fazlasından", route = "settings/import", accent = routeAccent("settings/import"), icon = PassIcons.Download) { nav.navigate("settings/import") }
            }
            item {
                NavRow("Dışa aktar", route = "settings/export", accent = routeAccent("settings/export"), icon = PassIcons.Upload) { nav.navigate("settings/export") }
            }
        }
        SettingsGroup("Yedekleme ve senkronizasyon") {
            item {
                NavRow("Yedeklemeler", "Planlı şifreli kopyalar", route = "settings/backup", accent = routeAccent("settings/backup"), icon = PassIcons.Backup) { nav.navigate("settings/backup") }
            }
            item {
                NavRow("Senkronizasyon ve hesaplar", "Diğer cihazlar, sunucular, Bitwarden ve KeePass", route = "settings/sync", accent = routeAccent("settings/sync"), icon = PassIcons.Sync) { nav.navigate("settings/sync") }
            }
        }
        SettingsGroup("Araçlar ve özelleştirme") {
            item {
                NavRow("Araçlar", "E-posta takma adları, geçici gelen kutusu, adlar ve karşılaştırma", route = "settings/tools", accent = routeAccent("settings/tools"), icon = PassIcons.Widgets) { nav.navigate("settings/tools") }
            }
            item {
                NavRow("Görünüm", "Stil, tema, simgeler, liste ve öğe sayfası", route = "settings/appearance", accent = routeAccent("settings/appearance"), icon = PassIcons.Palette) { nav.navigate("settings/appearance") }
            }
            item {
                NavRow("Ekleme ve düzenleme", "Ekleme menüsü, düzenleyici ve şifre üretici", route = "settings/editing", accent = routeAccent("settings/editing"), icon = PassIcons.Edit) { nav.navigate("settings/editing") }
            }
            item {
                NavRow("Klavye kısayolları", "Bağlı veya eşleşmiş klavyeler için", route = "settings/shortcuts", accent = routeAccent("settings/shortcuts"), icon = PassIcons.Keyboard) { nav.navigate("settings/shortcuts") }
            }
        }
        SettingsGroup("Bu uygulama") {
            item {
                NavRow("Ayarlar dosyası", "Dışa aktar, içe aktar veya sıfırla", route = "settings/file", accent = routeAccent("settings/file"), icon = PassIcons.ImportExport) { nav.navigate("settings/file") }
            }
            item {
                NavRow("Rehber", "Her ayarın ve ekranın ne yaptığı ve turlar", route = "settings/guide", accent = routeAccent("settings/guide"), icon = PassIcons.Help) { nav.navigate("settings/guide") }
            }
            item {
                NavRow("Hakkında", route = "settings/about", accent = routeAccent("settings/about"), icon = PassIcons.Info) { nav.navigate("settings/about") }
            }
        }
    }
}

@Composable
private fun SettingsHub(title: String, route: String, content: @Composable () -> Unit) {
    WmScreen(title, route = route, onBack = back(), content = content)
}

@Composable
private fun AppearanceHub() {
    val nav = LocalShell.current.nav
    SettingsHub("Görünüm", "settings/appearance") {
        SettingsGroup("Nasıl görünür") {
            item {
                NavRow("Stil ve tema", "Stil, tema, karanlık mod ve hareket", route = "settings/look", accent = routeAccent("settings/look"), icon = PassIcons.Palette) { nav.navigate("settings/look") }
            }
            item {
                NavRow("Simgeler", "Uygulama simgeleri, site simgeleri ve diğerleri", route = "settings/icons", accent = routeAccent("settings/icons"), icon = PassIcons.Image) { nav.navigate("settings/icons") }
            }
        }
        SettingsGroup("Ne gösterir") {
            item {
                NavRow("Kasa listesi", "Düzen, sıralama, satırlar ve hareketler", route = "settings/list", accent = routeAccent("settings/list"), icon = PassIcons.ViewAgenda) { nav.navigate("settings/list") }
            }
            item {
                NavRow("Gezinme", "Sayfalar, etiketler ve düğmeler", route = "settings/navigation", accent = routeAccent("settings/navigation"), icon = PassIcons.Dashboard) { nav.navigate("settings/navigation") }
            }
            item {
                NavRow("Öğe sayfası", "Düğmeler, alanlar ve geçmiş", route = "settings/entry", accent = routeAccent("settings/entry"), icon = PassIcons.Description) { nav.navigate("settings/entry") }
            }
            item {
                NavRow("Kodlar", "Boyut, gruplama ve gizlilik", route = "settings/codes", accent = routeAccent("settings/codes"), icon = PassIcons.Pin) { nav.navigate("settings/codes") }
            }
            item {
                NavRow("Widget'lar", "Renkler, hızlı çubuk ve kilitleme düğmesi", route = "settings/widgets", accent = routeAccent("settings/widgets"), icon = PassIcons.Widgets) { nav.navigate("settings/widgets") }
            }
        }
    }
}

@Composable
private fun EditingHub() {
    val nav = LocalShell.current.nav
    SettingsHub("Ekleme ve düzenleme", "settings/editing") {
        SettingsGroup("Yeni öğeler") {
            item {
                NavRow("Ekleme menüsü", "Hangi türlerin ve hangi sırayla sunulacağı", route = "settings/add", accent = routeAccent("settings/add"), icon = PassIcons.Add) { nav.navigate("settings/add") }
            }
            item {
                NavRow("Şifre üretici", "Yeni bir şifrenin nasıl görüneceği", route = "settings/generator", accent = routeAccent("settings/generator"), icon = PassIcons.Casino) { nav.navigate("settings/generator") }
            }
        }
        SettingsGroup("Düzenleme") {
            item {
                NavRow("Düzenleyici", "Neyin açık veya katlanmış başlayacağı", route = "settings/editor", accent = routeAccent("settings/editor"), icon = PassIcons.Edit) { nav.navigate("settings/editor") }
            }
        }
    }
}

@Composable
private fun ToolsHub() {
    val nav = LocalShell.current.nav
    SettingsHub("Araçlar", "settings/tools") {
        SettingsGroup("Adresler ve adlar") {
            item {
                NavRow("E-posta takma adları", "SimpleLogin, addy.io, Firefox Relay, DuckDuckGo", route = "settings/aliases", accent = routeAccent("settings/aliases"), icon = PassIcons.AlternateEmail) { nav.navigate("settings/aliases") }
            }
            item {
                NavRow("Geçici gelen kutusu", "Tek bir kayıt için kullan-at adres", route = "settings/inbox", accent = routeAccent("settings/inbox"), icon = PassIcons.Inbox) { nav.navigate("settings/inbox") }
            }
            item {
                NavRow("Kullanıcı adı kontrolü", "Bir adın hangi sitelerde boş olduğunu gör", route = "settings/usernames", accent = routeAccent("settings/usernames"), icon = PassIcons.PersonSearch) { nav.navigate("settings/usernames") }
            }
        }
        SettingsGroup("Şifreler") {
            item {
                NavRow("İki şifreyi karşılaştır", route = "settings/compare", accent = routeAccent("settings/compare"), icon = PassIcons.Balance) { nav.navigate("settings/compare") }
            }
        }
    }
}

/** Araçlar sekmesi: dock'a ekleyenler için aynı araçlar el altında. */
@Composable
fun ToolsBody() {
    val nav = LocalShell.current.nav
    SettingsGroup {
        item {
            NavRow("E-posta takma adları", icon = PassIcons.AlternateEmail) { nav.navigate("settings/aliases") }
        }
        item {
            NavRow("Geçici gelen kutusu", icon = PassIcons.Inbox) { nav.navigate("settings/inbox") }
        }
        item {
            NavRow("Kullanıcı adı kontrolü", icon = PassIcons.PersonSearch) { nav.navigate("settings/usernames") }
        }
        item {
            NavRow("İhlaller", icon = PassIcons.LocalFireDepartment) { nav.navigate("settings/breaches") }
        }
        item {
            NavRow("İki şifreyi karşılaştır", icon = PassIcons.Balance) { nav.navigate("settings/compare") }
        }
        item {
            NavRow("Ayarlar", icon = PassIcons.Settings) { nav.navigate("settings") }
        }
    }
}

// ---- güvenlik ----

@Composable
private fun SecurityScreen() {
    val shell = LocalShell.current
    val prefs = shell.prefs
    val context = LocalContext.current
    val revision by Pass.revision.collectAsStateWithLifecycle()
    var slots by remember { mutableStateOf<List<SlotView>>(emptyList()) }
    var sheet by rememberSaveable { mutableStateOf<String?>(null) }
    var refresh by remember { mutableStateOf(0) }
    var browsers by remember { mutableStateOf<List<com.wasimaster.wmpass.system.BrowserAutofill.Browser>>(emptyList()) }
    val browserScope = androidx.compose.runtime.rememberCoroutineScope()
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        browserScope.launch { browsers = com.wasimaster.wmpass.system.BrowserAutofill.browsers(context) }
        onPauseOrDispose { }
    }
    LaunchedEffect(revision, refresh) { slots = runCatching { Pass.slots() }.getOrDefault(emptyList()) }
    LaunchedEffect(Unit) {
        if (com.wasimaster.wmpass.system.KeyboardProvider.installed(context)) prefs.switchOnFirstTime(prefs.keyboardAccess)
        prefs.wearAccess.load()
    }
    val quick = remember { runCatching { QuickUnlock(context) }.getOrNull() }
    var quickOn by remember { mutableStateOf(quick?.enrolledFile() != null) }
    val keyFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pendingKeyFile = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            sheet = "keyfile"
        }
    }
    WmScreen("Güvenlik", route = "settings/security", onBack = back()) {
        SettingsGroup("Kilitleme", modifier = Modifier.helpAnchor("group:security.locking")) {
            item {
                ChoiceSetting(
                    "Uygulamadan çıkınca kilitle",
                    info = infoFor("lock_after"),
                    options = listOf(0 to "Hemen", 60 to "1 dk", 300 to "5 dk", 1800 to "30 dk", -1 to "Asla"),
                    selected = prefs.lockAfter,
                    icon = PassIcons.LockClock,
                    detail = choiceDetail("lock_after"),
                ) { prefs.updateLockAfter(it) }
            }
            item {
                ToggleSetting(
                    "Parmak iziyle kilit aç",
                    "Telefonunuzun güvenli donanımı anahtarı saklar. Telefona yeni bir parmak izi eklenirse bu özellik kapanır.",
                    quickOn,
                    info = Help.info("action.fingerprint_unlock"),
                    icon = PassIcons.Fingerprint,
                    enabled = quick != null,
                ) { on ->
                    if (!on) {
                        quick?.disable()
                        quickOn = false
                    } else {
                        val activity = context as? FragmentActivity ?: return@ToggleSetting
                        val file = Pass.currentFileName ?: return@ToggleSetting
                        val cipher = runCatching { quick?.cipherForEnrolling(file) }.getOrNull() ?: return@ToggleSetting
                        val prompt = BiometricPrompt(
                            activity,
                            ContextCompat.getMainExecutor(context),
                            object : BiometricPrompt.AuthenticationCallback() {
                                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                    shell.launch {
                                        quick?.finishEnrolling(file, result.cryptoObject!!.cipher!!, Pass.keyForWrapping())
                                        quickOn = true
                                        shell.haptics.confirm()
                                    }
                                }
                            },
                        )
                        prompt.authenticate(
                            BiometricPrompt.PromptInfo.Builder()
                                .setTitle("WM Pass kilidini parmak izinizle açın")
                                .setNegativeButtonText("İptal")
                                .setAllowedAuthenticators(androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG)
                                .build(),
                            BiometricPrompt.CryptoObject(cipher),
                        )
                    }
                }
            }
            item {
                ToggleSetting(
                    "Ekran görüntülerini engelle",
                    "Son uygulamalar listesinde de içeriği gizler.",
                    prefs.screenProtection,
                    info = infoFor("screen_protection"),
                    icon = PassIcons.ScreenLockPortrait,
                ) { prefs.updateScreenProtection(it) }
            }
            item {
                ChoiceSetting(
                    "Panoyu şu süre sonra temizle",
                    info = infoFor("clipboard_seconds"),
                    options = listOf(15 to "15 sn", 30 to "30 sn", 60 to "1 dk", 120 to "2 dk", 300 to "5 dk"),
                    selected = prefs.clipboardSeconds,
                    icon = PassIcons.ContentPaste,
                    detail = choiceDetail("clipboard_seconds"),
                ) { prefs.updateClipboard(it) }
            }
            item {
                ToggleSetting("Ekran kapandığında kilitle", null, prefs.lockScreenOff.value, info = infoFor("lock_screen_off"), icon = PassIcons.ScreenLockPortrait) { prefs.lockScreenOff.set(it) }
            }
        }
        SettingsGroup("Ana şifre", modifier = Modifier.helpAnchor("group:security.master")) {
            item {
                NavRow("Değiştir", "Eski yedekler eski şifreyle açılmaya devam eder", icon = PassIcons.Password, info = Help.info("action.change_password")) { sheet = "change" }
            }
            item {
                NavRow("Değiştir ve anahtarı yenile", "Yeni bir kasa anahtarı oluşturulur, böylece dosyanın eski kopyaları yeni değişiklikleri takip edemez", icon = PassIcons.LockReset, info = Help.info("action.rekey")) { sheet = "rekey" }
            }
        }
        SettingsGroup("Kilit açma yöntemleri", info = Help.info("group.security.methods"), modifier = Modifier.helpAnchor("group:security.methods")) {
            slots.forEach { slot ->
                item {
                    NavRow(slot.label.ifEmpty { "Şifre ${slot.index + 1}" }, icon = PassIcons.Key) { sheet = "slot:${slot.index}" }
                }
            }
            item {
                NavRow("Şifre ekle", icon = PassIcons.Add, info = Help.info("action.add_password")) { sheet = "add" }
            }
            item {
                NavRow("Anahtar dosyası ekle", "Hem şifre hem de dosya gerekecektir", icon = PassIcons.FileOpen, info = Help.info("action.add_key_file")) { keyFile.launch(arrayOf("*/*")) }
            }
            item {
                NavRow("Güvenlik anahtarı ekle", "USB veya NFC ile YubiKey ya da başka bir FIDO2 anahtarı", icon = PassIcons.SecurityKey, info = Help.info("action.add_security_key")) { shell.nav.navigate("settings/hardware") }
            }
        }
        SettingsGroup("Zorlama", modifier = Modifier.helpAnchor("group:security.duress")) {
            item {
                NavRow("Silme şifresi", "Bu cihazdaki kasayı siler. Yanlış şifre gibi görünür.", icon = PassIcons.Dangerous, info = Help.info("action.wipe_password")) { sheet = "duress:wipe" }
            }
            item {
                NavRow("Kilitleme şifresi", "Bir saat boyunca tüm denemeleri reddeder.", icon = PassIcons.Lock, info = Help.info("action.lockout_password")) { sheet = "duress:lock" }
            }
            item {
                NavRow("Sahte kasa", "Kendi şifresi olan ayrı bir kasa.", icon = PassIcons.Layers, info = Help.info("action.decoy_vault")) { sheet = "decoy" }
            }
        }
        SettingsGroup("Otomatik doldurma ve panik", info = Help.info("group.security.autofill")) {
            item {
                ToggleSetting("Satır içi öneriler", "Kayıtlı girişleri Gboard veya WM Keyboard gibi destekleyen klavyelerin öneri satırında göster.", prefs.autofillInline.value, info = infoFor("autofill_inline"), icon = PassIcons.Keyboard) { prefs.autofillInline.set(it) }
            }
            item {
                ToggleSetting("Şifreleri kaydetmeyi öner", "Yeni veya değiştirilmiş bir şifreyle giriş yaptıktan sonra sor.", prefs.autofillSave.value, info = infoFor("autofill_save"), icon = PassIcons.Key) { prefs.autofillSave.set(it) }
            }
            item {
                ToggleSetting(
                    "WM Keyboard doldursun",
                    "WM Pass aracı girişlerinizi listeleyip yazabilir ve bulunduğunuz uygulamadan çıkmadan kasayı parmak izi veya ana şifreyle açabilir. Yazılan şifre klavyeden geçer. WM Keyboard kuruluysa varsayılan olarak açıktır.",
                    prefs.keyboardAccess.value,
                    info = infoFor("keyboard_access"),
                    icon = PassIcons.Keyboard,
                ) { prefs.keyboardAccess.set(it) }
            }
            item {
                ToggleSetting(
                    "WM Translate doldursun",
                    "WM Translate API anahtarı öğelerinizi listeleyip doldurabilir veya yazdığınız bir anahtarı kaydedebilir. Başka türde öğe göremez. Siz açana kadar kapalıdır.",
                    prefs.translateAccess.value,
                    info = infoFor("translate_access"),
                    icon = PassIcons.Key,
                ) { prefs.translateAccess.set(it) }
            }
            item {
                ToggleSetting(
                    "Widget'larda göster",
                    "Kasa açıkken ana ekrandaki Kodlar ve Favoriler widget'ları kodları ve favori adlarını gösterir. Kilitliyken hiçbir şey göstermez.",
                    prefs.widgetAccess.value,
                    info = infoFor("widget_access"),
                    icon = PassIcons.Widgets,
                ) {
                    prefs.widgetAccess.set(it)
                    com.wasimaster.wmpass.system.widgets.WidgetFeed.redraw(context)
                }
            }
            if (com.wasimaster.wmpass.BuildConfig.WATCH) {
                item {
                    ToggleSetting(
                        "Saatimde göster",
                        "Kasa burada açıkken eşleşmiş saatiniz tek kullanımlık kodları ve favorileri gösterebilir. Saat hiçbir şey saklamaz. WM Pass'li bir saat istediğinde açılır.",
                        prefs.wearAccess.value,
                        info = infoFor("wear_access"),
                        icon = PassIcons.Key,
                    ) { prefs.wearAccess.set(it) }
                }
            }
            item {
                NavRow("Otomatik doldurma hizmeti", "WM Pass'i bu cihazın otomatik doldurma hizmeti olarak ayarla", icon = PassIcons.TextFields, info = Help.info("action.autofill_service")) {
                    runCatching {
                        context.startActivity(
                            android.content.Intent(android.provider.Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE)
                                .setData(android.net.Uri.parse("package:${context.packageName}")),
                        )
                    }
                }
            }
            browsers.forEach { browser ->
                item {
                    NavRow(
                        browser.label,
                        if (browser.usesAutofill) {
                            "Otomatik doldurma hizmetinizi kullanıyor"
                        } else {
                            "Kendi şifre yöneticisinden dolduruyor. Açın ve Başka bir hizmet kullanarak otomatik doldur'u etkinleştirin"
                        },
                        icon = PassIcons.Language,
                        info = Help.info("action.browser_autofill"),
                    ) { com.wasimaster.wmpass.system.BrowserAutofill.openSetting(context, browser.pkg) }
                }
            }
            item {
                ChoiceSetting(
                    "Bir panik uygulaması sinyal verdiğinde",
                    info = infoFor("panic_action"),
                    subtitle = when (prefs.panicAction) {
                        "wipe" -> "Yalnızca aşağıdaki uygulamalar için bu telefondaki kasayı siler."
                        "lock" -> "Kilitler ve bir saat boyunca şifreleri reddeder."
                        else -> "Panik sinyalleri yok sayılır."
                    },
                    options = listOf("none" to "Yok", "lock" to "Kilitle", "wipe" to "Sil"),
                    selected = prefs.panicAction,
                    icon = PassIcons.Dangerous,
                    detail = choiceDetail("panic_action"),
                ) { action ->
                    if (action == "wipe" && prefs.panicApps.isEmpty()) sheet = "panic:wipe" else prefs.updatePanic(action)
                }
            }
            if (prefs.panicAction != "none") {
                item {
                    val names = prefs.panicApps.map { pkg -> com.wasimaster.wmpass.system.PanicActivity.KNOWN[pkg] ?: com.wasimaster.wmpass.system.Trust.labelOf(context, pkg) }
                    NavRow(
                        "Panik uygulamaları",
                        when {
                            names.isNotEmpty() -> names.joinToString(", ")
                            prefs.panicAction == "lock" -> "Herhangi bir uygulama kilit isteyebilir. Yalnızca seçili uygulamaları dinlemek için uygulama seçin."
                            else -> "Seçilen yok"
                        },
                        icon = PassIcons.Smartphone,
                        info = infoFor("panic_app"),
                    ) { sheet = "panic" }
                }
            }
        }
        SettingsGroup("Acil durum erişimi", modifier = Modifier.helpAnchor("group:security.emergency")) {
            item {
                NavRow("Acil durum kiti", "Anahtarınızı güvendiğiniz kişiler arasında bölün", icon = PassIcons.FamilyRestroom, info = Help.info("action.emergency_kit")) { sheet = "kit" }
            }
        }
        if (!com.wasimaster.wmpass.BuildConfig.OFFLINE) {
            SettingsGroup("Ağ", modifier = Modifier.helpAnchor("group:security.network")) {
                item {
                    ToggleSetting(
                        "Ağ özelliklerine izin ver",
                        "İhlal kontrolleri, takma adlar, senkronizasyon sunucuları ve hesaplar. Kapalıyken hiçbir veri bu telefondan dışarı çıkmaz.",
                        prefs.networkAllowed,
                        info = infoFor("network_allowed"),
                        icon = PassIcons.Language,
                    ) { prefs.updateNetworkAllowed(it) }
                }
            }
        }
    }
    val current = sheet
    when {
        current == "change" -> ChangePasswordSheet(rekey = false) { sheet = null }
        current == "rekey" -> ChangePasswordSheet(rekey = true) { sheet = null }
        current == "add" -> AddPasswordSheet("Şifre ekle", "Aynı kasayı açar.", "open") { sheet = null; refresh++ }
        current == "keyfile" -> AddPasswordSheet("Anahtar dosyası için şifre", "Kasayı açmak için bu şifre ve dosya birlikte gerekecektir.", "open", keyFile = true) { sheet = null; refresh++ }
        current == "duress:wipe" -> AddPasswordSheet(
            "Silme şifresi",
            "Bunu girmek bu cihazdaki kasayı siler. Flaş bellekte izler kalabilir ve yedekler ile senkronize kopyalar etkilenmez.",
            "wipe",
        ) { sheet = null; refresh++ }
        current == "duress:lock" -> AddPasswordSheet("Kilitleme şifresi", "Bir saat boyunca tüm denemeleri reddeder.", "lock") { sheet = null; refresh++ }
        current == "decoy" -> DecoySheet { sheet = null }
        current == "kit" -> KitSheet { sheet = null }
        current == "panic" || current == "panic:wipe" -> PanicAppsSheet(wiping = current == "panic:wipe" || prefs.panicAction == "wipe", onDismiss = { sheet = null }) { apps ->
            prefs.updatePanic(if (current == "panic:wipe") "wipe" else prefs.panicAction, apps)
            sheet = null
        }
        current?.startsWith("slot:") == true -> {
            val index = current.removePrefix("slot:").toInt()
            ConfirmSheet(
                "Bu giriş yöntemi kaldırılsın mı?",
                "Artık kasayı açmayacak. Dosya en az bir giriş yöntemini korur.",
                "Kaldır",
                onDismiss = { sheet = null },
            ) {
                shell.launch {
                    runCatching { Pass.change("slot.remove") { put("index", index) } }
                    refresh++
                }
            }
        }
    }
}

private var pendingKeyFile: ByteArray? = null

@Composable
private fun ChangePasswordSheet(rekey: Boolean, onDismiss: () -> Unit) {
    val colors = palette
    val shell = LocalShell.current
    val old = rememberTextFieldState()
    val new = rememberTextFieldState()
    var error by remember { mutableStateOf<String?>(null) }
    var wrongCurrent by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    PassSheet(onDismiss, if (rekey) "Değiştir ve anahtarı yenile" else "Şifrenizi değiştirin") {
        Text(
            if (rekey) {
                "Kasa yeni bir anahtar alır ve yeniden şifrelenir. Diğer tüm giriş yöntemleri siz yeniden ekleyene kadar çalışmaz."
            } else {
                "Kasa anahtarı aynı kalır, böylece daha önce alınan bir yedek eski şifreyle açılmaya devam eder."
            },
            color = colors.textMid,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(14.dp))
        PasswordPill(old, "Mevcut şifre", error = wrongCurrent)
        if (wrongCurrent) {
            Spacer(Modifier.height(4.dp))
            Text("Bu mevcut şifre değil.", color = colors.danger, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(10.dp))
        PasswordPill(new, "Yeni şifre")
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = colors.danger, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton(if (busy) "İşleniyor…" else "Değiştir", Modifier.fillMaxWidth(), enabled = !busy && old.text.isNotEmpty() && new.text.isNotEmpty()) {
            busy = true
            error = null
            wrongCurrent = false
            shell.launch {
                val current = old.text.toString().toByteArray()
                val next = new.text.toString().toByteArray()
                try {
                    if (!Pass.verify(current)) {
                        wrongCurrent = true
                        shell.haptics.reject()
                    } else if (rekey) {
                        Pass.rekey(next)
                        shell.haptics.confirm()
                        onDismiss()
                    } else {
                        val slot = Pass.slots().firstOrNull()?.index ?: 0
                        Pass.change("vault.change_password", secret = next) { put("index", slot) }
                        shell.haptics.confirm()
                        onDismiss()
                    }
                } catch (failure: NativeFailure) {
                    error = failure.message
                } finally {
                    current.fill(0)
                    next.fill(0)
                    busy = false
                }
            }
        }
    }
}

@Composable
private fun AddPasswordSheet(title: String, body: String, action: String, keyFile: Boolean = false, onDismiss: () -> Unit) {
    val colors = palette
    val shell = LocalShell.current
    val field = rememberTextFieldState()
    val label = rememberTextFieldState()
    var error by remember { mutableStateOf<String?>(null) }
    PassSheet(onDismiss, title) {
        Text(body, color = colors.textMid, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(14.dp))
        SheetField(label, "Yalnızca sizin göreceğiniz bir ad")
        Spacer(Modifier.height(10.dp))
        PasswordPill(field, "Şifre")
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = colors.danger, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton("Ekle", Modifier.fillMaxWidth(), enabled = field.text.isNotEmpty()) {
            shell.launch {
                val secret = field.text.toString().toByteArray()
                val file = if (keyFile) pendingKeyFile else null
                try {
                    Pass.change("slot.add", secret = secret, blobs = listOfNotNull(file)) {
                        put("label", label.text.toString())
                        put("action", action)
                        if (file != null) put("factor", buildJsonObject { put("kind", "key_file") })
                    }
                    shell.haptics.confirm()
                    onDismiss()
                } catch (failure: NativeFailure) {
                    error = failure.message
                    shell.haptics.reject()
                } finally {
                    secret.fill(0)
                    file?.fill(0)
                    pendingKeyFile = null
                }
            }
        }
    }
}

@Composable
private fun DecoySheet(onDismiss: () -> Unit) {
    val colors = palette
    val shell = LocalShell.current
    val field = rememberTextFieldState()
    val name = rememberTextFieldState("Kişisel")
    PassSheet(onDismiss, "Sahte kasa") {
        Text(
            "Kendi şifresiyle açılan ikinci bir kasa. Giriş ekranı her iki durumda da aynı görünür ve dosyada bunun varlığına dair hiçbir iz bulunmaz. Baskı altında hızlı bir bakışa karşı korur; ancak adli bilişim incelemelerine veya dosyalarınızın eski bir kopyasına sahip olanlara karşı koruma sağlamaz.",
            color = colors.textMid,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(14.dp))
        SheetField(name, "Adı")
        Spacer(Modifier.height(10.dp))
        PasswordPill(field, "Şifresi")
        Spacer(Modifier.height(16.dp))
        PrimaryButton("Oluştur", Modifier.fillMaxWidth(), enabled = field.text.isNotEmpty()) {
            shell.launch {
                val secret = field.text.toString().toByteArray()
                Pass.createHidden(name.text.toString().ifBlank { "Kişisel" }, secret)
                secret.fill(0)
                shell.haptics.confirm()
                onDismiss()
            }
        }
    }
}

@Composable
private fun KitSheet(onDismiss: () -> Unit) {
    val colors = palette
    val shell = LocalShell.current
    var total by remember { mutableStateOf(3) }
    var threshold by remember { mutableStateOf(2) }
    var shares by remember { mutableStateOf<List<String>?>(null) }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        val list = shares
        if (uri != null && list != null) {
            val context = shell.nav.context
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(
                    buildString {
                        append("WM Pass acil durum kiti\n\nHer kişiye bir pay verin. Bunlardan herhangi $threshold tanesi, kasa dosyasının bir kopyasıyla birlikte kasayı açabilir. Bunu hemen yapabilirler: bekleme süresi aranızdaki bir sözdür, yazılımın zorlayabileceği bir şey değildir.\n\n")
                        list.forEachIndexed { index, share -> append("Pay ${index + 1}\n$share\n\n") }
                    }.toByteArray(),
                )
            }
        }
    }
    PassSheet(onDismiss, "Acil durum kiti") {
        Text(
            "Anahtarınız paylara bölünür. $total kişiden herhangi $threshold tanesi kasayı birlikte açabilir; daha azı hiçbir şey öğrenemez. Bunu hemen yapabilirler: bekleme süresi aranızdaki bir sözdür, yazılımın zorlayabileceği bir şey değildir.",
            color = colors.textMid,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(14.dp))
        val list = shares
        if (list == null) {
            ChoiceSetting("Kişi sayısı", options = (2..7).map { it to it.toString() }, selected = total) {
                total = it
                threshold = threshold.coerceAtMost(it)
            }
            ChoiceSetting("Birlikte gereken", options = (2..total).map { it to it.toString() }, selected = threshold) { threshold = it }
            Spacer(Modifier.height(12.dp))
            PrimaryButton("Payları oluştur", Modifier.fillMaxWidth()) {
                shell.launch {
                    val reply = Pass.change("emergency.kit") {
                        put("threshold", threshold)
                        put("total", total)
                    }
                    shares = reply.secret?.consumeText()?.split('\n')
                }
            }
        } else {
            Text("Bu dosyayı kaydedin, yazdırın ve herkes payını aldıktan sonra dosyayı silin.", color = colors.text, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            PrimaryButton("Kiti kaydet", Modifier.fillMaxWidth(), icon = PassIcons.Download) { save.launch("wm-pass-acil-durum-kiti.txt") }
        }
    }
}

// ---- görünüm ----

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LookScreen() {
    val shell = LocalShell.current
    val prefs = shell.prefs
    val colors = palette
    WmScreen("Stil ve tema", route = "settings/look", onBack = back()) {
        SettingsGroup("Arayüz") {
            item {
                ChoiceSetting(
                    "Stil",
                    subtitle = if (prefs.uiStyle == "glass") "Bulanıklık, parlama ve daha geniş animasyonlar." else "Sade yüzeyler ve alışılmış Android düzeni.",
                    info = infoFor("ui_style"),
                    options = listOf("standard" to "Standart", "glass" to "Cam"),
                    selected = prefs.uiStyle,
                    icon = PassIcons.Layers,
                    detail = choiceDetail("ui_style"),
                ) { prefs.updateUiStyle(it) }
            }
            item {
                NavRow("Tema", "Dracula, Catppuccin, Nord, Solarized ve daha fazlası ya da kendinizinki", icon = PassIcons.Palette, info = Help.info("action.theme_choose")) { shell.nav.navigate("settings/themes") }
            }
            item {
                ChoiceSetting(
                    "Karanlık mod",
                    info = infoFor("look"),
                    options = listOf(Look.SYSTEM to "Sistem", Look.LIGHT to "Açık", Look.DARK to "Karanlık", Look.OBSIDIAN to "Siyah"),
                    selected = prefs.look,
                    icon = PassIcons.Contrast,
                    detail = { look: Look -> Help.effectDetail("look", look.name)?.let { com.wasimaster.wmsuite.settings.ChoiceDetail(description = it) } },
                ) { prefs.updateLook(it) }
            }
            if (prefs.uiStyle == "glass") item {
                FlowRow(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Accent.entries.forEach { accent ->
                        Box(
                            Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(accent.from, accent.to)))
                                .then(if (accent == prefs.accent) Modifier.border(3.dp, colors.text, CircleShape) else Modifier)
                                .clickable(onClickLabel = accent.label) {
                                    shell.haptics.tick()
                                    prefs.updateAccent(accent)
                                },
                        )
                    }
                }
            }
        }
        SettingsGroup("Hareket ve dokunma") {
            item {
                ToggleSetting("Animasyonlar", "Daha kısa geçişler için kapatın.", prefs.richMotion.value, info = infoFor("rich_motion"), icon = PassIcons.Animation) { prefs.updateRichMotion(it) }
            }
            item {
                ToggleSetting("Titreşim", "Bir şey olduğunda küçük bir dokunuş.", prefs.haptics.value, info = infoFor("haptics"), icon = PassIcons.Vibration) { prefs.haptics.set(it) }
            }
        }
    }
}

// ---- listeler ----

@Composable
private fun EntryLine(entry: Summary, onClick: () -> Unit) {
    val colors = palette
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SiteTile(entry.title, entry.site, entry.kind, size = 42.dp, label = entry.color, icon = entry.icon, app = entry.app)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.title, color = colors.text, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), maxLines = 1)
            if (entry.subtitle.isNotEmpty()) Text(entry.subtitle, color = colors.textMid, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
        }
    }
}

@Composable
private fun TrashScreen() {
    val shell = LocalShell.current
    val colors = palette
    val revision by Pass.revision.collectAsStateWithLifecycle()
    var items by remember { mutableStateOf<List<Summary>>(emptyList()) }
    var days by remember { mutableStateOf(30) }
    var confirm by remember { mutableStateOf(false) }
    LaunchedEffect(revision) {
        items = runCatching { Pass.trashed() }.getOrDefault(emptyList())
        days = runCatching { Pass.info().trashDays }.getOrDefault(30)
    }
    WmScreen("Çöp Kutusu", route = "settings/trash", onBack = back()) {
        SettingsGroup {
            item {
                ChoiceSetting(
                    "Silinen öğeleri şu kadar sakla",
                    info = Help.info("action.trash_keep"),
                    options = (listOf(7, 30, 90, 365) + days).distinct().sorted().map { it to "$it gün" },
                    selected = days,
                    icon = PassIcons.Timer,
                ) { value ->
                    days = value
                    shell.launch { Pass.change("vault.prefs") { put("trash_days", value) } }
                }
            }
        }
        if (items.isEmpty()) {
            Text("Çöp kutusunda hiçbir şey yok.", color = colors.textMid, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(24.dp))
        } else {
            SettingsGroup {
                items.forEach { entry ->
                    item {
                        EntryLine(entry) { shell.open(entry.id) }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            QuietButton("Çöp kutusunu boşalt", Modifier.fillMaxWidth().padding(horizontal = 16.dp), PassIcons.Delete, colors.danger) { confirm = true }
        }
    }
    if (confirm) {
        ConfirmSheet("Çöp kutusu boşaltılsın mı?", "Bu ${items.size} öğe ve ekleri kalıcı olarak silinecektir.", "Kalıcı olarak sil", onDismiss = { confirm = false }) {
            shell.launch {
                Pass.change("entries.bulk") {
                    put("op", "purge")
                    put("ids", kotlinx.serialization.json.buildJsonArray { items.forEach { add(kotlinx.serialization.json.JsonPrimitive(it.id)) } })
                }
            }
        }
    }
}

@Composable
private fun ShelfScreen() {
    val shell = LocalShell.current
    val colors = palette
    val revision by Pass.revision.collectAsStateWithLifecycle()
    val field = rememberTextFieldState()
    var open by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(false) }
    var items by remember { mutableStateOf<List<Summary>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(revision, open) {
        open = runCatching { Pass.info().shelfOpen }.getOrDefault(false)
        if (open) items = runCatching { Pass.search("hidden") }.getOrDefault(emptyList())
    }
    fun leave() {
        if (open) shell.launch { runCatching { Pass.change("shelf.close") } }
        field.clearText()
        shell.nav.popBackStack()
    }
    androidx.activity.compose.BackHandler { leave() }
    WmScreen("Gizli raf", route = "settings/shelf", onBack = { leave() }) {
        com.wasimaster.wmpass.ui.help.Hint(shell.prefs, "shelf", "screen.shelf", Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        if (!open) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    "Raftaki kayıtlar, siz şifrenizle açana kadar tüm listelerden, aramalardan ve otomatik doldurmadan gizli kalır. Bu sayfadan çıktığınızda veya kasa kilitlendiğinde tekrar kapanır.",
                    color = colors.textMid,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                Spacer(Modifier.height(16.dp))
                PasswordPill(field, "Ana şifre")
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = colors.danger, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(12.dp))
                androidx.compose.animation.AnimatedVisibility(checking) {
                    androidx.compose.material3.LinearProgressIndicator(
                        color = colors.primary,
                        trackColor = colors.surface3,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(androidx.compose.foundation.shape.CircleShape),
                    )
                }
                PrimaryButton(if (checking) "Şifre kontrol ediliyor…" else "Rafı aç", Modifier.fillMaxWidth(), enabled = field.text.isNotEmpty() && !checking) {
                    checking = true
                    error = null
                    shell.launch {
                        val secret = field.text.toString().toByteArray()
                        try {
                            Pass.change("shelf.open", secret = secret)
                            field.clearText()
                            open = true
                            shell.haptics.confirm()
                        } catch (failure: NativeFailure) {
                            error = failure.message
                            shell.haptics.reject()
                        } finally {
                            secret.fill(0)
                            checking = false
                        }
                    }
                }
            }
        } else {
            if (items.isEmpty()) {
                Text("Raf boş.", color = colors.textMid, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(24.dp))
            } else {
                SettingsGroup {
                    items.forEach { entry ->
                        item {
                            EntryLine(entry) { shell.open(entry.id) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            QuietButton("Rafı kapat", Modifier.fillMaxWidth().padding(horizontal = 16.dp), PassIcons.VisibilityLock) {
                shell.launch {
                    Pass.change("shelf.close")
                    open = false
                }
            }
        }
    }
}

@Composable
private fun FoldersScreen() {
    val shell = LocalShell.current
    val colors = palette
    val folders by Pass.folders.collectAsStateWithLifecycle()
    val entries by Pass.entries.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<String?>(null) }
    var adding by remember { mutableStateOf(false) }
    WmScreen("Klasörler", route = "settings/folders", onBack = back()) {
        SettingsGroup {
            folders.forEach { folder ->
                val count = entries.count { it.folder == folder.id }
                item {
                    NavRow(folder.name, value = count.toString(), icon = PassIcons.Folder) { editing = folder.id }
                }
            }
            item {
                NavRow("Yeni klasör", icon = PassIcons.Add, info = Help.info("action.new_folder")) { adding = true }
            }
        }
    }
    if (adding) {
        NameSheet("Yeni klasör", "", onDismiss = { adding = false }) { name ->
            shell.launch { Pass.change("folder.add") { put("name", name) } }
        }
    }
    val folder = folders.firstOrNull { it.id == editing }
    if (folder != null) {
        PassSheet({ editing = null }, folder.name) {
            val name = rememberTextFieldState(folder.name)
            SheetField(name, "Ad")
            Spacer(Modifier.height(14.dp))
            PrimaryButton("Yeniden adlandır", Modifier.fillMaxWidth(), enabled = name.text.isNotBlank()) {
                shell.launch {
                    Pass.change("folder.rename") {
                        put("id", folder.id)
                        put("name", name.text.toString().trim())
                    }
                    editing = null
                }
            }
            Spacer(Modifier.height(10.dp))
            QuietButton("Klasörü kaldır", Modifier.fillMaxWidth(), PassIcons.Delete, colors.danger) {
                shell.launch {
                    Pass.change("folder.remove") { put("id", folder.id) }
                    editing = null
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("İçindekiler kasada, klasörsüz olarak kalır.", color = colors.textMid, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 6.dp))
        }
    }
}

@Composable
fun NameSheet(title: String, initial: String, onDismiss: () -> Unit, onDone: (String) -> Unit) {
    val name = remember { TextFieldState(initial) }
    PassSheet(onDismiss, title) {
        SheetField(name, "Ad")
        Spacer(Modifier.height(14.dp))
        PrimaryButton("Tamam", Modifier.fillMaxWidth(), enabled = name.text.isNotBlank()) {
            onDone(name.text.toString().trim())
            onDismiss()
        }
    }
}

// ---- içe ve dışa aktarma ----

private val ImportFormats = "1Password, Apple Passwords, Avast, Avira, Bitwarden, Buttercup, Chrome ve diğer Chromium tarayıcıları, Dashlane, Enpass, Firefox, Kaspersky, KeePass ve KeePassXC, Keeper, LastPass, mSecure, NordPass, Password Safe, Proton Pass, Psono, RoboForm, SafeInCloud, Sticky Password ve Zoho Vault. Doğrulayıcılar: Aegis, 2FAS, andOTP, Authenticator Pro, Bitwarden Authenticator, Ente, FreeOTP+, LastPass Authenticator, Proton Authenticator ve Raivo dosyaları ile taranan veya ekran görüntüsünden alınan Google Authenticator dışa aktarım kodları."

private class ExportGuide(val page: String, val name: String, val brand: String? = null)

private const val ExportGuides = "https://wmpass.pages.dev/guides/import/"

private val ExportGuideList = listOf(
    ExportGuide("1password", "1Password", "1password"),
    ExportGuide("apple-passwords", "Apple Passwords", "apple"),
    ExportGuide("avast-passwords", "Avast Passwords", "avast"),
    ExportGuide("avira-password-manager", "Avira Password Manager", "avira"),
    ExportGuide("bitwarden", "Bitwarden", "bitwarden"),
    ExportGuide("brave", "Brave", "brave"),
    ExportGuide("buttercup", "Buttercup"),
    ExportGuide("dashlane", "Dashlane", "dashlane"),
    ExportGuide("enpass", "Enpass", "enpass"),
    ExportGuide("firefox", "Firefox", "firefox"),
    ExportGuide("chrome", "Google Password Manager", "googlechrome"),
    ExportGuide("kaspersky-password-manager", "Kaspersky Password Manager", "kaspersky"),
    ExportGuide("keepass", "KeePass ve KeePassXC", "keepassxc"),
    ExportGuide("keepass2android", "Keepass2Android"),
    ExportGuide("keepassdx", "KeePassDX"),
    ExportGuide("keeper", "Keeper", "keeper"),
    ExportGuide("lastpass", "LastPass", "lastpass"),
    ExportGuide("microsoft-edge", "Microsoft Edge"),
    ExportGuide("msecure", "mSecure"),
    ExportGuide("nordpass", "NordPass"),
    ExportGuide("opera", "Opera", "opera"),
    ExportGuide("password-safe", "Password Safe"),
    ExportGuide("proton-pass", "Proton Pass", "proton"),
    ExportGuide("psono", "Psono"),
    ExportGuide("roboform", "RoboForm"),
    ExportGuide("safeincloud", "SafeInCloud"),
    ExportGuide("sticky-password", "Sticky Password"),
    ExportGuide("zoho-vault", "Zoho Vault", "zoho"),
    ExportGuide("google-authenticator", "Google Authenticator", "googleauthenticator"),
    ExportGuide("2fas", "2FAS", "2fas"),
    ExportGuide("aegis", "Aegis", "aegisauthenticator"),
    ExportGuide("andotp", "andOTP"),
    ExportGuide("authenticator-pro", "Authenticator Pro"),
    ExportGuide("bitwarden-authenticator", "Bitwarden Authenticator", "bitwarden"),
    ExportGuide("ente-auth", "Ente Auth", "ente"),
    ExportGuide("freeotp-plus", "FreeOTP+"),
    ExportGuide("lastpass-authenticator", "LastPass Authenticator", "lastpass"),
    ExportGuide("proton-authenticator", "Proton Authenticator", "proton"),
    ExportGuide("raivo", "Raivo"),
)

@Composable
private fun ExportGuideSheet(onDismiss: () -> Unit) {
    val colors = palette
    var reading by remember { mutableStateOf<ExportGuide?>(null) }
    reading?.let { guide ->
        GuidePageSheet("${guide.page}.mdx", ExportGuides + guide.page + "/") { reading = null }
        return
    }
    PassSheet(onDismiss, "Eski uygulamanızdan dışa aktarın") {
        Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
            ExportGuideList.forEach { guide ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { reading = guide }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SiteTile(guide.name, null, "login", size = 36.dp, icon = guide.brand?.let { "brand:$it" })
                    Spacer(Modifier.width(14.dp))
                    Text(guide.name, color = colors.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Icon(PassIcons.ChevronRight, null, tint = colors.textLow, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ImportScreen() {
    val shell = LocalShell.current
    val colors = palette
    val context = LocalContext.current
    var preview by remember { mutableStateOf<ImportPreview?>(null) }
    val child by Pass.child.collectAsStateWithLifecycle()
    val state by Pass.state.collectAsStateWithLifecycle()
    var nested by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var enteredFor by remember { mutableStateOf<String?>(null) }
    var home by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        if (child != null) return@LaunchedEffect
        home = (state as? com.wasimaster.wmpass.core.LockState.Unlocked)?.name.orEmpty()
        nested = runCatching {
            (Pass.plainCall("linked.list").json as kotlinx.serialization.json.JsonArray)
                .map { it as kotlinx.serialization.json.JsonObject }
                .filter { it["shared"]?.jsonPrimitive?.content != "true" }
                .map { it["file"]!!.jsonPrimitive.content to it["name"]!!.jsonPrimitive.content }
        }.getOrDefault(emptyList())
    }
    DisposableEffect(Unit) {
        onDispose {
            if (enteredFor != null) shell.launch { Pass.leaveChild() }
        }
    }
    var bytes by remember { mutableStateOf<ByteArray?>(null) }
    var needsPassword by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<String?>(null) }
    val password = rememberTextFieldState()
    var keyFile by remember { mutableStateOf<ByteArray?>(null) }
    var keySlot by remember { mutableStateOf(0) }
    val activity = context as? androidx.fragment.app.FragmentActivity
    val isKeePass = bytes?.let { it.size > 4 && it[0] == 0x03.toByte() && it[1] == 0xd9.toByte() && it[2] == 0xa2.toByte() && it[3] == 0x9a.toByte() } == true
    suspend fun read() {
        val data = bytes ?: return
        val secret = password.text.toString().toByteArray()
        var answer: ByteArray? = null
        try {
            val host = activity
            if (keySlot != 0 && isKeePass && host != null) answer = com.wasimaster.wmpass.system.HardwareKeys.keepassAnswer(host, data, keySlot)
            val reply = Pass.plainCall("import.read", secret = secret, blobs = listOfNotNull(data, keyFile?.takeIf { isKeePass }, answer)) {
                put("response", answer != null)
            }
            preview = com.wasimaster.wmpass.core.Engine.json.decodeFromJsonElement(ImportPreview.serializer(), reply.json)
            needsPassword = false
            error = null
        } catch (failure: NativeFailure) {
            if (answer == null && keySlot != 0 && isKeePass) {
                error = failure.message
                return
            }
            needsPassword = failure.code == "needs_password" || failure.code == "wrong_password" || failure.message.orEmpty().contains("password", ignoreCase = true)
            error = if (needsPassword && password.text.isEmpty() && keyFile == null && keySlot == 0) null else failure.message
        } finally {
            secret.fill(0)
            answer?.fill(0)
        }
    }
    var codes by remember { mutableStateOf(emptyList<String>()) }
    suspend fun takeCodes(found: List<String>) {
        val links = found.filter { it.startsWith("otpauth") }
        if (links.isEmpty()) {
            error = if (found.isEmpty()) "Bu resimde QR kodu bulunamadı." else "Bu kod bir doğrulayıcı uygulamasından dışa aktarılmamış."
            return
        }
        codes = (codes + links).distinct()
        bytes?.fill(0)
        bytes = codes.joinToString("\n").toByteArray()
        preview = null
        result = null
        read()
    }
    fun scanCode() {
        error = null
        shell.scanTarget = { text -> shell.launch { takeCodes(listOf(text)) } }
    }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            shell.launch {
                error = null
                if (context.contentResolver.getType(uri)?.startsWith("image/") == true) {
                    takeCodes(com.wasimaster.wmpass.ui.vault.qrCodesIn(context, uri))
                    return@launch
                }
                codes = emptyList()
                bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                preview = null
                result = null
                password.clearText()
                keyFile?.fill(0)
                keyFile = null
                keySlot = 0
                read()
            }
        }
    }
    val pickKeyFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            keyFile?.fill(0)
            keyFile = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            error = null
        }
    }
    var savedWifi by remember { mutableStateOf(false) }
    if (savedWifi) {
        com.wasimaster.wmpass.ui.vault.SavedWifiSheet(
            { savedWifi = false },
            onAdd = { network, existing ->
                val id = existing ?: Pass.change("entry.create") {
                    put("kind", "wifi")
                    put("title", network.ssid)
                    put(
                        "fields",
                        kotlinx.serialization.json.buildJsonObject {
                            put("ssid", network.ssid)
                            put("security", network.security)
                            put("hidden_ssid", network.hidden)
                        },
                    )
                }.obj["id"]!!.jsonPrimitive.content
                if (network.password.isNotEmpty()) {
                    val bytes = network.password.toByteArray()
                    Pass.change("entry.set_secret", secret = bytes) {
                        put("id", id)
                        put("field", "password")
                    }
                    bytes.fill(0)
                }
            },
            onFinished = { done ->
                shell.haptics.confirm()
                result = listOfNotNull(
                    done.added.takeIf { it > 0 }?.let { if (it == 1) "1 Wi-Fi ağı eklendi." else "$it Wi-Fi ağı eklendi." },
                    done.updated.takeIf { it > 0 }?.let { if (it == 1) "1 güncellendi." else "$it güncellendi." },
                    done.failed.takeIf { it > 0 }?.let { if (it == 1) "1 kaydedilemedi." else "$it kaydedilemedi." },
                ).joinToString(" ").ifEmpty { null }
            },
        )
    }
    var guides by remember { mutableStateOf(false) }
    if (guides) ExportGuideSheet { guides = false }
    var intoError by remember { mutableStateOf<String?>(null) }
    suspend fun importInto(file: String?) {
        if (file == enteredFor) return
        if (preview != null) Pass.plainCall("import.cancel")
        preview = null
        error = null
        intoError = null
        try {
            if (enteredFor != null) {
                Pass.leaveChild()
                enteredFor = null
            }
            if (file != null) {
                val sealed = Pass.linkedFile(file).readBytes()
                val reply = Pass.plainCall("linked.open", blobs = listOf(sealed)) { put("file", file) }
                Pass.enterChild(file, reply) { bytes -> Pass.writeLinked(file, bytes) }
                enteredFor = file
            }
            if (bytes != null) read()
        } catch (failure: Exception) {
            val name = if (file == null) home.ifEmpty { "Bu kasa" } else nested.firstOrNull { it.first == file }?.second ?: "O kasa"
            intoError = listOfNotNull("$name açılamadı.", failure.message).joinToString(" ")
        }
    }
    WmScreen("İçe aktar", route = "settings/import", onBack = back()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val shown = preview
            if (result == null && child == null || enteredFor != null) {
                if (nested.isNotEmpty()) {
                    Text("Şuraya içe aktar", color = colors.textMid, style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill(home.ifEmpty { "Bu kasa" }, enteredFor == null, icon = PassIcons.Lock) { shell.launch { importInto(null) } }
                        nested.forEach { (file, name) ->
                            Pill(name, enteredFor == file, icon = PassIcons.Layers) { shell.launch { importInto(file) } }
                        }
                    }
                    intoError?.let { Text(it, color = colors.danger, style = MaterialTheme.typography.bodyMedium) }
                }
            } else if (child != null && result == null) {
                Text("İçinde bulunduğunuz iç içe kasa olan ${child.orEmpty()} kasasına aktarılıyor.", color = colors.textMid, style = MaterialTheme.typography.bodyMedium)
            }
            when {
                result != null -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlyphTile(PassIcons.CheckCircleFilled, colors.primary, size = 44.dp)
                        Spacer(Modifier.width(14.dp))
                        Text(result!!, color = colors.text, style = MaterialTheme.typography.bodyLarge)
                    }
                    PrimaryButton("Tamam", Modifier.fillMaxWidth()) {
                        shell.launch {
                            if (enteredFor != null) Pass.leaveChild()
                            enteredFor = null
                            shell.nav.popBackStack()
                        }
                    }
                }
                shown != null -> {
                    Text("${shown.format} kaynağından ${shown.count} öğe", color = colors.text, style = MaterialTheme.typography.titleLarge)
                    Text(shown.titles.take(6).joinToString(", ") + if (shown.count > 6) " ve daha fazlası" else "", color = colors.textMid, style = MaterialTheme.typography.bodyMedium)
                    if (shown.skipped.isNotEmpty()) {
                        Text("${shown.skipped.size} öğe okunamadı: ${shown.skipped.take(3).joinToString(", ")}", color = colors.warn, style = MaterialTheme.typography.bodyMedium)
                    }
                    PrimaryButton("${shown.count} öğeyi içe aktar", Modifier.fillMaxWidth(), icon = PassIcons.Download) {
                        shell.launch {
                            val reply = Pass.change("import.apply")
                            val added = reply.obj["added"]?.jsonPrimitive?.content ?: "0"
                            val dupes = reply.obj["duplicates"]?.jsonPrimitive?.content ?: "0"
                            shell.haptics.confirm()
                            val into = nested.firstOrNull { it.first == enteredFor }?.second?.let { " ($it)" }.orEmpty()
                            result = "$added öğe eklendi$into. Zaten var olan $dupes öğe atlandı."
                            bytes?.fill(0)
                            bytes = null
                            codes = emptyList()
                        }
                    }
                    if (codes.isNotEmpty()) {
                        Text(
                            "${codes.size} kod okundu. Google uzun listeleri birkaç koda böler, bu yüzden içe aktarmadan önce her birini tarayın.",
                            color = colors.textMid,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        error?.let { Text(it, color = colors.danger, style = MaterialTheme.typography.bodyMedium) }
                        QuietButton("Sonraki kodu tara", Modifier.fillMaxWidth(), PassIcons.QrCodeScanner, colors.primary) { scanCode() }
                    }
                    QuietButton("Başka dosya seç", Modifier.fillMaxWidth()) {
                        shell.launch { Pass.plainCall("import.cancel") }
                        preview = null
                        codes = emptyList()
                        pick.launch(arrayOf("*/*"))
                    }
                }
                needsPassword -> {
                    Text(if (isKeePass) "Bu veritabanı kilitli" else "Bu dosya şifreli", color = colors.text, style = MaterialTheme.typography.titleLarge)
                    if (isKeePass) {
                        Text("Şifresini girin. Ayrıca bir anahtar dosyası veya güvenlik anahtarı kullanıyorsa onları da ekleyin. Yalnızca anahtar dosyası veya güvenlik anahtarıyla kilitlenen veritabanları şifre gerektirmez.", color = colors.textMid, style = MaterialTheme.typography.bodyMedium)
                    }
                    PasswordPill(password, if (keyFile != null || keySlot != 0) "Varsa şifre" else "Dosyanın şifresi")
                    error?.let { Text(it, color = colors.danger, style = MaterialTheme.typography.bodyMedium) }
                    PrimaryButton("Aç", Modifier.fillMaxWidth(), enabled = password.text.isNotEmpty() || keyFile != null || keySlot != 0) { shell.launch { read() } }
                    if (isKeePass) {
                        QuietButton(if (keyFile == null) "Anahtar dosyası ekle" else "Anahtar dosyası eklendi", Modifier.fillMaxWidth(), PassIcons.Key, colors.primary) { pickKeyFile.launch(arrayOf("*/*")) }
                        if (activity != null) com.wasimaster.wmpass.ui.parts.SecurityKeySlot(keySlot) { keySlot = it }
                    }
                }
                else -> {
                    Text("Her şeyi taşıyın", color = colors.text, style = MaterialTheme.typography.titleLarge)
                    Text(ImportFormats, color = colors.textMid, style = MaterialTheme.typography.bodyMedium)
                    error?.let { Text(it, color = colors.danger, style = MaterialTheme.typography.bodyMedium) }
                    PrimaryButton("Dosya seç", Modifier.fillMaxWidth(), icon = PassIcons.FileOpen) { pick.launch(arrayOf("*/*")) }
                    QuietButton("Google Authenticator kodunu tara", Modifier.fillMaxWidth(), PassIcons.QrCodeScanner, colors.primary) { scanCode() }
                    QuietButton("Bu telefonda kayıtlı Wi-Fi ağları", Modifier.fillMaxWidth(), PassIcons.Wifi, colors.primary) { savedWifi = true }
                    Text("Dışa aktarılan dosyayı daha sonra silin. Şifrelerinizi düz metin olarak içerir.", color = colors.textLow, style = MaterialTheme.typography.bodySmall)
                    QuietButton("Eski uygulamanızdan nasıl dışa aktarılır", Modifier.fillMaxWidth(), PassIcons.MenuBook) { guides = true }
                }
            }
        }
    }
}

@Composable
private fun ExportScreen() {
    val shell = LocalShell.current
    val context = LocalContext.current
    var format by remember { mutableStateOf<String?>(null) }
    var pendingName by remember { mutableStateOf("wm-pass") }
    val password = rememberTextFieldState()
    var askingPassword by remember { mutableStateOf(false) }
    var warned by remember { mutableStateOf<String?>(null) }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        val chosen = format
        if (uri != null && chosen != null) {
            shell.launch {
                val secret = if (chosen == "kdbx") password.text.toString().toByteArray() else null
                val reply = Pass.plainCall("export.file", secret = secret) { put("format", chosen) }
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    if (reply.blobs.isNotEmpty()) out.write(reply.blobs[0]) else reply.secret?.consume { out.write(it) }
                }
                secret?.fill(0)
                shell.haptics.confirm()
            }
        }
    }
    val sealed = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) {
            shell.launch {
                val file = Pass.sealedFile()
                context.contentResolver.openOutputStream(uri)?.use { it.write(file) }
                shell.haptics.confirm()
            }
        }
    }
    WmScreen("Dışa aktar", route = "settings/export", onBack = back()) {
        SettingsGroup("Şifreli kalır") {
            item {
                NavRow("WM Pass kasası", "Kasa dosyasının kendisi, mühürlü. Şifrenizle açılır.", icon = PassIcons.Encrypted, info = Help.info("action.export_wmvault")) {
                    sealed.launch("vault.wmvault")
                }
            }
            item {
                NavRow("KeePass veritabanı", "Seçtiğiniz bir şifreyle yeni bir .kdbx dosyası.", icon = PassIcons.Database, info = Help.info("action.export_kdbx")) {
                    format = "kdbx"
                    askingPassword = true
                }
            }
        }
        SettingsGroup("Düz metin", info = Help.info("group.export.plain")) {
            listOf(
                Triple("bitwarden", "Bitwarden JSON", "wm-pass-bitwarden.json"),
                Triple("csv", "CSV", "wm-pass.csv"),
                Triple("html", "Yazdırılabilir sayfa", "wm-pass.html"),
                Triple("pdf", "PDF veya yazıcı", ""),
            ).forEach { (id, label, name) ->
                item {
                    NavRow(label, "Bu dosyayı açan herkes tüm şifrelerinizi okuyabilir.", icon = PassIcons.Warning, info = Help.info("action.export_$id")) {
                        format = id
                        pendingName = name
                        warned = label
                    }
                }
            }
        }
    }
    warned?.let { label ->
        ConfirmSheet(
            "Şifreleme olmadan dışa aktarılsın mı?",
            "$label tüm şifreleri düz metin olarak tutar. Paylaşılan depolama alanlarından uzak tutun ve işiniz bittiğinde silin.",
            "Dışa aktar",
            danger = false,
            onDismiss = { warned = null },
        ) {
            if (format != "pdf") {
                save.launch(pendingName)
            } else {
                val activity = context as? android.app.Activity
                if (activity != null) {
                    shell.launch {
                        val reply = Pass.plainCall("export.file") { put("format", "html") }
                        val page = if (reply.blobs.isNotEmpty()) reply.blobs[0].decodeToString() else reply.secret?.consume { it.decodeToString() }.orEmpty()
                        com.wasimaster.wmpass.system.PrintPage.print(activity, page, "WM Pass")
                    }
                }
            }
        }
    }
    if (askingPassword) {
        PassSheet({ askingPassword = false }, "Yeni dosya için şifre") {
            PasswordPill(password, "Şifre")
            Spacer(Modifier.height(14.dp))
            PrimaryButton("Dışa aktar", Modifier.fillMaxWidth(), enabled = password.text.isNotEmpty()) {
                askingPassword = false
                save.launch("wm-pass.kdbx")
            }
        }
    }
}

// ---- küçük araçlar ----

@Composable
private fun CompareScreen() {
    val colors = palette
    val first = rememberTextFieldState()
    val second = rememberTextFieldState()
    var result by remember { mutableStateOf<com.wasimaster.wmpass.core.CompareView?>(null) }
    LaunchedEffect(first.text, second.text) {
        if (first.text.isEmpty() || second.text.isEmpty()) {
            result = null
        } else {
            val a = first.text.toString().toByteArray()
            val b = second.text.toString().toByteArray()
            result = runCatching { Pass.compare(a, b) }.getOrNull()
            a.fill(0)
            b.fill(0)
        }
    }
    WmScreen("İki şifreyi karşılaştır", route = "settings/compare", onBack = back()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PasswordPill(first, "İlk şifre")
            result?.let { Side(it.first, it.winner == "first") }
            PasswordPill(second, "İkinci şifre")
            result?.let { Side(it.second, it.winner == "second") }
            result?.let { compared ->
                Text(
                    when (compared.winner) {
                        "even" -> "Yaklaşık aynı güçte."
                        "first" -> "İlk şifrenin tahmin edilmesi yaklaşık %,.0f kat daha zor.".format(compared.factor)
                        else -> "İkinci şifrenin tahmin edilmesi yaklaşık %,.0f kat daha zor.".format(compared.factor)
                    },
                    color = colors.text,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 6.dp, top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun Side(view: com.wasimaster.wmpass.core.StrengthView, winner: Boolean) {
    val colors = palette
    Column(Modifier.padding(horizontal = 6.dp)) {
        com.wasimaster.wmpass.ui.parts.StrengthBar(view.score, Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        Text("${view.crackSlowHash} dayanır", color = if (winner) colors.primary else colors.textMid, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun AboutScreen() {
    val colors = palette
    WmScreen("Hakkında", route = "settings/about", onBack = back()) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("WM Pass ${com.wasimaster.wmpass.BuildConfig.VERSION_NAME}", color = colors.text, style = MaterialTheme.typography.titleLarge)
            Text("WM Suite'in bir parçasıdır. MIT lisansı altında ücretsiz ve açık kaynaklıdır. Zorunlu bir özelliği siz açmadığınız sürece hiçbir yere hiçbir veri göndermez.", color = colors.textMid, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun PanicAppsSheet(wiping: Boolean, onDismiss: () -> Unit, onDone: (Set<String>) -> Unit) {
    val colors = palette
    val context = LocalContext.current
    val prefs = LocalShell.current.prefs
    val chosen = remember { androidx.compose.runtime.mutableStateListOf<String>().apply { addAll(prefs.panicApps) } }
    var all by remember { mutableStateOf<List<com.wasimaster.wmpass.system.Related.App>?>(null) }
    val query = rememberTextFieldState()
    LaunchedEffect(Unit) { all = com.wasimaster.wmpass.system.Related.installed(context) }
    PassSheet(onDismiss, if (wiping) "Silebilecek uygulamalar" else "Panik uygulamaları") {
        Text(
            if (wiping) {
                "Bunlardan birinden gelen bir sinyal, bu telefonun kasasını uyarı vermeden siler. Yedekler ve senkronize kopyalar kalır. Diğer uygulamalardan gelen sinyaller yok sayılır."
            } else {
                "Bunlardan birinden gelen bir sinyal kasayı kilitler ve bir saat boyunca şifreleri reddeder. Hiçbiri seçilmezse herhangi bir uygulama kilit isteyebilir."
            },
            color = colors.textMid,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 2.dp, end = 2.dp, bottom = 12.dp),
        )
        SheetField(query, "Uygulama ara")
        Spacer(Modifier.height(8.dp))
        val typed = query.text.toString().trim()
        val known = com.wasimaster.wmpass.system.PanicActivity.KNOWN
        val shown = all
            ?.filter { typed.isEmpty() || it.label.contains(typed, true) || it.pkg.contains(typed, true) }
            ?.sortedWith(compareBy({ it.pkg !in chosen }, { it.pkg !in known }, { it.label.lowercase() }))
        when {
            shown == null -> Text("Uygulamalarınız taranıyor…", color = colors.textMid, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(8.dp))
            shown.isEmpty() -> Text("“$typed” ile eşleşen uygulama yok.", color = colors.textMid, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(8.dp))
            else -> androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                items(shown.size, key = { shown[it].pkg }) { index ->
                    val app = shown[index]
                    val on = app.pkg in chosen
                    com.wasimaster.wmpass.ui.vault.SheetRow(
                        PassIcons.Smartphone,
                        app.label,
                        if (app.pkg in known) "Panik sinyali gönderir" else app.pkg,
                        selected = on,
                    ) { if (!chosen.remove(app.pkg)) chosen.add(app.pkg) }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        if (wiping) {
            QuietButton("Sinyalleriyle sil", Modifier.fillMaxWidth(), PassIcons.Dangerous, colors.danger, enabled = chosen.isNotEmpty()) { onDone(chosen.toSet()) }
        } else {
            PrimaryButton("Tamam", Modifier.fillMaxWidth()) { onDone(chosen.toSet()) }
        }
    }
}
