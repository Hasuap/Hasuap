<div align="center">

<img src="docs/logo.svg" width="128" height="128" alt="Hasuap logo" />

# Hasuap

**Современный open-source Android VPN-клиент с двумя нативными ядрами (`sing-box` + `Xray-core`), умным автовыбором по пингу и реальной скорости скачивания, обходом DPI, System Root Proxy, темами оформления (включая AMOLED) и встроенным справочником настроек.**

[![GitHub](https://img.shields.io/badge/GitHub-Hasuap%2FHasuap-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Hasuap/Hasuap)
[![Releases](https://img.shields.io/badge/Releases-Latest%20APK-0B6B5A?style=for-the-badge&logo=githubactions&logoColor=white)](https://github.com/Hasuap/Hasuap/releases/latest)
[![Guide RU](https://img.shields.io/badge/%D0%98%D0%BD%D1%81%D1%82%D1%80%D1%83%D0%BA%D1%86%D0%B8%D1%8F-RU-2563EB?style=for-the-badge)](docs/GUIDE_RU.md)
[![Guide EN](https://img.shields.io/badge/User%20Guide-EN-0F766E?style=for-the-badge)](docs/GUIDE_EN.md)
![Platform](https://img.shields.io/badge/Android-7.0%2B%20(API%2024--36)-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Design](https://img.shields.io/badge/Material%203-7%20Themes%20%2B%20AMOLED%20%2B%20Glass-4355B9?style=for-the-badge&logo=materialdesign&logoColor=white)
![sing-box](https://img.shields.io/badge/sing--box-libbox%202.1.5-1F2937?style=for-the-badge)
![Xray-core](https://img.shields.io/badge/Xray--core-26.11.9-0F766E?style=for-the-badge)
![ABI](https://img.shields.io/badge/ABI-arm64--v8a%20%7C%20armeabi--v7a%20%7C%20x86%20%7C%20x86__64%20%7C%20universal-2563EB?style=for-the-badge)
![License](https://img.shields.io/badge/License-GPL--3.0--or--later-D97706?style=for-the-badge)

</div>

---

## Подробная инструкция по настройке / User Guide

Полное и понятное руководство по каждому экрану, режиму и пункту настроек (с параметрами по умолчанию и рекомендациями):

- **[Полное руководство на русском языке (`docs/GUIDE_RU.md`)](docs/GUIDE_RU.md)**
- **[Complete English User Guide (`docs/GUIDE_EN.md`)](docs/GUIDE_EN.md)**

Основные разделы инструкции:
1. [Быстрый старт и Главный экран](docs/GUIDE_RU.md#быстрый-старт-и-главный-экран) · [Пауза подключения и фильтр подписок](docs/GUIDE_RU.md#прокси-подписки-и-пауза-подписок)
2. [Аккаунт, облако Google Firestore, HWID и бэкапы](docs/GUIDE_RU.md#профиль-облако-hwid-и-резервные-копии)
3. [Тюнинг, фрагментация TLS, uTLS/ECH/Mux и Cloudflare WARP](docs/GUIDE_RU.md#тюнинг-анти-dpi-и-cloudflare-warp)
4. [Автовыбор серверов, тест скорости и фоновый автопинг](docs/GUIDE_RU.md#автовыбор-сервера-и-автопинг)
5. [Ядро (`sing-box` / `Xray-core`), DNS/FakeIP, TUN/MTU и логи](docs/GUIDE_RU.md#ядро-сеть-и-диагностика)
6. [Туннель, автодетект обрыва при падении трафика, батарея и Root Proxy (`iptables`)](docs/GUIDE_RU.md#туннель-стабильность-скрытность-и-root)
7. [Маршрутизация и раздельное туннелирование по приложениям](docs/GUIDE_RU.md#маршрутизация-и-приложения)
8. [Темы оформления (`Жидкое стекло`, `AMOLED`, `Новогоднее оформление`) и плитки](docs/GUIDE_RU.md#внешний-вид-темы-и-маскировка)

---

## Возможности

### Два нативных ядра
- **Гибридная архитектура** — встроенные `sing-box` (`libbox`) и `Xray-core 26.11.9` в одном приложении.
- **Гибкий выбор движка** — режимы **Auto**, **Xray-core** и **sing-box** с автоматическим подбором оптимального ядра под протокол и транспорт.

### Протоколы и обход DPI
- **Поддерживаемые протоколы:** VLESS (XTLS-Reality / Vision), xHTTP (SplitHTTP), VMess, Trojan, Shadowsocks, Hysteria2, WireGuard.
- **Cloudflare WARP** — прямое подключение (Pure WARP), сканер чистых эндпоинтов, WARP Noise (`m1–m6`) или цепочки (`WARP → Proxy`, `Proxy → WARP`, `WARP-in-WARP`).
- **Анти-DPI инструменты:** TLS Fragment, Record Fragment, Mixed-case SNI, TLS Padding, ECH, uTLS-отпечатки, Mux / TCP Brutal и готовые быстрые пресеты (опционально включаемые, по умолчанию выключены для максимальной совместимости).

### Режимы подключения: TUN, Proxy и Root Proxy
- **TUN (VPN-режим)** — системный туннель для всего устройства или выбранных приложений.
- **Proxy (локальный прокси)** — локальный HTTP/SOCKS5-сервер без запуска системного VPN и без значка ключа в строке состояния.
- **System Root Proxy (iptables NAT REDIRECT)** — прозрачное перенаправление трафика без `VpnService` с полной поддержкой раздельного туннелирования (обход или выбор приложений по UID).
- **Настраиваемый порт и LAN-доступ** — опциональная раздача прокси по локальной сети (`0.0.0.0`).

### Скрытность и защита от выгрузки (Anti-Kill)
- **Без Root:**
  - Запрос системного разрешения на работу в фоне без ограничений батареи по умолчанию при запуске.
  - Автодетект обрыва соединения (Watchdog) и автопереподключение.
  - Скрытие из недавних задач (*Exclude from Recents*), защита от скриншотов (`FLAG_SECURE`), тихое уведомление.
  - Мягкий лимит памяти `libbox`, частичный `WakeLock`, удержание при смахивании и доступ к *Always-on VPN*.
- **С Root:**
  - Прозрачный System Root Proxy с обходом выбранных приложений и скрытием системного значка VPN (`icon_blacklist`).
  - Добавление в белый список Doze, разрешение фоновой работы через `AppOps` и защита от OOM (`oom_score_adj = -900`).

### Умный выбор сервера и диагностика
- **Режимы выбора:** Авто (*UrlTest*), Резервный (*Fallback*), Ручной (*Manual*) и *Pure WARP*.
- **Стратегии автовыбора:** **По умолчанию**, **Hiddify** и **По скорости сервера** (реальный замер скорости скачивания через каждый узел), плюс автовыбор под конкретный сервис, понижение приоритета узлов (`↓`) и фоновый автопинг.
- **Тест доступности сервисов** — проверка популярных заблокированных и гео-ограниченных ресурсов (YouTube, Telegram, Discord, X, Instagram, WhatsApp, Steam, ChatGPT, Gemini и др.) с определением геоблокировок.
- **Инструменты отладки:** живые логи в реальном времени, просмотр скомпилированного JSON-конфига `sing-box` и график скорости трафика.

- **Удобные настройки и пауза:** кнопка **Пауза / Продолжить** на главном экране и в уведомлении VPN, редактирование/пауза/выбор подписок, автопроверка обрыва при резком падении скорости трафика, глобальный поиск по настройкам и встроенный **Справочник** со ссылками на полную инструкцию на GitHub.
- **Оформление:** 7 цветовых палитр (включая **Жидкое стекло** и чисто чёрную **AMOLED Ночь**), поддержка *Material You*, независимое **Новогоднее оформление** поверх любой темы и редактор плиток дашборда и шторки Android.
- **QR-сканер на CameraX**, распознавание QR-кодов из галереи (Android Photo Picker), импорт/экспорт (URI, Base64, JSON, ZIP-бэкапы), настройка `User-Agent`/HWID, локальное хранилище + опциональная облачная синхронизация Google/Firestore и поддержка русского/английского языков.

---

## Выбор и установка APK

Готовые сборки публикуются на вкладке **[Releases](https://github.com/Hasuap/Hasuap/releases/latest)**. Для каждого тега собираются отдельные пакеты под все архитектуры и универсальный APK:

| Файл | Архитектура | Для каких устройств |
| :--- | :--- | :--- |
| `Hasuap-<tag>-arm64-v8a.apk` | **ARM64 (v8)** | Подавляющее большинство современных смартфонов и планшетов Android *(рекомендуется)* |
| `Hasuap-<tag>-armeabi-v7a.apk` | **ARM (v7)** | Старые 32-битные Android-устройства и ТВ-приставки |
| `Hasuap-<tag>-x86_64.apk` | **x86_64** | 64-битные эмуляторы, Chromebook, Android-x86 |
| `Hasuap-<tag>-x86.apk` | **x86** | 32-битные эмуляторы и старые устройства на Intel Atom |
| `Hasuap-<tag>-universal.apk` | **Universal** | Все 4 архитектуры в одном файле (если не знаете ABI устройства) |

### Проверка контрольных сумм

Вместе с APK в релиз прикладывается файл `SHA256SUMS.txt`. Проверить целостность скачанного файла:

```bash
sha256sum -c SHA256SUMS.txt --ignore-missing
```

---

## Автоматическая сборка релизов (GitHub Actions)

В репозитории настроены два workflow:

- **`.github/workflows/ci.yml`** — запускается вручную через **Actions → Android CI → Run workflow** (`workflow_dispatch`): собирает `debug` APK, прогоняет JVM unit-тесты (`:app:testDebugUnitTest`) и загружает артефакт.
- **`.github/workflows/release.yml`** — запускается при публикации тега вида `v*` (например, `v1.0.0`, `v1.2.3-beta.1`) или вручную через **Actions → Release → Run workflow**:
  - собирает релизные APK с включённым разделением ABI (`-PsplitApks=true`): `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` и `universal`;
  - опционально собирает Android App Bundle (`.aab`) при ручном запуске (`build_aab = true`);
  - подписывает сборки ключом из GitHub Secrets (при отсутствии секретов создаёт временный ad-hoc ключ и добавляет предупреждение в описание релиза);
  - переименовывает файлы в `Hasuap-<tag>-<abi>.apk`, генерирует `SHA256SUMS.txt` и таблицу размеров/хэшей;
  - автоматически публикует **GitHub Release** и удаляет временный keystore после сборки.

### Запуск релиза по тегу

```bash
git tag v1.0.0
git push origin v1.0.0
```

При ручном запуске (`workflow_dispatch`) доступны параметры: `tag`, `prerelease`, `draft` и `build_aab`.

### Настройка GitHub Secrets

Перейдите в **Settings → Secrets and variables → Actions → New repository secret** и добавьте:

| Секрет | Обязателен | Описание |
| :--- | :---: | :--- |
| `KEYSTORE_BASE64` | Рекомендуется | Релизный `.jks` / `.p12` keystore, закодированный в Base64 (без переносов строк) |
| `STORE_PASSWORD` | Рекомендуется | Пароль хранилища ключей (`keystore`) |
| `KEY_PASSWORD` | Рекомендуется | Пароль приватного ключа |
| `KEY_ALIAS` | Нет | Алиас ключа, если он отличается от `upload` (workflow автоматически переименует алиас во временной копии) |
| `GOOGLE_SERVICES_JSON_BASE64` | Нет | Base64-содержимое `app/google-services.json` для облачной синхронизации Firebase |

> **Без секретов подписи** workflow всё равно завершится успешно, используя одноразовый ad-hoc keystore, однако такие релизы нельзя будет устанавливать поверх предыдущих версий без удаления приложения.

---

## Локальная сборка

### Требования
- **JDK 21** (например, Eclipse Temurin 21)
- **Android SDK** (`compileSdk 36`, build-tools и platform-tools)
- **Gradle 9.3.1** (через `./gradlew` или установленный `gradle`)

### 1. Создание ключа подписи

```bash
./scripts/generate-keystore.sh
```

Скрипт интерактивно создаст RSA-4096 PKCS12 keystore с алиасом `upload`, выставит права `600` и выведет готовые команды `base64` и `gh secret set` для загрузки в GitHub Actions.

### 2. Сборка всех ABI одной командой

```bash
# Релизные split APK + universal + SHA256SUMS.txt
export KEYSTORE_PATH="$PWD/my-upload-key.jks"
export STORE_PASSWORD="your-store-password"
export KEY_PASSWORD="your-key-password"
./scripts/build-release.sh v1.0.0

# Debug-сборка всех ABI (без релизного ключа)
./scripts/build-release.sh v1.0.0 --debug

# Релизные APK + App Bundle (.aab)
./scripts/build-release.sh v1.0.0 --aab
```

Готовые файлы, `SHA256SUMS.txt` и Markdown-описание релиза сохраняются в `dist/<tag>/`.

### 3. Прямые команды Gradle

```bash
# Обычная debug-сборка
./gradlew :app:assembleDebug

# Релизные split APK (arm64-v8a, armeabi-v7a, x86, x86_64, universal)
./gradlew :app:assembleRelease \
  -PsplitApks=true \
  -PreleaseVersionName=1.0.0 \
  -PreleaseVersionCode=10000

# Релизный App Bundle (.aab)
./gradlew :app:bundleRelease \
  -PsplitApks=false \
  -PreleaseVersionName=1.0.0 \
  -PreleaseVersionCode=10000
```

> **Сборка без `google-services.json`:** проект настроен с passthrough-стратегией для Google Services (`googleServices.missing.passthrough=true`), поэтому форки и локальные сборки компилируются даже при отсутствии `app/google-services.json` (облачная синхронизация в этом случае остаётся отключённой).

---

## Технологии и структура проекта

- **UI:** Jetpack Compose, Material Design 3, Dynamic Color, Edge-to-Edge, адаптивные раскладки.
- **Архитектура:** MVVM, Kotlin Coroutines & Flow, type-safe Navigation Compose.
- **Нативные ядра:** `net.clever-vpn:libbox-android:2.1.5` (`sing-box`), `dev.tfox.fluttervless:xray-android:26.11.9-protect1` (`Xray-core`).
- **Камера и QR:** CameraX + ML Kit / Android Photo Picker.
- **Сборка:** AGP 9.1.1, Gradle 9.3.1, Kotlin 2.4.21, Configuration Cache.

```text
.
├── .github/workflows/
│   ├── ci.yml                     # CI: debug APK + JVM-тесты
│   └── release.yml                # Авторелиз по тегу v* (4 ABI + universal + SHA256)
├── app/
│   ├── build.gradle.kts           # Opt-in ABI splits и проброс версии из Gradle properties
│   └── src/main/                  # Исходный код Kotlin, Compose UI, VPN-сервис и ресурсы
├── docs/
│   ├── GUIDE_RU.md                # Подробная инструкция по каждому пункту (RU)
│   ├── GUIDE_EN.md                # Complete User Guide (EN)
│   └── logo.svg                   # Векторный логотип для документации
├── scripts/
│   ├── build-release.sh           # Локальная сборка всех ABI и опционального AAB
│   ├── package-release-apks.sh    # Переименование APK, SHA256SUMS.txt и release notes
│   └── generate-keystore.sh       # Генератор релизного RSA-4096 keystore
├── gradle/
│   └── libs.versions.toml         # Version Catalog зависимостей
└── LICENSE                        # Уведомление о лицензии GPL-3.0-or-later
```

---

## Благодарности и лицензия

Проект использует и опирается на следующие open-source разработки:
- [sing-box](https://github.com/SagerNet/sing-box) и [libbox-android](https://github.com/clever-vpn/libbox-android)
- [Xray-core](https://github.com/XTLS/Xray-core) и `xray-android`

Распространяется под лицензией **GNU General Public License v3.0 or later (`GPL-3.0-or-later`)**. Подробности — в файле [LICENSE](LICENSE).
