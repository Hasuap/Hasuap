package com.example.ui

import com.example.i18n.AppLanguage

enum class SettingsGuideCategory(val id: String) {
    PROFILE("profile"),
    TUNING("tuning"),
    AUTO_SELECT("auto_select"),
    CORE("core"),
    STEALTH("stealth"),
    ROUTING("routing"),
    APPEARANCE("appearance")
}

data class SettingsGuideEntry(
    val id: String,
    val category: SettingsGuideCategory,
    val targetSection: SettingsSection,
    val targetTuningTab: Int? = null,
    val title: String,
    val defaultValue: String,
    val summary: String,
    val recommendation: String,
    val keywords: List<String> = emptyList(),
    val docAnchor: String = ""
)

object SettingsGuideCatalog {

    fun entries(language: AppLanguage): List<SettingsGuideEntry> = when (language) {
        AppLanguage.RU -> ruEntries
        AppLanguage.EN -> enEntries
    }

    fun filter(
        entries: List<SettingsGuideEntry>,
        category: SettingsGuideCategory?,
        query: String
    ): List<SettingsGuideEntry> {
        val clean = query.trim().lowercase()
        val terms = if (clean.isBlank()) emptyList() else clean.split(" ").filter { it.isNotBlank() }
        return entries.filter { item ->
            val catOk = category == null || item.category == category
            val queryOk = terms.isEmpty() || terms.all { t ->
                item.title.lowercase().contains(t) ||
                    item.summary.lowercase().contains(t) ||
                    item.recommendation.lowercase().contains(t) ||
                    item.defaultValue.lowercase().contains(t) ||
                    item.keywords.any { it.lowercase().contains(t) }
            }
            catOk && queryOk
        }
    }

    private val ruEntries = listOf(
        // --- Профиль и данные ---
        SettingsGuideEntry(
            id = "account_cloud",
            category = SettingsGuideCategory.PROFILE,
            targetSection = SettingsSection.ACCOUNT,
            title = "Локальный режим и Google-аккаунт",
            defaultValue = "Локальный режим (без входа)",
            summary = "По умолчанию все серверы, подписки, правила и настройки хранятся только на устройстве. Вход через Google включает облачную синхронизацию Cloud Firestore между устройствами и позволяет перенести локальные данные в облако.",
            recommendation = "Оставайтесь в локальном режиме для максимальной приватности или войдите, если меняете телефон или используете несколько устройств.",
            keywords = listOf("аккаунт", "google", "firestore", "облако", "синхронизация", "локально", "очистить"),
            docAnchor = "локальный-режим-и-синхронизация-google"
        ),
        SettingsGuideEntry(
            id = "hwid_headers",
            category = SettingsGuideCategory.PROFILE,
            targetSection = SettingsSection.HWID,
            title = "Отправка HWID и заголовков устройства",
            defaultValue = "Выключено",
            summary = "Добавляет к запросам подписок заголовки x-hwid, x-device-os, x-ver-os, x-device-model и x-device-locale. Используется случайный сбрасываемый идентификатор без доступа к IMEI или MAC.",
            recommendation = "Включайте только если панель вашей подписки (Marzban, 3x-ui, Remnawave) требует привязку устройств и ограничивает их число.",
            keywords = listOf("hwid", "x-hwid", "устройство", "подписка", "заголовки", "модель"),
            docAnchor = "отправка-hwid-и-заголовков-устройства"
        ),
        SettingsGuideEntry(
            id = "hwid_user_agent",
            category = SettingsGuideCategory.PROFILE,
            targetSection = SettingsSection.HWID,
            title = "User-Agent подписок",
            defaultValue = "Hasuap / HiddifyNext / sing-box",
            summary = "Определяет строку User-Agent при скачивании URL-подписки. Содержит готовые пресеты: Hasuap, HiddifyNext, Happ, sing-box и v2rayNG.",
            recommendation = "Выберите пресет (например HiddifyNext или v2rayNG), если сервер подписки выдаёт разные форматы или блокирует незнакомый User-Agent.",
            keywords = listOf("user-agent", "hiddify", "happ", "v2rayng", "подписка"),
            docAnchor = "заголовок-user-agent-подписок"
        ),
        SettingsGuideEntry(
            id = "backup_export",
            category = SettingsGuideCategory.PROFILE,
            targetSection = SettingsSection.BACKUP,
            title = "Резервные копии (ZIP / JSON / URI)",
            defaultValue = "Импорт Merge / Replace",
            summary = "Экспортирует всю конфигурацию в полный ZIP-архив, готовый конфиг sing-box JSON или список URI-ссылок (обычный или Base64). При импорте можно объединить узлы или полностью заменить текущие.",
            recommendation = "Сохраняйте ZIP-бэкап перед крупными экспериментами с правилами маршрутизации или очисткой данных.",
            keywords = listOf("бэкап", "резервная копия", "zip", "json", "uri", "импорт", "экспорт"),
            docAnchor = "резервные-копии-zip-json-uri"
        ),

        // --- Тюнинг, TLS-трюки и WARP ---
        SettingsGuideEntry(
            id = "tuning_presets",
            category = SettingsGuideCategory.TUNING,
            targetSection = SettingsSection.TUNING,
            targetTuningTab = 0,
            title = "Быстрые пресеты подключения",
            defaultValue = "Сбалансированный (Balanced)",
            summary = "Готовые профили настроек в одно касание: «Сбалансированный» (обычная работа), «Анти-DPI» (фрагментация + трюки), «Цепочка WARP», «Региональный» (обход локальных сайтов) и «Глобальный» (весь трафик в туннель).",
            recommendation = "Начните со «Сбалансированного». Если сайты рвутся при рукопожатии — переключитесь на «Анти-DPI».",
            keywords = listOf("пресет", "balanced", "anti-dpi", "warp-chain", "regional", "global"),
            docAnchor = "быстрые-пресеты-подключения"
        ),
        SettingsGuideEntry(
            id = "tls_fragment",
            category = SettingsGuideCategory.TUNING,
            targetSection = SettingsSection.TUNING,
            targetTuningTab = 1,
            title = "Фрагментация TLS и Record Fragment",
            defaultValue = "Выключено",
            summary = "Разбивает TLS ClientHello и TLS-записи на мелкие куски с паузой (длина 10–30 байт, интервал 10–20 мс), мешая DPI провайдера прочитать SNI-домен.",
            recommendation = "Включайте при сбоях рукопожатия или блокировке по SNI (ТСПУ). Если соединение и так стабильно, держите выключенным — так быстрее и надёжнее на мобильных сетях.",
            keywords = listOf("tls", "fragment", "фрагментация", "record", "dpi", "тспу", "clienthello"),
            docAnchor = "фрагментация-tls-и-record-fragment"
        ),
        SettingsGuideEntry(
            id = "tls_sni_padding",
            category = SettingsGuideCategory.TUNING,
            targetSection = SettingsSection.TUNING,
            targetTuningTab = 1,
            title = "Mixed-case SNI и TLS Padding",
            defaultValue = "Выключено",
            summary = "Mixed-case SNI меняет регистр букв домена (yOuTuBe.cOm), а TLS Padding дописывает случайные байты (например 100–200), скрывая длину handshake.",
            recommendation = "Используйте в дополнение к фрагментации при жёсткой фильтрации. Не включайте без необходимости, если сервер не поддерживает нестандартный регистр SNI.",
            keywords = listOf("sni", "mixed", "padding", "паддинг", "регистр", "размер"),
            docAnchor = "искажение-регистра-sni-и-tls-padding"
        ),
        SettingsGuideEntry(
            id = "tls_utls_ech_mux",
            category = SettingsGuideCategory.TUNING,
            targetSection = SettingsSection.TUNING,
            targetTuningTab = 1,
            title = "uTLS отпечаток, ALPN, ECH и TCP Mux",
            defaultValue = "uTLS: chrome • Mux/ECH: Выкл",
            summary = "uTLS имитирует TLS-отпечаток браузера (chrome, firefox, safari, ios). ECH шифрует ClientHello. Mux (h2mux/smux/yamux) объединяет TCP-потоки, а TCP Brutal ускоряет отдачу при потерях.",
            recommendation = "uTLS «chrome» или «random» подходит почти всегда. Включайте ECH только с рабочим ECHConfig. Mux улучшает отзывчивость при множестве вкладок, но для VLESS Reality обычно не нужен.",
            keywords = listOf("utls", "fingerprint", "chrome", "ech", "alpn", "mux", "h2mux", "brutal"),
            docAnchor = "отпечаток-utls-alpn-ech-и-tcp-mux"
        ),
        SettingsGuideEntry(
            id = "warp_settings",
            category = SettingsGuideCategory.TUNING,
            targetSection = SettingsSection.TUNING,
            targetTuningTab = 2,
            title = "Cloudflare WARP, сканер IP и WARP Noise",
            defaultValue = "Выключено",
            summary = "Позволяет автоматически зарегистрировать бесплатный WARP-ключ, найти быстрый чистый эндпоинт и выбрать режим: Прямой WARP, Прокси → WARP (чистый выход без капчи), WARP → Прокси (обход блокировки сервера) или WARP-in-WARP. Noise (m1–m6) маскирует UDP-пакеты.",
            recommendation = "Используйте «Прокси → WARP», чтобы убрать капчи и региональные баны сервисов, или «WARP → Прокси» с WARP Noise при блокировке самого прокси-сервера.",
            keywords = listOf("warp", "cloudflare", "noise", "сканер", "endpoint", "amnezia", "m1", "mtu"),
            docAnchor = "cloudflare-warp-сканер-и-warp-noise"
        ),

        // --- Правила автовыбора и автопинг ---
        SettingsGuideEntry(
            id = "autoselect_modes",
            category = SettingsGuideCategory.AUTO_SELECT,
            targetSection = SettingsSection.AUTO_SELECT,
            title = "Режим выбора узла (Авто / Fallback / Вручную)",
            defaultValue = "Выбирается на дашборде",
            summary = "«Авто (UrlTest)» постоянно ищет самый быстрый рабочий сервер внутри ядра. «Fallback (Резервный)» держит основной сервер и переключается только при его падении. «Вручную» использует выбранный вами узел.",
            recommendation = "Для стабильного стриминга и игр лучше «Fallback» или «Вручную», для максимальной средней скорости на подписке с десятками узлов — «Авто».",
            keywords = listOf("авто", "urltest", "fallback", "резерв", "вручную", "режим"),
            docAnchor = "режим-выбора-узла-авто-резерв-вручную"
        ),
        SettingsGuideEntry(
            id = "autoselect_strategy",
            category = SettingsGuideCategory.AUTO_SELECT,
            targetSection = SettingsSection.AUTO_SELECT,
            title = "Стратегия автовыбора (По умолчанию / Hiddify / По скорости)",
            defaultValue = "По умолчанию",
            summary = "«По умолчанию» берёт узел с минимальным пингом с учётом избранных и регионов. «Hiddify» добавляет мягкое переключение с порогом устойчивости и игнорированием шумовых узлов. «По скорости сервера» реально скачивает тестовые данные через каждый узел и выбирает самый быстрый по Мбит/с.",
            recommendation = "Для повседневного быстрого подбора подходит «По умолчанию» или «Hiddify». Если серверы имеют низкий пинг, но режут полосу — выберите «По скорости сервера».",
            keywords = listOf("стратегия", "по умолчанию", "hiddify", "hiddfy", "скорость", "download", "мбит"),
            docAnchor = "стратегия-автовыбора-и-тест-скорости"
        ),
        SettingsGuideEntry(
            id = "autoselect_service_target",
            category = SettingsGuideCategory.AUTO_SELECT,
            targetSection = SettingsSection.AUTO_SELECT,
            title = "Автовыбор под конкретный сервис",
            defaultValue = "Выключено",
            summary = "Проверяет доступность YouTube, Discord, Instagram или вашего URL через каждый сервер и подключает лучший узел, где этот сервис реально открывается без блокировки и минимальной задержкой.",
            recommendation = "Включите, если определённый сервис блокирует IP некоторых стран вашего VPN — Hasuap сам отсеет проблемные локации.",
            keywords = listOf("сервис", "youtube", "discord", "instagram", "url", "подбор"),
            docAnchor = "автовыбор-под-конкретный-сервис"
        ),
        SettingsGuideEntry(
            id = "autoping_and_probe",
            category = SettingsGuideCategory.AUTO_SELECT,
            targetSection = SettingsSection.AUTO_SELECT,
            title = "Пинг перед подключением, UrlTest и Автопинг",
            defaultValue = "Пинг при старте: Вкл • Автопинг: каждые 5 мин",
            summary = "«Автопроверка при подключении» тестирует узлы до старта туннеля. «Автопинг» обновляет задержку в фоне. UrlTest URL и интервал (по умолчанию Google 204, 300 сек) управляют внутренними пробами ядра sing-box.",
            recommendation = "Не ставьте автопинг реже 1 минуты при больших подписках, чтобы не расходовать батарею.",
            keywords = listOf("автопинг", "urltest", "204", "интервал", "проба", "фоновый"),
            docAnchor = "пинг-при-старте-urltest-и-автопинг"
        ),
        SettingsGuideEntry(
            id = "autoselect_thresholds_filters",
            category = SettingsGuideCategory.AUTO_SELECT,
            targetSection = SettingsSection.AUTO_SELECT,
            title = "Пороги переключения, приоритеты, регионы и исключения",
            defaultValue = "Порог UrlTest: 50 мс • Fallback: 300 мс",
            summary = "Пороги не дают ядру «прыгать» между узлами из-за разницы в пару миллисекунд. Можно включить приоритет «Избранных» ★, понижать приоритет медленных узлов ↓ на карточке сервера, задать желаемые страны (NL, DE) и стоп-слова (info, expire).",
            recommendation = "Добавьте стоп-слова «info, expire, трафик, остаток», чтобы информационные строки подписки никогда не выбирались для подключения.",
            keywords = listOf("порог", "tolerance", "избранное", "понизить", "стрелочка", "регион", "исключения", "прерывать"),
            docAnchor = "пороги-переключения-приоритеты-регионы-и-исключения"
        ),

        // --- Ядро и сеть ---
        SettingsGuideEntry(
            id = "core_engine_ram",
            category = SettingsGuideCategory.CORE,
            targetSection = SettingsSection.CORE_NETWORK,
            title = "Движок ядра (Авто / Xray-core / sing-box) и лимит ОЗУ",
            defaultValue = "Авто • Лимит памяти: Вкл",
            summary = "В режиме «Авто» Hasuap использует Xray-core для серверов xHTTP/SplitHTTP, а остальные протоколы (VLESS, Hysteria2, TUIC, WARP) ведёт через sing-box. «Лимит памяти ядра» включает агрессивную сборку мусора Go, чтобы Android не выгружал VPN-сервис.",
            recommendation = "Оставьте «Авто» и включённый лимит памяти — это даёт совместимость со всеми протоколами и стабильность в фоне.",
            keywords = listOf("ядро", "xray", "sing-box", "libbox", "память", "озу", "ram", "xhttp"),
            docAnchor = "движок-ядра-xray-и-sing-box-и-лимит-памяти"
        ),
        SettingsGuideEntry(
            id = "core_dns",
            category = SettingsGuideCategory.CORE,
            targetSection = SettingsSection.CORE_NETWORK,
            title = "Удалённый DNS, Прямой DNS и FakeIP",
            defaultValue = "DoH/DoT • FakeIP: Вкл",
            summary = "Удалённый DNS (например https://1.1.1.1/dns-query) резолвит трафик через VPN без утечек. Прямой DNS (например local или Яндекс/77.88.8.8) отвечает за прямые маршруты. FakeIP выдаёт приложениям виртуальные IP 198.18.x.x для мгновенной маршрутизации по доменам.",
            recommendation = "FakeIP ускоряет переключение и работу правил по доменам. Отключите FakeIP только если используете редкое ПО, которому нужен реальный IP-адрес сервера.",
            keywords = listOf("dns", "doh", "dot", "fakeip", "утечка", "резолвер"),
            docAnchor = "удалённый-и-прямой-dns-и-режим-fakeip"
        ),
        SettingsGuideEntry(
            id = "core_tun_mtu_ipv6",
            category = SettingsGuideCategory.CORE,
            targetSection = SettingsSection.CORE_NETWORK,
            title = "Стек TUN, MTU и режим IPv6",
            defaultValue = "Mixed • MTU 9000 • IPv6: prefer_ipv4",
            summary = "Стек TUN: Mixed (system для TCP + gVisor для UDP), gVisor (максимальная изоляция) или System (максимальная скорость, но зависит от прошивки). MTU задаёт максимальный размер пакета. Режим IPv6 управляет поддержкой IPv6-адресов.",
            recommendation = "Если на мобильном интернете пропадает загрузка картинок или не проходят звонки — попробуйте снизить MTU до 1280–1500 или переключить стек на gVisor.",
            keywords = listOf("tun", "stack", "mixed", "gvisor", "system", "mtu", "ipv6"),
            docAnchor = "стек-tun-размер-mtu-и-режим-ipv6"
        ),
        SettingsGuideEntry(
            id = "core_logs_json",
            category = SettingsGuideCategory.CORE,
            targetSection = SettingsSection.LOGS,
            title = "Журнал событий (Логи) и Инспектор JSON",
            defaultValue = "В реальном времени",
            summary = "«Логи» показывают события подключения, ошибки TLS, срабатывания watchdog и вывод ядер в реальном времени. «Инспектор JSON» показывает итоговый сгенерированный конфиг sing-box.",
            recommendation = "Используйте при отладке обрывов, проверке правил маршрутизации или отправке отчёта о проблеме.",
            keywords = listOf("логи", "журнал", "json", "инспектор", "отладка", "ошибки"),
            docAnchor = "журнал-событий-и-инспектор-json"
        ),

        // --- Туннель, стабильность и маскировка (Стелс + Root) ---
        SettingsGuideEntry(
            id = "stealth_tunnel_proxy_mode",
            category = SettingsGuideCategory.STEALTH,
            targetSection = SettingsSection.STEALTH_KEEPALIVE,
            title = "Режим подключения (TUN vs Proxy) и порт",
            defaultValue = "TUN • Порт 2080 • LAN: Выкл",
            summary = "TUN поднимает системный VPN Android для всех приложений. Режим Proxy запускает локальный HTTP/SOCKS5-прокси на выбранном порту без VPN-интерфейса. Опция «Доступ из LAN» открывает прокси (0.0.0.0) для других устройств в Wi-Fi.",
            recommendation = "Для обычного использования выбирайте TUN. Режим Proxy удобен для раздачи на ПК/консоль в Wi-Fi или работы без VPN-значка.",
            keywords = listOf("tun", "proxy", "socks5", "http", "порт", "lan", "wifi"),
            docAnchor = "режим-tun-или-локальный-proxy-и-порт"
        ),
        SettingsGuideEntry(
            id = "stealth_watchdog",
            category = SettingsGuideCategory.STEALTH,
            targetSection = SettingsSection.STEALTH_KEEPALIVE,
            title = "Автообнаружение и восстановление обрыва (Watchdog)",
            defaultValue = "Включено • Интервал: 25 сек",
            summary = "Периодически проверяет связность через туннель и состояние процесса ядра, а при резком обвале входящего трафика (RX) до нуля сразу запускает внеочередную проверку канала без ожидания таймера. При потере связи автоматически сбрасывает сокеты или переподключает туннель.",
            recommendation = "Держите включённым для быстрого восстановления при смене Wi-Fi/LTE или внезапном залипании канала.",
            keywords = listOf("watchdog", "обрыв", "трафик", "падение", "переподключение", "reconnect", "интервал", "связь"),
            docAnchor = "автодетект-обрыва-канала-и-падения-трафика"
        ),
        SettingsGuideEntry(
            id = "stealth_battery_keepalive",
            category = SettingsGuideCategory.STEALTH,
            targetSection = SettingsSection.STEALTH_KEEPALIVE,
            title = "Работа в фоне, WakeLock и защита от свайпа",
            defaultValue = "Запрос без ограничений батареи: Вкл • Keep-Alive: Вкл",
            summary = "Системное исключение оптимизации батареи не даёт Doze убить VPN в фоне. «Не выключать при смахивании» сохраняет туннель при закрытии окна из недавних. WakeLock удерживает CPU во время активного туннеля.",
            recommendation = "Обязательно разрешите работу без ограничений батареи. WakeLock включайте только если прошивка (MIUI/HyperOS/ColorOS) всё равно разрывает VPN в спящем режиме.",
            keywords = listOf("батарея", "фон", "doze", "wakelock", "свайп", "закрытие", "выгрузка"),
            docAnchor = "фоновая-работа-батарея-wakelock-и-защита-от-свайпа"
        ),
        SettingsGuideEntry(
            id = "stealth_root_tools",
            category = SettingsGuideCategory.STEALTH,
            targetSection = SettingsSection.STEALTH_KEEPALIVE,
            title = "Root-инструменты и Системный Root Proxy (iptables)",
            defaultValue = "Выключено (требуется su)",
            summary = "Перехватывает весь исходящий TCP-трафик через iptables NAT REDIRECT без Android VpnService и значка ключа, при этом полностью соблюдает список обхода/выбора приложений из «Проксируемых приложений». Также позволяет скрыть иконку VPN, снять Doze/AppOps и защитить процесс от OOM-киллера (oom_score_adj).",
            recommendation = "Используйте на root-устройствах, если нужно скрыть сам факт активного VPN от приложений или обходить ограничения стандартного VpnService.",
            keywords = listOf("root", "su", "iptables", "redirect", "oom", "doze", "значок", "ключ", "обход приложений"),
            docAnchor = "root-инструменты-и-системный-root-proxy-iptables"
        ),

        // --- Маршрутизация и приложения ---
        SettingsGuideEntry(
            id = "routing_quick_flags",
            category = SettingsGuideCategory.ROUTING,
            targetSection = SettingsSection.ROUTING,
            title = "Быстрые флаги маршрутизации",
            defaultValue = "Обход LAN: Вкл • Блок QUIC: Вкл • AdBlock и Обход RU: Выкл",
            summary = "«Обход локальной сети» пускает роутеры и домашние IP напрямую. «Обход RU-доменов» направляет .ru/.рф и российские сервисы мимо VPN. «Блокировка рекламы» режет рекламные домены (geosite). «Блокировать QUIC» принуждает браузеры идти по TCP/TLS вместо UDP/443. «Глобальный режим» отправляет всё в туннель.",
            recommendation = "Блок QUIC полезен для стабильности YouTube и браузера. Включайте «Обход RU» для быстрой работы банков и Госуслуг, а AdBlock — при желании фильтровать рекламу внутри VPN.",
            keywords = listOf("маршруты", "lan", "россия", "ru", "реклама", "adblock", "quic", "глобальный"),
            docAnchor = "быстрые-флаги-маршрутизации"
        ),
        SettingsGuideEntry(
            id = "routing_custom_rules",
            category = SettingsGuideCategory.ROUTING,
            targetSection = SettingsSection.ROUTING,
            title = "Пользовательские правила маршрутизации",
            defaultValue = "Пусто",
            summary = "Позволяет точечно направлять трафик через PROXY (VPN), DIRECT (напрямую) или BLOCK по домену, суффиксу домена (например .openai.com), ключевому слову, IP/CIDR подсети или имени процесса.",
            recommendation = "Добавляйте сюда домены, которые должны всегда открываться напрямую (DIRECT) или строго через VPN (PROXY) независимо от глобальных флагов.",
            keywords = listOf("правила", "домен", "domain", "cidr", "ip", "direct", "proxy", "block"),
            docAnchor = "пользовательские-правила-маршрутизации"
        ),
        SettingsGuideEntry(
            id = "routing_split_tunnel",
            category = SettingsGuideCategory.ROUTING,
            targetSection = SettingsSection.SPLIT_TUNNEL,
            title = "Проксируемые приложения (Split-Tunneling)",
            defaultValue = "Все приложения через VPN",
            summary = "Три режима: «Все приложения», «Исключить выбранные» (идут мимо VPN — банки, игры, локальные сервисы) и «Только выбранные» (VPN работает только для отмеченных программ). Работает как в обычном TUN VPN, так и в Системном Root Proxy.",
            recommendation = "Включайте «Исключить выбранные» и отметьте банковские приложения или такси, чтобы они всегда видели ваш локальный IP.",
            keywords = listOf("приложения", "split", "раздельное", "исключить", "только", "банки", "uid", "root proxy"),
            docAnchor = "раздельное-туннелирование-по-приложениям"
        ),

        // --- Внешний вид и маскировка ---
        SettingsGuideEntry(
            id = "appearance_themes_lang",
            category = SettingsGuideCategory.APPEARANCE,
            targetSection = SettingsSection.APPEARANCE,
            title = "Язык, режим темы, цветовые палитры и Material You",
            defaultValue = "Русский • Системная • Material You / Изумруд",
            summary = "Переключайте язык интерфейса (Русский / English), режим света (Системный / Светлый / Тёмный) и выбирайте одну из 7 тем: «Жидкое стекло» с полупрозрачными панелями и живой аурой на фоне, «AMOLED Ночь» с чисто чёрным фоном и другие палитры — или адаптацию под обои Material You.",
            recommendation = "Попробуйте «Жидкое стекло» для стеклянного полупрозрачного интерфейса, а для максимальной экономии заряда на OLED-экранах — «AMOLED Ночь» в тёмном режиме.",
            keywords = listOf("тема", "палитра", "жидкое стекло", "liquid glass", "стекло", "amoled", "цвет", "material you", "язык", "dark", "light"),
            docAnchor = "язык-темы-оформления-жидкое-стекло-и-amoled"
        ),
        SettingsGuideEntry(
            id = "appearance_new_year",
            category = SettingsGuideCategory.APPEARANCE,
            targetSection = SettingsSection.APPEARANCE,
            title = "Новогоднее оформление (поверх любой темы)",
            defaultValue = "Выключено",
            summary = "Независимый праздничный слой, который накладывается поверх любой выбранной цветовой палитры, системных цветов Material You, а также светлого и тёмного режимов. Добавляет гирлянду от самого статус-бара сверху, мягкий снегопад со снежинками, реагирующий на прокрутку экрана, морозно-золотую рамку карточек и праздничную орбиту кнопки подключения.",
            recommendation = "Включайте для создания зимнего настроения в любой момент: цвета вашей текущей палитры и читаемость текста полностью сохраняются.",
            keywords = listOf("новый год", "новогодняя", "снег", "снежинки", "гирлянда", "зима", "поверх темы", "праздник"),
            docAnchor = "новогоднее-оформление-поверх-любой-темы"
        ),
        SettingsGuideEntry(
            id = "appearance_tiles",
            category = SettingsGuideCategory.APPEARANCE,
            targetSection = SettingsSection.APPEARANCE,
            title = "Плитки дашборда и шторки Android (Quick Settings)",
            defaultValue = "Стандартный набор плиток",
            summary = "Позволяет настраивать порядок, скрывать или создавать свои плитки быстрых настроек и проверки доступности сервисов на главном экране, а также добавить плитку быстрого запуска в системную шторку Android.",
            recommendation = "Закрепите на дашборде только нужные переключатели и сайты — главный экран станет компактнее и информативнее.",
            keywords = listOf("плитки", "tiles", "дашборд", "шторка", "quick settings", "виджеты"),
            docAnchor = "плитки-дашборда-и-шторки-android"
        ),
        SettingsGuideEntry(
            id = "appearance_stealth_ui",
            category = SettingsGuideCategory.APPEARANCE,
            targetSection = SettingsSection.APPEARANCE,
            title = "Маскировка интерфейса и уведомлений",
            defaultValue = "Выключено",
            summary = "«Скрывать из недавних» убирает Hasuap из списка открытых окон. «Запретить скриншоты» защищает экран флагом FLAG_SECURE от снимков и записи экрана. «Тихое уведомление» прячет детали сервера и переводит уведомление в скрытый канал Android.",
            recommendation = "Включайте при необходимости повышенной конфиденциальности экрана и панели уведомлений.",
            keywords = listOf("скриншот", "недавние", "recents", "уведомление", "flag_secure", "маскировка", "тихое"),
            docAnchor = "маскировка-интерфейса-и-тихое-уведомление"
        )
    )

    private val enEntries = listOf(
        // --- Profile & Data ---
        SettingsGuideEntry(
            id = "account_cloud",
            category = SettingsGuideCategory.PROFILE,
            targetSection = SettingsSection.ACCOUNT,
            title = "Local Mode & Google Account Sync",
            defaultValue = "Local mode (signed out)",
            summary = "By default all servers, subscriptions, rules, and settings live strictly on your device. Signing in with Google enables Cloud Firestore sync across devices and lets you migrate existing local profiles to the cloud.",
            recommendation = "Stay in local mode for zero cloud footprint, or sign in when switching phones or using multiple devices.",
            keywords = listOf("account", "google", "firestore", "cloud", "sync", "local", "clear"),
            docAnchor = "local-mode-and-google-cloud-sync"
        ),
        SettingsGuideEntry(
            id = "hwid_headers",
            category = SettingsGuideCategory.PROFILE,
            targetSection = SettingsSection.HWID,
            title = "HWID & Device Subscription Headers",
            defaultValue = "Disabled",
            summary = "Attaches x-hwid, x-device-os, x-ver-os, x-device-model, and x-device-locale headers when fetching subscription URLs. Uses a random resettable app-scoped ID instead of permanent IMEI or MAC.",
            recommendation = "Enable only if your subscription panel (Marzban, 3x-ui, Remnawave) enforces device binding or seat limits.",
            keywords = listOf("hwid", "x-hwid", "device", "subscription", "headers", "model"),
            docAnchor = "hwid-and-device-subscription-headers"
        ),
        SettingsGuideEntry(
            id = "hwid_user_agent",
            category = SettingsGuideCategory.PROFILE,
            targetSection = SettingsSection.HWID,
            title = "Subscription User-Agent",
            defaultValue = "Hasuap / HiddifyNext / sing-box",
            summary = "Sets the User-Agent header sent during subscription downloads. Includes built-in presets for Hasuap, HiddifyNext, Happ, sing-box, and v2rayNG.",
            recommendation = "Pick HiddifyNext or v2rayNG if a provider serves tailored configs based on User-Agent.",
            keywords = listOf("user-agent", "hiddify", "happ", "v2rayng", "subscription"),
            docAnchor = "subscription-user-agent-header"
        ),
        SettingsGuideEntry(
            id = "backup_export",
            category = SettingsGuideCategory.PROFILE,
            targetSection = SettingsSection.BACKUP,
            title = "Backups & Config Export (ZIP / JSON / URI)",
            defaultValue = "Merge or Replace import",
            summary = "Exports your full setup to a portable ZIP archive, compiled sing-box JSON, or plain/Base64 URI list. Supports both merging into existing nodes and full replacement on restore.",
            recommendation = "Export a ZIP archive before making major routing edits or wiping device data.",
            keywords = listOf("backup", "zip", "json", "uri", "import", "export", "restore"),
            docAnchor = "backups-and-config-export-zip-json-uri"
        ),

        // --- Tuning, TLS Tricks & WARP ---
        SettingsGuideEntry(
            id = "tuning_presets",
            category = SettingsGuideCategory.TUNING,
            targetSection = SettingsSection.TUNING,
            targetTuningTab = 0,
            title = "Quick Connection Presets",
            defaultValue = "Balanced",
            summary = "One-tap profiles: Balanced (daily driver), Anti-DPI (TLS fragmentation + tricks), WARP-Chain, Regional (bypasses local sites), and Global (routes everything through the tunnel).",
            recommendation = "Start with Balanced. Switch to Anti-DPI if TLS handshakes stall or time out on restricted networks.",
            keywords = listOf("preset", "balanced", "anti-dpi", "warp-chain", "regional", "global"),
            docAnchor = "quick-connection-presets"
        ),
        SettingsGuideEntry(
            id = "tls_fragment",
            category = SettingsGuideCategory.TUNING,
            targetSection = SettingsSection.TUNING,
            targetTuningTab = 1,
            title = "TLS Fragmentation & Record Fragment",
            defaultValue = "Disabled",
            summary = "Splits TLS ClientHello and record payloads into small chunks (e.g. 10–30 bytes every 10–20 ms) so stateful DPI inspectors cannot easily parse the SNI hostname.",
            recommendation = "Enable when experiencing SNI-based throttling or handshake resets. Keep off when connections are stable for lower latency.",
            keywords = listOf("tls", "fragment", "record", "dpi", "clienthello", "sni"),
            docAnchor = "tls-fragmentation-and-record-fragment"
        ),
        SettingsGuideEntry(
            id = "tls_sni_padding",
            category = SettingsGuideCategory.TUNING,
            targetSection = SettingsSection.TUNING,
            targetTuningTab = 1,
            title = "Mixed-case SNI & TLS Padding",
            defaultValue = "Disabled",
            summary = "Mixed-case SNI randomizes domain casing (yOuTuBe.cOm), while TLS Padding appends random padding lengths (100–200 bytes) to obscure handshake packet size.",
            recommendation = "Combine with fragmentation on strict firewalls; keep disabled if your upstream rejects mixed-case SNI.",
            keywords = listOf("sni", "mixed", "padding", "handshake", "size"),
            docAnchor = "mixed-case-sni-and-tls-padding"
        ),
        SettingsGuideEntry(
            id = "tls_utls_ech_mux",
            category = SettingsGuideCategory.TUNING,
            targetSection = SettingsSection.TUNING,
            targetTuningTab = 1,
            title = "uTLS Fingerprint, ALPN, ECH & TCP Mux",
            defaultValue = "uTLS: chrome • Mux/ECH: Off",
            summary = "uTLS mimics real browser TLS fingerprints (chrome, firefox, safari, ios). ECH encrypts ClientHello. TCP Mux (h2mux/smux/yamux) pools concurrent streams, and TCP Brutal enforces bandwidth pacing.",
            recommendation = "Keep uTLS on chrome or random. Leave Mux off for VLESS Reality unless your server recommends multiplexing.",
            keywords = listOf("utls", "fingerprint", "chrome", "ech", "alpn", "mux", "h2mux", "brutal"),
            docAnchor = "utls-fingerprint-alpn-ech-and-tcp-mux"
        ),
        SettingsGuideEntry(
            id = "warp_settings",
            category = SettingsGuideCategory.TUNING,
            targetSection = SettingsSection.TUNING,
            targetTuningTab = 2,
            title = "Cloudflare WARP, Endpoint Scanner & Noise",
            defaultValue = "Disabled",
            summary = "Auto-registers free WARP credentials, scans clean WireGuard endpoints, and supports Direct WARP, Proxy → WARP (clean exit IPs, fewer captchas), WARP → Proxy (obfuscated first hop), and WARP-in-WARP. Noise (m1–m6) disguises UDP handshakes.",
            recommendation = "Use Proxy → WARP to stop Cloudflare/Google captchas, or WARP → Proxy with Noise if your proxy server IP is blocked.",
            keywords = listOf("warp", "cloudflare", "noise", "scanner", "endpoint", "amnezia", "mtu"),
            docAnchor = "cloudflare-warp-endpoint-scanner-and-noise"
        ),

        // --- Auto-Select & Auto-Ping ---
        SettingsGuideEntry(
            id = "autoselect_modes",
            category = SettingsGuideCategory.AUTO_SELECT,
            targetSection = SettingsSection.AUTO_SELECT,
            title = "Node Selection Mode (Auto / Fallback / Manual)",
            defaultValue = "Chosen on Dashboard",
            summary = "Auto (UrlTest) continuously selects the lowest-latency reachable server. Fallback sticks to the primary server and switches only on failure. Manual locks to a single chosen server.",
            recommendation = "Use Fallback for stable video calls/gaming and Auto for hands-free speed across large subscriptions.",
            keywords = listOf("auto", "urltest", "fallback", "manual", "mode", "failover"),
            docAnchor = "node-selection-mode-auto-fallback-manual"
        ),
        SettingsGuideEntry(
            id = "autoselect_strategy",
            category = SettingsGuideCategory.AUTO_SELECT,
            targetSection = SettingsSection.AUTO_SELECT,
            title = "Auto-Select Strategy (Default / Hiddify / Fastest)",
            defaultValue = "Default",
            summary = "Default picks the lowest-ping eligible server. Hiddify adds smoother tolerance hysteresis and info-node filtering. Fastest runs real HTTP download throughput tests through each server and picks the highest Mbps node.",
            recommendation = "Use Default or Hiddify for instant latency-based switching; choose Fastest when low-ping nodes have congested bandwidth.",
            keywords = listOf("strategy", "default", "hiddify", "fastest", "speed", "download", "mbps"),
            docAnchor = "auto-select-strategy-default-hiddify-fastest"
        ),
        SettingsGuideEntry(
            id = "autoselect_service_target",
            category = SettingsGuideCategory.AUTO_SELECT,
            targetSection = SettingsSection.AUTO_SELECT,
            title = "Service-Targeted Auto-Select",
            defaultValue = "Disabled",
            summary = "Probes YouTube, Discord, Instagram, or a custom URL through candidate servers and picks the fastest node where that exact service is reachable.",
            recommendation = "Enable when a platform blocks specific VPN regions so Hasuap skips unusable locations automatically.",
            keywords = listOf("service", "youtube", "discord", "instagram", "url", "target"),
            docAnchor = "service-targeted-auto-select"
        ),
        SettingsGuideEntry(
            id = "autoping_and_probe",
            category = SettingsGuideCategory.AUTO_SELECT,
            targetSection = SettingsSection.AUTO_SELECT,
            title = "Probe on Connect, UrlTest URL & Auto-Ping",
            defaultValue = "Probe on connect: On • Auto-Ping: 5 min",
            summary = "Auto-probe measures servers before starting the tunnel. Background Auto-Ping refreshes server badges periodically. UrlTest endpoint (default Google 204) and interval configure sing-box internal checks.",
            recommendation = "Keep Auto-Ping at 5–15 minutes to balance fresh latency stats and battery life.",
            keywords = listOf("autoping", "urltest", "204", "interval", "probe", "background"),
            docAnchor = "probe-on-connect-urltest-url-and-auto-ping"
        ),
        SettingsGuideEntry(
            id = "autoselect_thresholds_filters",
            category = SettingsGuideCategory.AUTO_SELECT,
            targetSection = SettingsSection.AUTO_SELECT,
            title = "Switch Thresholds, Priorities, Regions & Exclusions",
            defaultValue = "UrlTest: 50 ms • Fallback: 300 ms",
            summary = "Tolerance prevents ping-ponging between nearly equal nodes. Supports preferring Favorites ★, demoting slow nodes ↓, preferring country codes (NL, DE), and filtering out subscription banner items (info, expire).",
            recommendation = "Add exclusion keywords like \"info, expire\" so non-proxy status rows in subscriptions are never picked.",
            keywords = listOf("tolerance", "threshold", "favorites", "low priority", "regions", "exclude", "interrupt"),
            docAnchor = "switch-thresholds-priorities-regions-and-exclusions"
        ),

        // --- Core & Network ---
        SettingsGuideEntry(
            id = "core_engine_ram",
            category = SettingsGuideCategory.CORE,
            targetSection = SettingsSection.CORE_NETWORK,
            title = "Proxy Core Engine (Auto / Xray / sing-box) & RAM Limit",
            defaultValue = "Auto • Memory limit: On",
            summary = "Auto runs Xray-core for xHTTP/SplitHTTP nodes and sing-box for everything else. Core Memory Limit enables aggressive Go GC to prevent Android LMK from killing the background VPN process.",
            recommendation = "Keep Auto and Memory Limit enabled for full protocol coverage and high background survival.",
            keywords = listOf("core", "engine", "xray", "sing-box", "libbox", "ram", "memory", "gc", "xhttp"),
            docAnchor = "proxy-core-engine-and-ram-memory-limit"
        ),
        SettingsGuideEntry(
            id = "core_dns",
            category = SettingsGuideCategory.CORE,
            targetSection = SettingsSection.CORE_NETWORK,
            title = "Remote DNS, Direct DNS & FakeIP",
            defaultValue = "DoH/DoT • FakeIP: On",
            summary = "Remote DNS resolves tunneled queries without DNS leaks. Direct DNS handles bypassed/local domains. FakeIP maps DNS lookups to virtual 198.18.x.x addresses for instant domain routing.",
            recommendation = "Keep FakeIP enabled for fast domain rules; turn it off only if a specific app requires real resolved IP addresses.",
            keywords = listOf("dns", "doh", "dot", "fakeip", "leak", "resolver"),
            docAnchor = "remote-dns-direct-dns-and-fakeip"
        ),
        SettingsGuideEntry(
            id = "core_tun_mtu_ipv6",
            category = SettingsGuideCategory.CORE,
            targetSection = SettingsSection.CORE_NETWORK,
            title = "TUN Stack, MTU & IPv6 Mode",
            defaultValue = "Mixed • MTU 9000 • prefer_ipv4",
            summary = "Mixed uses system TCP + gVisor UDP, gVisor gives maximum userspace isolation, and System delivers raw throughput. MTU controls max packet frame size; IPv6 Mode sets dual-stack behavior.",
            recommendation = "If mobile data stalls on large media or calls, try lowering MTU to 1280–1500 or switching stack to gVisor.",
            keywords = listOf("tun", "stack", "mixed", "gvisor", "system", "mtu", "ipv6"),
            docAnchor = "tun-stack-mtu-and-ipv6-mode"
        ),
        SettingsGuideEntry(
            id = "core_logs_json",
            category = SettingsGuideCategory.CORE,
            targetSection = SettingsSection.LOGS,
            title = "Live Logs & JSON Config Inspector",
            defaultValue = "Real-time stream",
            summary = "Live Logs records connection events, TLS errors, watchdog restarts, and core stdout. JSON Inspector shows the exact compiled sing-box configuration before launch.",
            recommendation = "Check Live Logs first whenever troubleshooting handshake failures or verifying custom routing rules.",
            keywords = listOf("logs", "json", "inspector", "debug", "errors", "trace"),
            docAnchor = "live-logs-and-json-config-inspector"
        ),

        // --- Tunnel, Stability & Stealth (incl. Root) ---
        SettingsGuideEntry(
            id = "stealth_tunnel_proxy_mode",
            category = SettingsGuideCategory.STEALTH,
            targetSection = SettingsSection.STEALTH_KEEPALIVE,
            title = "Connection Mode (TUN vs Proxy) & Local Port",
            defaultValue = "TUN • Port 2080 • LAN: Off",
            summary = "TUN creates a full Android VPN interface. Proxy starts a local HTTP/SOCKS5 proxy without VpnService or a key icon. Allow LAN opens 0.0.0.0 so laptops or TVs on the same Wi-Fi can connect.",
            recommendation = "Use TUN for device-wide apps. Switch to Proxy mode when sharing VPN over Wi-Fi or avoiding Android VPN detection.",
            keywords = listOf("tun", "proxy", "socks5", "http", "port", "lan", "wifi"),
            docAnchor = "connection-mode-tun-vs-proxy-and-local-port"
        ),
        SettingsGuideEntry(
            id = "stealth_watchdog",
            category = SettingsGuideCategory.STEALTH,
            targetSection = SettingsSection.STEALTH_KEEPALIVE,
            title = "Drop Detection & Auto-Reconnect (Watchdog)",
            defaultValue = "Enabled • Interval: 25 sec",
            summary = "Periodically verifies live tunnel connectivity and core health, and immediately triggers an out-of-band link probe if active download traffic (RX) collapses suddenly toward zero. Automatically resets stalled sockets or restarts the core on drops.",
            recommendation = "Keep enabled so connections recover instantly from silent stalls, subway dead zones, or Wi-Fi/LTE handoffs.",
            keywords = listOf("watchdog", "drop", "traffic", "collapse", "reconnect", "recovery", "interval"),
            docAnchor = "drop-detection-traffic-collapse-check-and-watchdog"
        ),
        SettingsGuideEntry(
            id = "stealth_battery_keepalive",
            category = SettingsGuideCategory.STEALTH,
            targetSection = SettingsSection.STEALTH_KEEPALIVE,
            title = "Background Battery Exemption, WakeLock & Swipe Keep-Alive",
            defaultValue = "Battery exemption prompted • Keep-Alive: On",
            summary = "Battery optimization exemption stops Doze from throttling the VPN. Keep Alive on Swipe keeps the service running when swiping Hasuap out of Recents. WakeLock holds a partial CPU lock while connected.",
            recommendation = "Always grant Unrestricted battery usage. Enable WakeLock only if aggressive vendor ROMs still kill background tunnels.",
            keywords = listOf("battery", "background", "doze", "wakelock", "swipe", "recents", "keepalive"),
            docAnchor = "background-battery-exemption-wakelock-and-swipe-keep-alive"
        ),
        SettingsGuideEntry(
            id = "stealth_root_tools",
            category = SettingsGuideCategory.STEALTH,
            targetSection = SettingsSection.STEALTH_KEEPALIVE,
            title = "Root Tools & System Root Proxy (iptables)",
            defaultValue = "Disabled (requires su)",
            summary = "Routes outbound TCP transparently via iptables NAT REDIRECT without Android VpnService or status bar key icon, honoring your Proxied Apps split-tunnel rules by UID. Also provides VPN icon hiding, Doze/AppOps bypass, and oom_score_adj = -900.",
            recommendation = "Best for rooted devices needing zero VPN footprint or avoiding VpnService overhead while keeping per-app exclusions.",
            keywords = listOf("root", "su", "iptables", "redirect", "oom", "doze", "vpn icon", "split"),
            docAnchor = "root-tools-and-system-root-proxy-iptables"
        ),

        // --- Routing & Split-Tunneling ---
        SettingsGuideEntry(
            id = "routing_quick_flags",
            category = SettingsGuideCategory.ROUTING,
            targetSection = SettingsSection.ROUTING,
            title = "Quick Routing Flags",
            defaultValue = "Bypass LAN: On • Block QUIC: On • AdBlock & Bypass RU: Off",
            summary = "Bypass LAN keeps local routers direct. Bypass Region sends .ru/domestic sites direct. Block Ads drops ad-network domains. Block QUIC forces browsers from UDP/443 onto reliable TCP/TLS. Global Proxy forces all traffic through VPN.",
            recommendation = "Keep Bypass LAN and Block QUIC on; toggle Bypass Region or Block Ads depending on whether you want domestic apps direct and ad filtering active.",
            keywords = listOf("routing", "lan", "region", "ru", "adblock", "quic", "global"),
            docAnchor = "quick-routing-flags"
        ),
        SettingsGuideEntry(
            id = "routing_custom_rules",
            category = SettingsGuideCategory.ROUTING,
            targetSection = SettingsSection.ROUTING,
            title = "Custom Routing Rules",
            defaultValue = "Empty",
            summary = "Create fine-grained PROXY, DIRECT, or BLOCK rules matching full domains, domain suffixes (e.g. .openai.com), keywords, IP/CIDR ranges, or process names.",
            recommendation = "Add exceptions here for specific websites that either break over VPN (DIRECT) or must always be tunneled (PROXY).",
            keywords = listOf("rules", "domain", "suffix", "cidr", "ip", "direct", "proxy", "block"),
            docAnchor = "custom-routing-rules"
        ),
        SettingsGuideEntry(
            id = "routing_split_tunnel",
            category = SettingsGuideCategory.ROUTING,
            targetSection = SettingsSection.SPLIT_TUNNEL,
            title = "Proxied Apps (Split-Tunneling)",
            defaultValue = "All apps via VPN",
            summary = "Choose All apps, Bypass selected (banking, local services go direct), or Only selected (tunnel strictly chosen apps). Works in both standard TUN VPN and System Root Proxy mode.",
            recommendation = "Use Bypass mode for banking or ride-hailing apps so they reliably see your real local IP.",
            keywords = listOf("apps", "split", "bypass", "only", "banking", "uid", "root proxy"),
            docAnchor = "proxied-apps-split-tunneling"
        ),

        // --- Appearance & UI Privacy ---
        SettingsGuideEntry(
            id = "appearance_themes_lang",
            category = SettingsGuideCategory.APPEARANCE,
            targetSection = SettingsSection.APPEARANCE,
            title = "Language, Theme Mode, Color Palettes & Material You",
            defaultValue = "System • Material You / Emerald Jade",
            summary = "Switch interface language (RU/EN), brightness mode (System/Light/Dark), and pick from 7 curated themes—including translucent Liquid Glass with an animated aurora backdrop and true-black AMOLED Midnight—or adapt automatically to your wallpaper via Material You.",
            recommendation = "Try Liquid Glass for frosted translucent cards over shifting ambient gradients, or pair Dark mode with AMOLED Midnight on OLED displays to save battery.",
            keywords = listOf("theme", "palette", "liquid glass", "glass", "amoled", "color", "material you", "language", "dark", "light"),
            docAnchor = "language-theme-mode-color-palettes-and-material-you"
        ),
        SettingsGuideEntry(
            id = "appearance_new_year",
            category = SettingsGuideCategory.APPEARANCE,
            targetSection = SettingsSection.APPEARANCE,
            title = "New Year Theme Layer (Works With Any Theme)",
            defaultValue = "Disabled",
            summary = "An independent festive atmosphere layer that composes on top of whichever color palette you pick—plus Material You dynamic colors in both Light and Dark modes. Adds twinkling fairy lights anchored in the status bar, drifting snowflakes that respond smoothly to scrolling, frost-gold card rims, and festive ornaments around the connect button.",
            recommendation = "Toggle anytime for a winter vibe without losing your chosen palette's colors, contrast, or transparency effects.",
            keywords = listOf("new year", "winter", "snow", "snowfall", "garland", "fairy lights", "festive", "overlay"),
            docAnchor = "new-year-theme-layer-over-any-palette"
        ),
        SettingsGuideEntry(
            id = "appearance_tiles",
            category = SettingsGuideCategory.APPEARANCE,
            targetSection = SettingsSection.APPEARANCE,
            title = "Dashboard Tiles & Android Quick Settings Tile",
            defaultValue = "Default tile layout",
            summary = "Customize, reorder, hide, or add custom Quick Setup toggles and Service Reachability checks on the Dashboard, and pin a native toggle tile into Android's notification shade.",
            recommendation = "Keep only the switches and services you check daily so the home screen stays fast and uncluttered.",
            keywords = listOf("tiles", "dashboard", "quick settings", "services", "pin", "reorder"),
            docAnchor = "dashboard-tiles-and-android-quick-settings"
        ),
        SettingsGuideEntry(
            id = "appearance_stealth_ui",
            category = SettingsGuideCategory.APPEARANCE,
            targetSection = SettingsSection.APPEARANCE,
            title = "Interface Privacy & Notification Disguise",
            defaultValue = "Disabled",
            summary = "Exclude from Recents hides Hasuap from Android's app switcher. Block Screenshots sets FLAG_SECURE to prevent screen captures and switcher previews. Discreet Notification hides server details and uses a silent channel.",
            recommendation = "Enable when sharing screenshots or using the device in public spaces.",
            keywords = listOf("screenshot", "recents", "notification", "flag_secure", "discreet", "hide"),
            docAnchor = "interface-privacy-and-discreet-notification"
        )
    )
}
