<div align="center">

<img src="logo.svg" width="84" height="84" alt="Hasuap logo" />

# Hasuap Complete User Guide

**Detailed reference for every screen, feature, mode, and setting option.**  
[Русская версия](GUIDE_RU.md) · [GitHub Repository](https://github.com/Hasuap/Hasuap) · [Latest Releases](https://github.com/Hasuap/Hasuap/releases/latest)

</div>

---

## Table of Contents

1. [Quick Start and Dashboard](#quick-start-and-dashboard)
2. [Proxies Subscriptions and Subscription Pause](#proxies-subscriptions-and-subscription-pause)
3. [Profile Cloud HWID and Backups](#profile-cloud-hwid-and-backups)
   - [Local Mode and Google Cloud Sync](#local-mode-and-google-cloud-sync)
   - [HWID and Device Subscription Headers](#hwid-and-device-subscription-headers)
   - [Subscription User-Agent Header](#subscription-user-agent-header)
   - [Backups and Config Export ZIP JSON URI](#backups-and-config-export-zip-json-uri)
4. [Tuning Anti-DPI and Cloudflare WARP](#tuning-anti-dpi-and-cloudflare-warp)
   - [Quick Connection Presets](#quick-connection-presets)
   - [TLS Fragmentation and Record Fragment](#tls-fragmentation-and-record-fragment)
   - [Mixed-Case SNI and TLS Padding](#mixed-case-sni-and-tls-padding)
   - [uTLS Fingerprint ALPN ECH and TCP Mux](#utls-fingerprint-alpn-ech-and-tcp-mux)
   - [Cloudflare WARP Endpoint Scanner and Noise](#cloudflare-warp-endpoint-scanner-and-noise)
5. [Auto-Select Rules and Auto-Ping](#auto-select-rules-and-auto-ping)
   - [Node Selection Mode Auto Fallback Manual](#node-selection-mode-auto-fallback-manual)
   - [Auto-Select Strategy Default Hiddify Fastest](#auto-select-strategy-default-hiddify-fastest)
   - [Service-Targeted Auto-Select](#service-targeted-auto-select)
   - [Probe on Connect UrlTest URL and Auto-Ping](#probe-on-connect-urltest-url-and-auto-ping)
   - [Switch Thresholds Priorities Regions and Exclusions](#switch-thresholds-priorities-regions-and-exclusions)
6. [Core Network and Diagnostics](#core-network-and-diagnostics)
   - [Proxy Core Engine and RAM Memory Limit](#proxy-core-engine-and-ram-memory-limit)
   - [Remote DNS Direct DNS and FakeIP](#remote-dns-direct-dns-and-fakeip)
   - [TUN Stack MTU and IPv6 Mode](#tun-stack-mtu-and-ipv6-mode)
   - [Live Logs and JSON Config Inspector](#live-logs-and-json-config-inspector)
7. [Tunnel Stability Stealth and Root](#tunnel-stability-stealth-and-root)
   - [Connection Mode TUN vs Proxy and Local Port](#connection-mode-tun-vs-proxy-and-local-port)
   - [Drop Detection Traffic Collapse Check and Watchdog](#drop-detection-traffic-collapse-check-and-watchdog)
   - [Background Battery Exemption WakeLock and Swipe Keep-Alive](#background-battery-exemption-wakelock-and-swipe-keep-alive)
   - [Root Tools and System Root Proxy iptables](#root-tools-and-system-root-proxy-iptables)
8. [Routing and Split-Tunneling](#routing-and-split-tunneling)
   - [Quick Routing Flags](#quick-routing-flags)
   - [Custom Routing Rules](#custom-routing-rules)
   - [Proxied Apps Split-Tunneling](#proxied-apps-split-tunneling)
9. [Appearance Themes and Interface Privacy](#appearance-themes-and-interface-privacy)
   - [Language Theme Mode Color Palettes and Material You](#language-theme-mode-color-palettes-and-material-you)
   - [New Year Theme Layer Over Any Palette](#new-year-theme-layer-over-any-palette)
   - [Dashboard Tiles and Android Quick Settings](#dashboard-tiles-and-android-quick-settings)
   - [Interface Privacy and Discreet Notification](#interface-privacy-and-discreet-notification)

---

## Quick Start and Dashboard

The **Home** screen provides instant daily controls:

- **Connect / Pause / Disconnect Button** — starts the tunnel in your active mode (`TUN`, `Proxy`, or `Root Proxy`). While connected:
  - **Pause** (on the dashboard or directly inside the VPN notification shade) suspends traffic temporarily without discarding your session or active server choice. Tap **Resume** to bring the tunnel back immediately.
  - **Disconnect** cleanly shuts down the VPN service or Root Proxy.
- **Selection Mode Switcher:**
  - **Auto** — continuously picks the lowest-latency reachable server inside the core.
  - **Fallback** — stays pinned to the primary node and switches only when it fails.
  - **Manual** — locks the tunnel to a single chosen node.
  - **Pure WARP** — routes directly via built-in Cloudflare WARP.
- **Active Subscription Filter** — pick a specific subscription (or **All active**) on the dashboard to limit which nodes are eligible for Auto-Select and connection. Paused subscriptions are automatically skipped.
- **Live Speed & Health Card** — displays real-time download/upload throughput (RX/TX), session totals, and tunnel health badges (`Checking tunnel`, `Possible drop`, `Reconnecting`).
- **Quick Setup & Service Checks** — one-tap toggle tiles (`Bypass Region`, `Block Ads`, `Block QUIC`, `TLS Fragment`, `WARP`) and real reachability probes for YouTube, Telegram, Discord, ChatGPT, Instagram, Steam, and custom URLs.

---

## Proxies Subscriptions and Subscription Pause

On the **Proxies** tab you manage servers and subscriptions:

- **Import Methods:**
  - **Clipboard** — paste `vless://`, `vmess://`, `trojan://`, `ss://`, `hy2://`, `wg://`, a subscription URL, or Base64 config text.
  - **QR Scanner (CameraX)** — scan configuration QR codes with your camera.
  - **QR from Gallery (Photo Picker)** — decode a QR screenshot without granting broad storage permissions.
  - **Manual Profile Editor** — create or edit any node field (host, port, UUID/password, SNI, transport `ws`/`grpc`/`xhttp`/`tcp`, Reality public key, Short ID, uTLS).
  - **File Import** — load `sing-box` `.json`, URI lists, or full Hasuap `.zip` backups.
- **Subscription Management:**
  - **Subscription Picker Chips** — focus the server list on a single subscription or view all active nodes together.
  - **Pause / Resume a Subscription** — pause any subscription inside the subscription manager card. Nodes belonging to a paused subscription stay saved with their stars and settings, but are completely excluded from connect, auto-select, and background ping until unpaused.
  - **Edit & Refresh** — rename a subscription, update its URL, configure auto-refresh intervals, and inspect remaining quota/expiry parsed from `Subscription-Userinfo`.
- **Node Priority Controls:**
  - **Star `★` (Favorite)** — pins important servers higher and prioritizes them during Auto-Select.
  - **Down Arrow `↓` (Demote)** — lowers a congested or metered server so Auto-Select only uses it as a last resort.
  - **Latency & Speed Tests** — measure TCP/URL ping across active nodes or run a real HTTP download throughput benchmark.

---

## Profile Cloud HWID and Backups

### Local Mode and Google Cloud Sync

- **Location:** `Settings → Account & Cloud Sync`
- **Default:** Local mode (signed out)
- **How it works:** By default every profile, subscription, routing rule, and preference stays strictly on your device. Signing in with Google (Jetpack Credential Manager + Firebase Auth) enables per-user Cloud Firestore synchronization (`users/{uid}`) across devices and offers one-tap migration of existing local profiles.
- **When to use:** Stay in local mode for zero cloud footprint. Sign in when syncing across multiple devices or preparing for a device upgrade.

### HWID and Device Subscription Headers

- **Location:** `Settings → Device Headers & HWID`
- **Default:** Disabled
- **How it works:** Attaches `x-hwid`, `x-device-os`, `x-ver-os`, `x-device-model`, and `x-device-locale` HTTP headers when updating subscriptions. The `x-hwid` value is a random app-scoped UUID — Hasuap never reads permanent hardware identifiers such as IMEI or MAC address — and you can regenerate it anytime via **Reset HWID**.
- **When to use:** Enable only if your subscription panel (Marzban, 3x-ui, Remnawave) requires device binding or enforces per-device slot limits.

### Subscription User-Agent Header

- **Location:** `Settings → Device Headers & HWID`
- **Default:** `Hasuap` (presets available: `HiddifyNext`, `Happ`, `sing-box`, `v2rayNG`, or custom)
- **How it works:** Controls the `User-Agent` string sent while downloading remote subscription URLs.
- **When to use:** Some servers tailor returned config formats or reject unknown clients depending on `User-Agent`. Switch to `HiddifyNext` or `v2rayNG` if a subscription URL returns empty or incompatible data.

### Backups and Config Export ZIP JSON URI

- **Location:** `Settings → Backups & Config Export`
- **Default:** Prompts `Merge` or `Replace` on import
- **How it works:**
  - **Full ZIP Backup** — bundles servers, subscriptions, custom routing rules, split-tunnel apps, and tuning settings into one portable archive.
  - **sing-box JSON** — exports the compiled core configuration for desktop or router debugging.
  - **URI / Base64 List** — exports plain or Base64 node links for easy sharing across apps.
- **When to use:** Always export a ZIP snapshot before wiping the app, flashing a ROM, or overhauling routing rules.

---

## Tuning Anti-DPI and Cloudflare WARP

### Quick Connection Presets

- **Location:** `Settings → Connection Tuning & WARP → Presets`
- **Default:** Balanced
- **Included Presets:**
  1. **Balanced** — anti-DPI tricks disabled for lowest overhead and highest reliability.
  2. **Anti-DPI** — enables TLS fragmentation (`10–30` bytes, `10–20` ms pause) to bypass SNI inspection.
  3. **WARP-Chain** — pairs your upstream proxy with Cloudflare WARP.
  4. **Regional** — bypasses LAN and domestic sites while tunneling international destinations.
  5. **Global** — routes everything through the tunnel and blocks QUIC.
- **When to use:** Start with **Balanced**. Switch to **Anti-DPI** if TLS handshakes hang or drop immediately after connect.

### TLS Fragmentation and Record Fragment

- **Location:** `Settings → Connection Tuning & WARP → TLS & Anti-DPI`
- **Default:** Disabled
- **How it works:**
  - **TLS Fragment** splits outbound `ClientHello` packets into small TCP chunks (e.g., `10–30` bytes separated by `10–20` ms) so passive DPI cannot read the SNI field in a single packet.
  - **Record Fragment** splits the payload further at the TLS record layer.
- **When to use:** Enable when experiencing SNI-based throttling or immediate handshake resets. Keep off on unthrottled networks to avoid extra handshake latency.

### Mixed-Case SNI and TLS Padding

- **Location:** `Settings → Connection Tuning & WARP → TLS & Anti-DPI`
- **Default:** Disabled
- **How it works:**
  - **Mixed-case SNI** randomizes domain casing (`wWw.YoUtUbE.cOm`) to evade literal case-sensitive DPI rules.
  - **TLS Padding** appends random byte padding (`100–200` bytes) to mask handshake packet sizes.
- **When to use:** Useful alongside fragmentation under strict inspection. Disable Mixed-case SNI if an upstream CDN rejects uppercase letters in SNI.

### uTLS Fingerprint ALPN ECH and TCP Mux

- **Location:** `Settings → Connection Tuning & WARP → TLS & Anti-DPI`
- **Default:** `uTLS: chrome` · `ALPN: node default` · `ECH / Mux / Brutal: Off`
- **How it works:**
  - **uTLS Fingerprint** mimics real browser TLS ClientHello signatures (`chrome`, `firefox`, `safari`, `ios`, `edge`, `random`).
  - **ALPN** overrides negotiated application protocols (`h2, http/1.1`).
  - **ECH** encrypts the ClientHello SNI when an `ECHConfig` is supplied.
  - **TCP Mux (`h2mux` / `smux` / `yamux`)** pools concurrent requests inside fewer TCP connections; **TCP Brutal** enforces target bandwidth pacing on Brutal-capable servers.
- **When to use:** Keep `uTLS: chrome` (or `random`). Leave Mux off for `VLESS Reality + Vision`, and enable ECH/Brutal only if your server explicitly supports them.

### Cloudflare WARP Endpoint Scanner and Noise

- **Location:** `Settings → Connection Tuning & WARP → WARP`
- **Default:** Disabled
- **How it works:**
  - **Auto-Registration** generates free Cloudflare WireGuard credentials in one tap (or accepts a WARP+ license key).
  - **Endpoint Scanner** tests Cloudflare IP ranges (`162.159.x.x`, `188.114.x.x`) and picks the lowest-latency clean endpoint.
  - **Chain Modes:** `Direct WARP`, `Proxy → WARP` (clean Cloudflare exit IP, eliminates most captchas), `WARP → Proxy` (obscures direct proxy IP), and `WARP-in-WARP`.
  - **WARP Noise (`m1–m6`)** prepends randomized UDP packets before WireGuard handshakes to bypass protocol fingerprinting.
- **When to use:** Use `Proxy → WARP` to stop endless Cloudflare/Google captchas, or `WARP → Proxy` with Noise if your proxy server's direct IP is blocked.

---

## Auto-Select Rules and Auto-Ping

### Node Selection Mode Auto Fallback Manual

- **Location:** `Dashboard` and `Settings → Auto-Select & Auto-Ping`
- **Default:** Chosen on the Dashboard
- **Modes:**
  - **Auto (UrlTest)** — continuously tracks server health and shifts to the fastest available node.
  - **Fallback** — stays on your primary server and switches only when the primary becomes unreachable.
  - **Manual** — pins strictly to your selected server.
  - **Pure WARP** — connects directly through built-in WARP.
- **When to use:** Choose **Fallback** or **Manual** for video calls, banking, or gaming; choose **Auto** for effortless speed across multi-node subscriptions.

### Auto-Select Strategy Default Hiddify Fastest

- **Location:** `Settings → Auto-Select & Auto-Ping`
- **Default:** Default
- **Strategies:**
  1. **Default** — selects the lowest-latency eligible server respecting Favorites `★`, Demoted `↓`, and preferred regions.
  2. **Hiddify** — applies smoother switch hysteresis and stricter filtering of subscription info rows.
  3. **Fastest (Download Throughput)** — runs real HTTP download speed tests through candidate nodes and chooses the highest Mbps server.
- **When to use:** Use **Default** or **Hiddify** for instant connects; switch to **Fastest** when servers report low ping but have throttled bandwidth.

### Service-Targeted Auto-Select

- **Location:** `Dashboard (Quick Setup / Service Checks)` or `Settings → Auto-Select & Auto-Ping`
- **Default:** Disabled
- **How it works:** Instead of testing generic `generate_204`, Hasuap checks actual reachability and geo-unblocking of a chosen service (YouTube, Discord, Instagram, ChatGPT, Gemini, or a custom URL) through each server and picks the fastest node where that service truly works.
- **When to use:** Ideal when a platform blocks certain server countries and you only want working exit locations.

### Probe on Connect UrlTest URL and Auto-Ping

- **Location:** `Settings → Auto-Select & Auto-Ping`
- **Default:** Probe on connect: On · UrlTest: `https://www.gstatic.com/generate_204` (`300s`) · Background Auto-Ping: `5 min`
- **How it works:**
  - **Auto-probe on connect** refreshes latency right before launching the tunnel so dead nodes are skipped upfront.
  - **UrlTest URL & interval** configures sing-box's internal health-check probe.
  - **Background Auto-Ping** periodically updates latency badges in your active server list while disconnected.
- **When to use:** Increase Auto-Ping interval (or turn it off) on large 100+ node subscriptions to conserve battery.

### Switch Thresholds Priorities Regions and Exclusions

- **Location:** `Settings → Auto-Select & Auto-Ping`
- **Default:** UrlTest tolerance: `50 ms` · Fallback timeout: `300 ms` · Prefer Favorites: On
- **Parameters:**
  - **UrlTest Tolerance** avoids rapid flip-flopping between nodes whose ping differs by only a few milliseconds.
  - **Prefer Favorites `★`** keeps starred nodes in primary rotation whenever at least one is reachable.
  - **Sort Fallback by Latency** orders backup nodes fastest-first instead of list order.
  - **Interrupt Connections on Switch** closes lingering sockets when changing nodes so active apps immediately move to the new route.
  - **Preferred Regions / Tags** prioritizes tags/countries such as `NL, DE, FI`.
  - **Exclusion Keywords** ignores non-server subscription banner lines (`info, expire, traffic`).

---

## Core Network and Diagnostics

### Proxy Core Engine and RAM Memory Limit

- **Location:** `Settings → Core & Network`
- **Default:** `Auto` · Core Memory Limit: `On`
- **How it works:** Hasuap bundles both native `sing-box (libbox)` and `Xray-core`. In **Auto** mode, `xHTTP / SplitHTTP` nodes run on `Xray-core` while all other protocols (`VLESS`, `VMess`, `Trojan`, `Shadowsocks`, `Hysteria2`, `WireGuard`, `WARP` chains) run on `sing-box`.
- **Core Memory Limit** activates aggressive Go runtime garbage collection so the background tunnel stays lean and avoids Android low-memory kills.
- **When to use:** Keep **Auto** and **Memory Limit: On** for maximum protocol compatibility and stability.

### Remote DNS Direct DNS and FakeIP

- **Location:** `Settings → Core & Network`
- **Default:** Remote DNS: `https://1.1.1.1/dns-query` · Direct DNS: `local` · FakeIP: `On`
- **How it works:**
  - **Remote DNS** resolves tunneled domains inside encrypted DoH/DoT queries over the VPN so your ISP never logs DNS requests.
  - **Direct DNS** resolves bypassed domains locally.
  - **FakeIP** returns fast virtual `198.18.x.x` addresses locally so domain-based routing matches immediately with zero extra DNS round-trip.
- **When to use:** Keep FakeIP enabled for faster browsing and exact domain rules. Disable FakeIP only if you use tools (like `ping` or nested tunnels) that require real resolved IPs.

### TUN Stack MTU and IPv6 Mode

- **Location:** `Settings → Core & Network`
- **Default:** Stack: `Mixed` · MTU: `9000` · IPv6: `prefer_ipv4`
- **Parameters:**
  - **TUN Stack:** `Mixed` (kernel system TCP + userspace gVisor UDP), `gVisor` (full userspace isolation), or `System` (highest raw speed on compatible kernels).
  - **MTU:** Maximum packet frame size on the TUN adapter.
  - **IPv6 Mode:** `prefer_ipv4`, `ipv4_only`, `prefer_ipv6`, or `disable`.
- **When to use:** If images stall or VoIP calls drop on cellular LTE/5G, try lowering MTU to `1280–1420` and setting `ipv4_only` or switching the stack to `gVisor`.

### Live Logs and JSON Config Inspector

- **Location:** `Settings → Diagnostics & About → Live Logs / JSON Inspector`
- **Default:** Real-time stream
- **How it works:**
  - **Live Logs** displays connection transitions, TLS handshake errors, watchdog & sudden traffic-drop triggers, and `sing-box`/`Xray` output with instant search and `.txt` export.
  - **JSON Inspector** lets you inspect and export the exact compiled `sing-box` configuration before or during a run.

---

## Tunnel Stability Stealth and Root

### Connection Mode TUN vs Proxy and Local Port

- **Location:** `Settings → Tunnel, Stability & Privacy`
- **Default:** `TUN` · Port `2080` · Allow LAN: `Off`
- **How it works:**
  - **TUN (VPN)** creates a device-wide Android VPN interface respecting split-tunnel rules.
  - **Proxy** starts a local HTTP/SOCKS5 server on `127.0.0.1:<port>` with no Android `VpnService` and no status bar key icon. Enabling **Allow LAN** binds `0.0.0.0:<port>` so laptops, consoles, or TVs on your Wi-Fi can route through your phone.

### Drop Detection Traffic Collapse Check and Watchdog

- **Location:** `Settings → Tunnel, Stability & Privacy`
- **Default:** Enabled · Interval: `25 sec` · Auto-Reconnect: `On`
- **How it works:** Two-stage protection keeps your tunnel alive:
  1. **Periodic Watchdog** checks core process health and tunnel reachability every `N` seconds, resetting stalled sockets first and restarting/switching nodes on confirmed failure.
  2. **Instant Traffic Collapse Trigger** monitors live download speed (`RX`) every second. If active throughput (`~100+ KB/s`) suddenly collapses near zero (`≤ 2 KB/s` for consecutive ticks or a >96% drop) without an intentional pause, Hasuap **does not wait** for the 25-second timer and immediately runs an out-of-band tunnel health check — recovering instantly from silent ISP drops while leaving normal idle pauses untouched.
- **When to use:** Keep enabled for seamless recovery across Wi-Fi ↔ LTE switches, elevators, and subway dead zones.

### Background Battery Exemption WakeLock and Swipe Keep-Alive

- **Location:** `Settings → Tunnel, Stability & Privacy`
- **Default:** Battery exemption requested on first launch · Keep Alive on Swipe: `On` · WakeLock: `Off`
- **Options:**
  - **Unrestricted Battery Usage** prevents Android Doze from suspending VPN sockets when the screen turns off.
  - **Keep Alive on Swipe** preserves the background service when swiping Hasuap out of Recents.
  - **Partial WakeLock** holds a lightweight CPU lock while connected. Enable only on aggressive OEM skins (MIUI / HyperOS / ColorOS) that terminate background VPNs during deep sleep.

### Root Tools and System Root Proxy iptables

- **Location:** `Settings → Tunnel, Stability & Privacy → Root Tools` *(requires `su`)*
- **Default:** Disabled
- **Features:**
  - **System Root Proxy (`iptables NAT REDIRECT`)** intercepts outbound TCP and DNS transparently at the kernel level with no Android `VpnService` and no VPN key icon, while honoring your **Proxied Apps** whitelist/blacklist by Linux UID. Includes an emergency **Reset iptables** recovery button.
  - **Hide VPN Icon** removes the VPN key indicator from the status bar via `icon_blacklist`.
  - **Anti-Kill (Doze + AppOps + OOM)** exempts the package from Doze, grants background AppOps, and sets `oom_score_adj = -900`.
- **When to use:** Only on rooted devices needing transparent proxying or when specific apps refuse to run while Android's `VpnService` is active.

---

## Routing and Split-Tunneling

### Quick Routing Flags

- **Location:** `Settings → Routing Rules`
- **Default:** Bypass LAN: `On` · Block QUIC: `On` · Bypass Region, AdBlock, Global Proxy: `Off`
- **Options:**
  - **Bypass LAN** sends local routers, printers, and private subnets direct.
  - **Bypass Region / Domestic Sites** sends `.ru`/local domains direct for full speed with banking and government apps.
  - **Block Ads** drops known ad and tracker domains via `geosite`.
  - **Block QUIC (`UDP/443`)** forces browsers and media apps onto TCP/TLS instead of throttled QUIC.
  - **Global Proxy** routes all non-technical traffic through the VPN.

### Custom Routing Rules

- **Location:** `Settings → Routing Rules → Custom Rules`
- **Default:** Empty
- **How it works:** Add explicit `PROXY`, `DIRECT`, or `BLOCK` overrides by exact domain (`example.com`), domain suffix (`.openai.com`), keyword, IP/CIDR range, or process name.
- **When to use:** Pin specific sites directly when they dislike VPN IPs, or force blocked mirrors through `PROXY`.

### Proxied Apps Split-Tunneling

- **Location:** `Settings → Proxied Apps`
- **Default:** All apps via VPN
- **Modes:**
  1. **All apps** — routes every installed app through the tunnel.
  2. **Bypass selected** — tunnels everything except checked apps (recommended for banking, taxi, delivery, and local multiplayer games).
  3. **Only selected** — tunnels strictly the apps you pick (e.g., browser and messenger only).
- **Note:** Per-app selection works identically in both standard **TUN VPN** and **System Root Proxy** modes, including optional system package visibility.

---

## Appearance Themes and Interface Privacy

### Language Theme Mode Color Palettes and Material You

- **Location:** `Settings → Appearance & Tiles`
- **Default:** System language · System brightness · Material You / Emerald Jade
- **Features:**
  - **Interface Language:** Instant switch between English and Russian across UI and built-in Settings Guide.
  - **Theme Mode:** System, Light, or Dark.
  - **7 Color Palettes** (all verified for high WCAG text contrast in both light and dark modes):
    - **Emerald Jade**, **Indigo Dusk**, **Sunset Amber**, **Sakura Rose**, **Ocean Teal**;
    - **AMOLED Midnight** — true `#000000` black surfaces for OLED battery savings;
    - **Liquid Glass** — animated refractive aurora backdrop with frosted translucent cards, specular glass rims, and transparent chrome.
  - **Material You (Android 12+)** — adapts colors dynamically to your system wallpaper.

### New Year Theme Layer Over Any Palette

- **Location:** `Settings → Appearance & Tiles → New Year Theme`
- **Default:** Disabled
- **How it works:** An **independent festive overlay** that composes seamlessly on top of any chosen palette — Material You, AMOLED Midnight, Liquid Glass, Light or Dark mode:
  - Draws animated warm twinkling fairy lights anchored at the very top starting inside the system status bar.
  - Renders ambient background snowfall whose snowflakes **scroll naturally with page scrolling** without obscuring text.
  - Adds subtle frost-gold rims on cards and festive ornaments around the connect button while preserving your palette's colors and legibility.

### Dashboard Tiles and Android Quick Settings

- **Location:** `Settings → Appearance & Tiles`
- **Default:** Standard quick switches & popular services
- **Features:**
  - **Dashboard Tile Editor** — hide, reorder, or add custom service reachability checks directly to the Home screen.
  - **Android Quick Settings Tile** — pin a one-tap Hasuap VPN toggle into Android's notification shade (one-tap native prompt on Android 13+).

### Interface Privacy and Discreet Notification

- **Location:** `Settings → Tunnel, Stability & Privacy`
- **Default:** Disabled
- **Privacy Controls:**
  - **Exclude from Recents** hides Hasuap from Android's Recent Apps switcher.
  - **Block Screenshots (`FLAG_SECURE`)** blocks screen captures, screen recording, and task-switcher thumbnails.
  - **Discreet Notification** masks active server names and moves the persistent VPN notification to a quiet/silent channel while retaining Pause/Resume/Disconnect controls.

---

Found an issue or want to contribute? Open an Issue or Pull Request at **[Hasuap/Hasuap](https://github.com/Hasuap/Hasuap)**.
