# No Start-Stop

By Lleïr Borràs.

<img src="res/mipmap-xxxhdpi/ic_launcher.png" alt="App icon" width="96" align="right">

Android app for Topway head units (TS18 and similar) that switches the PSA engine stop-start feature off through the Raise CAN box, the same way the built-in "Original Car" settings app does.

Built for a Citroën Jumpy (2015–23) with CAN box setting `02: Raise` / `96: PSA Peugeot Citroen`, and tested on a real Jumpy head unit (Android 10). See [Status](#status).

The Jumpy shares its platform and electronics with these vans, so the app should work on them with the same head unit and CAN box setting. None of them has been tested:

| Brand | Van | Passenger version |
|---|---|---|
| Citroën | Jumpy / Dispatch | SpaceTourer |
| Peugeot | Expert | Traveller |
| Opel / Vauxhall | Vivaro (2019 on) | Zafira Life / Vivaro Life |
| Toyota | ProAce (2016 on) | ProAce Verso |
| Fiat | Scudo (2022 on) | Ulysse |

## Why

On recent Euro 6 versions of these vans the physical stop-start button is gone, and the plug-in modules that used to press it for you no longer work. Stop-start comes back on at every engine start, so the only way left is to go through the touchscreen menu on every trip. This app does that step for you, from one button or by itself when the engine starts.

It changes nothing in the car: no ECU reflash, no coding, no wiring. It sends the same command the car's own settings menu sends. Turn the automatic option off or uninstall the app and the van behaves exactly as it left the factory, for example for an inspection.

![Main screen during a drive, after the automatic switch: stop-start off (assumed)](docs/main.png)

![After a tap: switch sent, the screen shows ON, the state that switch implies](docs/sent.png)

The screenshots are from an emulator at 1920x720 with a simulated PSA car behind a Raise CAN box: the main screen during a drive, after **Switch off at engine start** sent its switch, and the same screen right after a tap switched it back on. On a device without the Topway framework the header says **NOT CONNECTED**, the symbol is dimmed, the button is grey and sends nothing, and a red panel says what to try:

![No link to the car](docs/unreachable.png)

While the state is unknown, **Started** and **Stopped** set it by hand from what the instrument cluster shows:

![Unknown state with the Started and Stopped buttons](docs/set-by-hand.png)

In split screen the same screen is one scrolling column:

![Split screen: one column](docs/split.png)

In builds that can share diagnostics, the diagnostics line at the top of the Log screen (**Settings** → **Show log**) shows when log lines are being sent:

![Diagnostics line: sending 3 lines](docs/diagnostics.png)

A backlog stored while offline goes out in several requests, and a thin rule above the line fills as they go. When a send fails it shows how many lines, and from how many days when more than one, are stored for the next try. Only this one also shows at the bottom of the main screen:

![Diagnostics line: send failed, 5 lines waiting](docs/waiting.png)

**Help** (the "?" in the header) opens a screen that explains each control, the panel, the diagnostics line, the log, updates and what to check when something is wrong:

![Help screen](docs/help.png)

**Settings** (the gear in the header) holds every switch, in groups with the most used first:

![Settings on a stable release: the CAN box, background start, updates, data and the beta switches](docs/settings.png)

![Settings scrolled: the update checks and the beta program](docs/settings-updates.png)

## Languages

The app speaks English, Catalan (Català), Spanish (Español), French (Français), German (Deutsch), Italian (Italiano) and Portuguese (Português). By default it follows the head unit's language, and uses English for any other. **Language** in **Settings**, under **LANGUAGE**, picks one instead: **System default**, then each language in its own name. A change applies at once: Settings and the main screen are rebuilt in the new language. The choice is kept across updates.

![The Language dropdown in Settings](docs/language.png)

Every screen, the Help, the dialogs and the notifications are translated. In Catalan, Spanish, French, Italian, Portuguese and German the screens call stop-start **Stop & Start**, as PSA cars do. Technical names (CAN, TWUtil, adb, PSA, Raise, FYT, Microntek), the app's name and the log stay as they are: the log is in English, since it is for diagnostics. The main screen in Catalan:

![The main screen in Catalan](docs/main-ca.png)

## What it does

- **Switch stop-start**: one button that sends one switch command to the car. The command is a toggle: each tap turns stop-start off if it was on, and on if it was off. Under its label it says what a tap does, "Turns it OFF" or "Turns it ON", except while the state is unknown or a switch is being sent. It is filled green whenever it can send, and grey when it cannot. While a tap waits for the car it says "Sending…" with an amber bar running along its bottom.
- **Hold the symbol**: touching and holding the stop-start symbol for 0.7 s sends the same switch as **Switch stop-start**, with the same checks; a thin circle fills around the symbol while you hold, and letting go early sends nothing. A short tap on the symbol does nothing. With TalkBack, the symbol's action "Switch stop-start" (double tap and hold) does the same.
- **Assumed state**: the car does not report whether stop-start is on or off, so the screen shows the state the app assumes, as a large stop-start symbol on a soft glow in the state's colour, with the word under it (beside it in split screen): **ON** (green), **OFF** (amber, the goal) or **UNKNOWN** (grey), in the colours the instrument cluster uses for its stop-start "A". The symbol is the "A" in a circular arrow: struck through for OFF, plain for ON, replaced by a dashed ring with "?" for UNKNOWN. Under OFF and ON a tag says where the state comes from: **ASSUMED** (amber outline), **FROM THE CAR** (green, [beta profiles](#what-it-does) that read it back) or **SENT** (grey: a tap's switch went out while the app did not follow the ignition, for example with **Switch off at engine start** off; the screen then shows OFF, the state that switch implies, until the next ignition off or a known state). Under the tag is the time of the last switch in this ignition cycle and how it was sent, for example "08:41 · automatic" or "08:41 · tap". A change of state crosses the symbol and the word over to the new one, and a switch sent brightens the glow once; nothing moves while nothing happens, and with Android's animations off it changes at once. One line above the button says what just happened or what to do. The instrument cluster shows a message when stop-start is switched off or on; look there to be sure. See [the assumed state](#the-assumed-stop-start-state).
- **What's wrong**: when something keeps stop-start from being switched off, a panel above the button names it and offers one fix, one problem at a time, the most pressing first: **Confirm your car first** (**Set up your car**), **This car is not supported** (**Change CAN box**), **Cannot reach the car** in red (**Try Beta: reach the car without adb**, which opens that switch in **Settings** and outlines it; **Help** when it is already on or the link failed some other way), **Switch not sent** in red after a tap that sent nothing (**Try again**), **Automatic switch failed** (**Switch now**), **Automatic switching is off** while the state is unknown (**Turn on**) and **Cannot see the ignition** (**Background start**, in **Settings**). Most panels also have a **Help** link to the part of the Help screen about them.
- **First start**: a new install opens a short guide before the main screen: what the app does, the [car setup](#car-setup) (its CAN box cards; **Next** only once a box is confirmed), **Switch off at engine start** (on by default) with an optional **Background start**, and, in builds that can share diagnostics, the [diagnostics](#diagnostics) question. **Back** goes one step back and **Skip** only passes the welcome and the automatic step. Left before **Done**, it opens again the next time the app is opened. An install that had already confirmed its CAN box never shows it.

  ![First start: what the app does](docs/first-run.png)
- **Help**: the "?" in the header opens a screen, readable with no network, that explains the stop-start symbol and its buttons, the panel, the first start, **Switch off at engine start**, **Background start** and how to check that it works, each state of the diagnostics line and what **Share diagnostics** sends (both only in builds that can share diagnostics), the log and where its file is, updates, and what to do about the Play Protect prompt, no link, no answer from the car and no switch at engine start. A **This head unit** card shows the app version, the Android version, the model, the display and whether background start is on.
- **Settings**: the gear in the header, next to **Help**. Its cards are grouped with the most used first, in two columns from 900 dp wide: **AUTOMATIC** (**Switch off at engine start**, **Background start**), **YOUR CAR** (what the head unit reports, the confirmed CAN box and **Change CAN box**, see [car setup](#car-setup)), **DIAGNOSTICS** (**Share diagnostics**, only in builds that can share diagnostics, **Show log** and **Record car data**), **UPDATES** (**Check for updates now**, **Check for updates automatically**, **Beta program**, see [beta program](#beta-program)), **BETA** (**Beta: reach the car without adb**, and in beta builds **Beta: guess the engine start**) and **LANGUAGE** (**Language**, a dropdown: **System default** or one of the app's languages, see [Languages](#languages)). The main screen keeps the symbol, **Switch stop-start**, **Switch off at engine start**, and the version and credit at the bottom.
- **Header**: the title, the link state as a coloured dot and label, then **Help** and **Settings** as round icon buttons: **CONNECTED TO CAR** (green), **CONNECTING…** (amber), **NOT CONNECTED** (red), **CAR NOT SUPPORTED** (amber) or **SET UP YOUR CAR ›** (amber; tap it to open the [car setup](#car-setup), or the first start until that is done).
- **Split screen**: in a window narrower than 900 dp the screen is one scrolling column: the header, a smaller symbol with the word, the tag and the time of the last switch beside it, the panel when there is one, the status line and **Switch stop-start**. Below the fold: **Car shows the other state** (or **Started** / **Stopped**), **Switch off at engine start**, then the version.
- **Started** / **Stopped**: shown while the state is UNKNOWN. Read the instrument cluster and tap **Started** if stop-start is on, **Stopped** if it is off. They carry the colours of the state they set: **Started** green like ON, **Stopped** amber like OFF. The screen then shows that state as ASSUMED and the status line says "Set by hand. Nothing sent to the car." Greyed out while **Switch off at engine start** is off or its background service has no link to the head unit, because then nothing would end the state at the next ignition off; while a panel shows, they are hidden then.
- **Car shows the other state**: the grey button under **Switch stop-start**. Tap it when the instrument cluster disagrees with the assumed state. It writes one line to the log with what led to the assumed state and flips the shown state. It sends nothing to the car. While the state is unknown, **Started** and **Stopped** take its place. It is greyed out, with a dashed edge, while a tap's command is being sent, while **Switch off at engine start** is sending ("Switching…"), and for 2 seconds after each report. The status line then says "Noted in the log. Nothing sent to the car.", or, past the daily limit of report lines, "Changed, but not logged: too many reports today. Nothing sent to the car."
- **Feedback**: a tap first asks the CAN box for a fresh status frame and picks the command from it, then sends. The button shows "Sending…" meanwhile, and the symbol turns white until the command goes out. The status line then says:
  - "Sent at HH:mm" once the CAN box echoes the command. When the command's bit is 0 the echo cannot confirm it, so this shows as soon as it is sent.
  - "No answer from the car." when the command was sent but not echoed within 3 seconds. Check the instrument cluster before tapping again: the switch may have worked.
  - "No answer from the car. Nothing sent." when no status frame came within 3 seconds, and "Could not send to the car. Nothing sent." when the head unit refused the command. The symbol flashes red and shakes, and the **Switch not sent** panel offers **Try again**.
  - "Not connected to the car. Nothing sent." for a tap while the header says "NOT CONNECTED".

  Taps are ignored while a command is pending, for 2 seconds after each command is sent, and while **Switch off at engine start** is sending ("Switching…"), so a double tap does not switch it straight back. When idle, the screen shows the last switch sent in the current ignition cycle under the tag, for example "08:41 · automatic", and the status line says "Switched off at engine start" for 4 seconds after an automatic switch. While the state is unknown, and so there is no tag, the line says "Sent at 08:41 (automatic)" instead.
- **Background start**: off by default; in **Settings**, under AUTOMATIC, with its On or Off, and in the first start. Tap it to open Android's notification access screen and switch on No Start-Stop there. Android then starts the app in the background when the head unit powers on, and again after the app was stopped, so **Switch off at engine start** can work when another app was on screen: it then sends after the next engine crank it sees. The app reads no notification; see [background start](#background-start).
- **Switch off at engine start**: off by default, on the main screen and in **Settings** under AUTOMATIC; the first start turns it on unless you switch it off or skip that step. When on, the app sends one switch command each time the car starts. The car turns stop-start on at every engine start, so one switch turns it off. See [how it works and its limits](#switch-off-at-engine-start-how-and-limits).
- **Record car data**: off by default. When on, the log also records the raw frames the CAN box passes on from the car, engine speed (rpm) and vehicle speed, battery voltage and the head unit's identity and configuration, to help find where the car reports the real stop-start state. This data may include vehicle details (for example the VIN, speed or position), so leave it off unless you are helping with that.
- **Mark actions**: in **Settings**, under **Record car data**, shown only while it is on. While you record, tap an action just before you do it (open a door, engage reverse, start the engine, the engine stopping by itself at a light…), then **Done** just after. The log gets `mark start: …` and `mark done: …` lines, so the car data around them can be matched to what you did. One action at a time; an action not marked done within 60 seconds, or still open when you leave the screen, ends with `mark not done: …`. While the screen cannot reach the car it says so in amber, nothing can be marked, and it tries again every 5 seconds. Turning the key off stops the head unit, so **Stop the engine** needs no **Done**. **Something else** takes a short note, which goes in the log like the rest. The screen keeps recording while it is shown. Each mark gives every frame id that used up its 20 lines 3 more, and the screen's frame lines 300 more, at most 3000 more in all, so the frames around a late action are still recorded.

![Mark actions while recording: one action started, Done counting the seconds](docs/mark-actions.png)
- **Log**: in **Settings** → **Show log**, the last 200 lines of the log file, newest at the bottom; lines about a failure or an error are amber, with an amber bar beside them. **Share** and **Save to Download** there take it off the head unit. The log holds the commands sent, the CAN box status frames, the CAN box function frame, what the automatic switch saw and did (ignition, engine starts, battery voltage), the assumed state, boot, screen, shutdown and network events, and any errors. See [Getting the log off the head unit](#getting-the-log-off-the-head-unit).
- **Check for updates now**: in **Settings**. Downloads and installs the latest release when you ask for it.
- **Check for updates automatically**: on by default. About once a day, and after a boot once there is a connection, the app checks for a new release and shows a notification. It never installs by itself. See [Updating from the app](#updating-from-the-app).
- **Beta: reach the car without adb**: off by default. For head units where the log shows `TWUtil unavailable`; the **Cannot reach the car** panel then opens it. Asks Android to stop hiding the vendor class `android.tw.john.TWUtil` from this app, so `adb shell settings put global hidden_api_policy 1` is not needed. Seen working on an Android 14 emulator; not tested on a head unit that needs it. Turning it on tries at once; turning it off takes effect the next time the app starts. A failure is logged as `beta: reach the car without adb failed: …`.
- **CAN box**: in the [car setup](#car-setup), opened from the header or with **Change CAN box** in **Settings**, a card for each CAN box the app can drive, with the one you picked last or, the first time, the one the head unit reports selected. A stable release lists only **PSA, Raise CAN box** (tagged TESTED), the one tested on a car, and **My car is not listed**. A beta build ([beta program](#beta-program)) or a local build lists the untested ones too, under **BETA · UNTESTED**, each tagged UNTESTED:
  - **Other Topway profiles**: The app drives the picked profile instead of the PSA Raise defaults: `96` PSA on Simple Soft, Binary or LuZheng; `114` VW MQB on Hiworld; `111` VW MQB on Raise; `274` Honda on Hiworld; `F91` GWM Haval on Raise. It sends that profile's own command, asks for and reads its readback frame (`car reports stop-start on/off` in the log), and sends no PSA bytes. **Switch off at engine start** always sends off, so a repeat changes nothing; a tap sends the opposite of what the car last reported, and the screen shows the state the car reports (tagged **FROM THE CAR**) instead of the assumed one. Commands and frames are read from the vendor builds (see [docs/vendor-profiles.md](docs/vendor-profiles.md)) and tested only on an emulator against a stand-in box. Left out: `11` (no readback), `880` Jeep (its two builds send opposite values for off), `964` (a button press with no readback), `F94` (no query for its readback, so a tap could wait for an answer that never comes). These are not in the list.
  - **PSA with a Raise CAN box on an FYT or Microntek head unit**: Reaches the CAN box through FYT / SYU (Teyes, Joying, Mekede, ATOTO) or Microntek MTCD/MTCE (Dasaita, Xtrons, Pumpkin) instead. Made for PSA with a Raise CAN box. When the head unit reports another car (FYT canbus id other than 339, Microntek CAN box type other than 50), the confirmed pick still sends and the log warns (`beta: FYT canbus id … is not PSA with a Raise box (339), sending anyway: the CAN box was confirmed`). An FYT unit sends nothing until it has reported its canbus id. The tap switch works. **Switch off at engine start** follows the ignition the head unit reports (FYT ACC, Microntek `carpower`). FYT also reports engine speed; the switch is sent once rpm is above 0, and again when rpm shows the engine started again after a switch (a stall, or a start after a guess). Microntek gives no engine speed, so without **Beta: guess the engine start** it never switches by itself and the log says so (`auto: no engine signal on this head unit, nothing sent; …`). Read from vendor firmware and tested only on an emulator against a stand-in service, never on such a head unit.
  - A CAN box other than the one the head unit reports shows an amber warning beside the buttons (above them on a narrow screen), with what it may do, and **Confirm** turns into **Use anyway**. Tapping it confirms that box; the log notes the mismatch (`car setup: confirmed … for profile 961, which it does not match`).
- **Beta: guess the engine start**: off by default, in beta and local builds only. For an FYT or Microntek CAN box only: where the head unit gives no engine speed (always on Microntek, on FYT until it has once reported rpm), the engine is taken as running 15 s after ignition on, which the log says (`engine running (assumed, 15 s after ignition on)`). A switch sent before the engine runs is undone by the engine start; on FYT the engine speed that follows sends it again.
- **Tried a beta setting or build?** Report what happened, good or bad, with the [beta report form](https://github.com/lleirborras/android-start-stop/issues/new?template=beta-report.yml). Leave **Record car data** off, or remove the VIN from the log, before pasting it.
- **Share diagnostics**: asked in the first start, with a switch to change it later. Sends the app's log lines to the developer. The diagnostics line on the Log screen, repeated under **Show log** in **Settings**, shows what it is doing: off, lines waiting, sending or sent. Only in builds made with a PostHog key, such as releases. See [Diagnostics](#diagnostics).

### Car setup

The app sends nothing to the car until you confirm its CAN box. It asks once after it is installed or updated, the van included (on a new install as a step of the first start), and the header says **SET UP YOUR CAR** until then (tap it to open the setup): the switch button is grey and **Switch off at engine start** sends nothing. The screen says what the head unit reports: the CAN box profile its vendor car app `com.tw.car` names (read only when it is a system app, or on a Topway unit, where it comes as a normal app, when it is signed with Topway's own certificate), or that it looks like an FYT or Microntek unit. When it asks again, an amber line says why, for example that the head unit changed since the last confirmation. Below it is one card per CAN box, with your last pick or, the first time, the box the head unit reports selected. The box the head unit reports, if this build offers it, comes first; when the head unit names it, it is tagged **MATCHES THIS HEAD UNIT** (see **CAN box** above for what each build lists). **My car is not listed** is always last. Tap a card to select it: a selected card gets a green edge and a check. **My car is not listed** sends nothing and shows CAR NOT SUPPORTED (its button reads **Confirm: send nothing**). A selected untested box has an amber border. A box that differs from what the head unit reports shows a short warning beside the buttons (above them on a narrow screen), and **Confirm** turns into **Use anyway**, which confirms it. The buttons stay at the bottom of the screen. **Not now** closes the screen, sends nothing and leaves SET UP YOUR CAR in the header. The pick is stored with what the head unit reported when you confirmed it, so the app asks again when the head unit's CAN setting changes (not when a box confirmed while the head unit named no profile now matches the profile it names), and when a stable release replaces a beta whose untested pick it does not offer. The log says why nothing was sent (`car setup: not confirmed, nothing will be sent`) and what was confirmed (`car setup: confirmed … for profile 961`). Change it later with **Change CAN box** in **Settings**, which opens the same cards; there **Not now** reads **Cancel** and keeps the box you had. The **YOUR CAR** group in **Settings** shows the confirmed box with its tags, or "Not confirmed" in amber and why.

![Car setup on a stable release, head unit set up for profile 961](docs/setup.png)

On a beta build the untested CAN boxes are listed too; a stable release lists only PSA with a Raise box and "not listed":

![The CAN box cards on a beta build, head unit set up for profile 111](docs/can-box-list.png)

A box that is not what the head unit reports shows a warning and **Use anyway**:

![PSA Raise on FYT picked on a Topway head unit set up for profile 111: warning and Use anyway](docs/can-box-mismatch.png)

There is no "keep it off" or lock option: the vendor app's "permanently closed" setting has no effect on this van, and stop-start is on again after every engine start whatever it is set to.

## Install from a USB pendrive

1. Download `nostartstop-vX.Y.Z.apk` from the [Releases](../../releases) page, or build it yourself (see [Build](#build)).
2. Copy the APK to a FAT32 or exFAT pendrive.
3. Plug the pendrive into the head unit's USB port.
4. Open the head unit's **APK Installer** app (or its file manager), pick the USB drive and tap the APK.
5. If Android asks, allow installing from unknown sources for that app, then tap **Install**.
6. Open **No Start-Stop** once from the app list. Android does not start an app that has never been opened, not even in the background. The first start walks you through your car's CAN box and the automatic switch.
7. Leave **Switch off at engine start** on if you want it sent automatically. Leave the app on screen when you switch the ignition off; see [the limits](#switch-off-at-engine-start-how-and-limits).

To update, install the new APK over the old one the same way. Release APKs all share one signing key, so they update each other. A locally built APK is signed with your own debug key: uninstall the old version before switching between a release and a local build.

### Beta versions

Betas are test builds of a change, published before it is released to everyone, to try it on a head unit first. They are on the same [Releases](../../releases) page, marked **Pre-release** and tagged `vX.Y.Z-beta.N` (for example `v0.21.0-beta.2`, the second beta of what became v0.21.0). The latest release at the top of the page is never a beta.

- **Get them from the app**: turn on **Beta program** in **Settings** → UPDATES. The update check and **Check for updates now** then offer betas as well as releases. See [beta program](#beta-program).
- **Install one by hand**: download `nostartstop-vX.Y.Z-beta.N.apk` from its pre-release and install it like any release (steps above). Betas are signed with the release key, so a beta installs over the release before it, and the release `vX.Y.Z` installs over its own betas.
- **Only the newest beta is worth trying.** A beta older than the latest release has nothing the release lacks, and Android will not install it over a newer version.
- **What a beta adds**: its release notes name the branch it was built from; the untested CAN boxes and the beta switches it offers are listed under [What it does](#what-it-does).
- **Going back**: turning **Beta program** off keeps the beta until the next release. To go back at once, uninstall the app and install the latest release; that clears its settings.
- **Tell us how it went** with the [beta report form](https://github.com/lleirborras/android-start-stop/issues/new?template=beta-report.yml).

## Updating from the app

With the head unit online (phone hotspot or Wi-Fi):

1. Open **Settings** and tap **Check for updates now**. It changes to **Install vX.Y.Z** if a newer release exists, or **Up to date**. If the automatic check already found one, it shows **Install vX.Y.Z** as soon as you open **Settings**.
2. Tap **Install vX.Y.Z**. The app downloads the APK and Android asks you to confirm the update.
3. The first time, Android says the app is not allowed to install unknown apps. Tap **Settings**, allow it for No Start-Stop, go back and tap **Install** again.
4. The app closes when the update finishes. Open it again; the new version is shown at the bottom of the main screen. Settings and the log are kept.

### Automatic check

With **Check for updates automatically** on (the default), Android runs a background check about once a day, after each boot and when you open the app, but only while there is a network connection, and at most once every 6 hours. It asks `api.github.com` for this repository's latest release; it sends nothing else. If a newer release exists, a silent notification says "Update vX.Y.Z available" (once per release), and tapping it opens the app. The check never downloads or installs anything: installing still needs your tap on **Install vX.Y.Z** and Android's confirmation. Each check writes one line to the log, for example `update check: up to date (v0.9.1)`, `update check: v0.9.2 available` or `update check failed: timed out` (a repeated failure is logged once). A check that finds no internet, often right after the network comes up and before it can look up names, writes no line. Failed checks are retried later by Android, not in a loop. Tapping the update card while Android reports no network shows **No internet** without trying.

Turn the switch off to stop all background update checks. **Check for updates now** keeps working.

### Beta program

With **Beta program** on, the update check and the button also offer test builds (GitHub pre-releases tagged `vX.Y.Z-beta.N`), so a change can be tried on a head unit before it is released to everyone. A beta always installs over the stable release it follows. Turning the switch off keeps the installed beta: Android does not let an app install an older version of itself, so the next stable release newer than the beta (`vX.Y.Z`, which comes after any `vX.Y.Z-beta.N`) is offered instead. To go back at once, uninstall the app and install the latest release; that clears its settings. On a beta the version at the bottom of the main screen reads like `v0.21.0 beta 3`.

Apart from that check and **Share diagnostics**, the app only uses the network when you tap the button: it asks `api.github.com` for the latest release and downloads the APK from `github.com`. Android refuses any APK that is not signed with the same key as the installed app, so a locally built (debug-signed) install cannot be updated this way.

## Switch off at engine start: how and limits

This was measured on the van's head unit. It does not reboot at each engine start: it sleeps at ignition off and wakes at ignition on, so Android's boot event rarely comes. At ignition off it reports power state 1 and stops the app a few seconds later. At ignition on it opens again the app that was on screen, and by the time it is awake the engine is usually already running. While the option is on, the app keeps a small background service running (with a silent notification) that listens to the head unit's power state and battery voltage.

A new ignition cycle starts when:

- the service starts after the head unit last reported ignition off (the app remembers this across the restart). This is the usual case; or
- the engine is started while the app is running: the head unit reports a crank (power state 9) and then 6 a few seconds later. This covers a quick ignition off and on, and a second engine start in the same drive; or
- the head unit reports that it wakes (power state 5) after it last reported ignition off, to a service that is still running. This is the case with [background start](#background-start): the service was started again before the head unit slept, so no start comes at ignition on, and a crank during the wake is not reported as a 9.

After that the app waits until a battery reading of 13.0 V or more arrives, at least 5 seconds have passed and no crank is in progress, and then sends one switch. After an engine start, readings from the crank count too. After an engine start, if the engine is not seen running within 3 minutes, nothing is sent. After an ignition on there is no time limit, since the app may be restarted while the head unit is still off; it waits until the engine runs or the ignition is reported off again. Power state 4, which the head unit reports a few seconds after ignition off as it goes to sleep, also counts as ignition off: on the van the head unit once restarted the app just after ignition off, which looked like an ignition on, and the 4 that followed dropped the waiting switch. Without battery readings nothing is sent. Each engine start gets its own switch, because the car turns stop-start back on every time; two crank ends less than 5 seconds apart count as one.

- On the van this sent the switch at every engine start tested (3 of 3), and the instrument cluster showed its "disabled" message each time.
- The app must be running after ignition on. That is known to happen when it was the app on screen at ignition off, because the head unit then reopens it. Whether the head unit also restarts the app, or its background service, when another app was on screen is not verified; if it does not, nothing is sent and stop-start stays on.
- It sends at most one switch per cycle, and none if you already switched from the screen in that cycle. An engine start after a switch, by tap or automatic, always starts a new cycle, because the engine start turned stop-start back on.
- A boot, a restart or an update of the app counts as ignition on only if the ignition was reported off before it and no switch was sent since, by the app or by a tap. Then stop-start is on, so if the engine is already running the app sends one switch, even late in a drive. Otherwise such a start sends nothing.
- A charger that holds the battery at 13.0 V or more with the engine off can make the app send one switch it should not.
- Broadcasts such as `ACC_ON` are only logged. Any app can send them, so they never start a cycle or cause a switch.
- If the link to the car does not come up within 30 seconds, nothing is sent.
- If the head unit refuses the command, nothing is sent and it is not retried until the next cycle. The main screen then shows the **Automatic switch failed** panel, with **Switch now**, until you switch from the screen.

## Background start

The head unit only reopens the app that was on screen at ignition off, and its wake broadcasts never reached this app on the van. So with another app on screen, such as the phone mirroring app, nothing starts No Start-Stop and no switch is sent.

Android itself starts every app that has notification access, at power on and again after the app was stopped. **Background start** uses that: the app declares a notification listener whose only job is to start the background service of **Switch off at engine start**. It asks for no notification, reads none and stores none. Turn it on or off in Android's notification access screen, which **Background start** in **Settings** opens.

- It does nothing while **Switch off at engine start** is off.
- A start by the listener never counts as ignition on by itself. Android binds the listener again seconds after the head unit stops the app at ignition off, so such a start says nothing about the ignition. A service started that way starts a cycle when the head unit reports its wake (power state 5), or at the next engine crank it sees (power state 9, then 6).
- Android 10 and older do not start notification listeners on low-memory devices. There a tap on the control says "This head unit does not allow a background start."
- On the van (Android 10) Android started the app again within seconds of the head unit stopping it at ignition off, and the service was still running at the next ignition on: the log shows `listener: connected, asleep … s since boot` and `watch: service started (by the notification listener)`. It then saw power state 5 and 6 but no crank, which is why the wake starts a cycle. A switch sent after such a wake, without the app on screen, is not verified on the van yet: the log then shows `power state 5`, `auto: ignition on, waiting for the engine to run` and `auto: engine running (… V), switching`. If Android starts the app only after the wake, the service sees neither the 5 nor a crank and nothing is sent until the app is opened.

## The assumed stop-start state

The car turns stop-start on at every engine start, and each switch command flips it. So the app assumes stop-start is on when a cycle starts (an ignition on or an engine start it noticed), and flips the assumed state for each switch it actually sent in that cycle, by a tap or automatically, and for each **Car shows the other state** tap. A switch sent during an engine crank counts for that engine start. The assumed state survives the app being stopped in the middle of a drive. It is only shown and logged; it does not decide whether anything is sent.

It needs **Switch off at engine start** on: only then does the app follow the ignition. It is unknown:

- until the app has seen a cycle start, for example after a reboot;
- from ignition off until the next cycle;
- while **Switch off at engine start** is off, and after it is turned off until the next cycle;
- when the background service could not start, gets no power messages from the head unit, or its link to the head unit goes silent, until the next cycle.

While it is unknown and the background service is following the ignition, **Started** and **Stopped** set it by hand to what the instrument cluster shows. Switches and reports flip it from there, and the next ignition off or engine start ends it like any other state.

It is not verified on the van yet. It is a model, not a reading from the car. It is wrong after a switch the car ignored (for example one sent with the engine off), after an engine start the app missed, or after a stop-start change made from the car's own menu. That is what **Car shows the other state** is for: the log line it writes shows what led to the mistake.

## Troubleshooting

- **Log shows `TWUtil unavailable`**: Android is blocking the vendor class for a non-system app. With adb: `adb shell settings put global hidden_api_policy 1`. Without adb: turn on **Beta: reach the car without adb**.
- **"NOT CONNECTED" and a grey button**: the app could not open the head unit's link to the car, usually the `TWUtil unavailable` case above. The **Cannot reach the car** panel shows, and in the `TWUtil unavailable` case its button opens **Beta: reach the car without adb**. Nothing is sent in this state.
- **Log shows `the car app names profile …: its stop-start command differs, nothing will be sent`**: the head unit is set up for a CAN box profile other than PSA with a Raise box (see [docs/vendor-profiles.md](docs/vendor-profiles.md)). The PSA command means something else there, so the app sends nothing and the header says CAR NOT SUPPORTED. Head units without the vendor car app, or with a profile not in that list, are not affected.
- **"No answer from the car."**: the command was sent but the CAN box did not echo it within 3 seconds. Check the instrument cluster before tapping again, since the switch may have worked, and the log for the `sent stop-start switch` line and its `rc`.
- **"No answer from the car. Nothing sent."**: the CAN box did not send a status frame within 3 seconds of the tap, so no command was sent. Wait for "CONNECTED TO CAR" and tap again.
- **The instrument cluster showed no message after a tap**: the command may not have changed bit 0 for the car, or the car ignored it. Wait 10 seconds, then tap once more and watch the cluster. If it still shows nothing, share the log: the `sent stop-start switch` and `status` lines around the tap show what happened.
- **Stop-start ends up on after a tap**: each tap flips it, so it was off before. Tap once more and check the instrument cluster message.
- **Switch off at engine start does nothing**: open the app once after installing, and leave it on screen when you switch the ignition off. Then check the log for `wake` and `auto:` lines after an engine start; without a `wake` line the app did not notice the ignition on or the engine start. `auto: battery …` lines show the voltages it saw while waiting.
- **Stop-start is on after an engine start with Switch off at engine start on**: the app probably was not running at that engine start, or the car ignored the switch. If the screen says **OFF** (ASSUMED), tap **Car shows the other state** first so the log records it. Then tap **Switch stop-start** once and share the log.
- **"UNKNOWN"** beside the stop-start symbol: the app has not seen the ignition come on or an engine start since the last ignition off or head unit reboot, the automatic switch is off, or the background service lost the head unit. Check the instrument cluster and tap **Started** or **Stopped**. See [the assumed state](#the-assumed-stop-start-state).
- **"This app may be harmful" when installing or updating**: Google Play Protect shows this for apps it does not know. The APK is not on Google Play, installs its own updates and starts at boot, which is what Play Protect flags. The release APK is signed (APK signature schemes v1 to v3) with the same key every time. Tap **Install anyway**. If an update stopped at the prompt (the log shows `install failed (3): INSTALL_FAILED_VERIFICATION_FAILURE`), tap **Install** again. To stop the prompt, turn off **Scan apps with Play Protect** in the Play Store's Play Protect settings on the head unit.

## Status

- Tested on a real Jumpy head unit (Android 10). The switch command works: every command that changes bit 0 flips stop-start, and the instrument cluster shows a message each time.
- **Switch off at engine start** works on the van: it switched stop-start off at each of 3 engine starts tested. Not verified: whether the head unit restarts the app's background service when another app was on screen at ignition off.
- The assumed stop-start state and **Car shows the other state** are not verified on the van yet.
- **Background start** is not verified on the van yet.
- The car's real stop-start state is not readable through the settings frame. The app logs the function frame (`function …` lines), a candidate for it, and with **Record car data** on the other CAN box frames (`frame …` lines) so it can be looked for.
- "Permanently closed" does nothing on this van.

## Diagnostics

The first start of a release build asks **Share the app's log with the developer?**, with **Share** and **Don't share**; an install that skipped the first start is asked in a dialog. Nothing is sent before you answer. If you choose **Share**, each line the app writes to its log is also sent to the developer's [PostHog](https://posthog.com) project, so problems can be diagnosed without copying the log file by hand. The **Share diagnostics** switch in **Settings** changes your answer at any time. With **Record car data** on, the log also holds raw car data that may include vehicle details. Lines are uploaded in batches, a few seconds after they are logged.

The diagnostics line at the top of the Log screen (**Settings** → **Show log**) shows what the app is doing with them, and the **Show log** row in **Settings** repeats its text. It is only there in builds that can share diagnostics. A failed send also shows at the bottom of the main screen, for example "Send failed, 30 lines waiting"; tap it to open **Settings**. Nothing else about diagnostics is on the main screen.

| Line | Dot | Meaning |
|---|---|---|
| `Diagnostics off` | grey ring | Sharing is off. Nothing is stored for sending and nothing is sent. |
| `Diagnostics on, nothing waiting` | green | Sharing is on. Nothing was sent since the app started. |
| `3 lines waiting to send` | grey | Lines are stored and go out in the next batch. |
| `Sending 3 lines…` | green, pulsing | A request to PostHog is on its way. |
| `Sending: 500 of 1240 lines` | green, pulsing | A backlog, for example older days stored while offline, goes out in requests of up to 500 lines. The rule above the line fills from left to right as they go. |
| `Sent 3 lines at 14:32` | green | The last batch went out. Shown for 8 seconds. |
| `All sent at 14:32` | green | Nothing is waiting; the time is that of the last batch. |
| `Send failed, 1240 lines from 3 days waiting` | amber | The last upload failed, for example with no network. The lines stay stored for the next try. The days are named when the lines are from more than one. |

What is sent with each line:

- the log line itself (the same text as in the log file: commands sent, CAN box status frames, the automatic switch, the assumed state, errors, boot activity);
- the app version, the Android SDK level and the head unit's model name;
- a random id created for this install, so lines from one head unit can be told apart. It is not tied to you or to the vehicle.

Always logged: the commands sent, the status (`status …`) and function (`function …`) frames from the CAN box, boot count and uptime, screen on/off, shutdown and network up/down. While **Switch off at engine start** is on, also the head unit's power state, wakes, battery voltage (`watch: battery …`), what the automatic switch did and the assumed state. The function frame is expected to hold only the car's feature flags, but that is not verified. Only logged while **Record car data** is on: `frame …`, `engine …`, `battery …` (from the screen), `unit id …` and `unit config …`, and the engine speed on `sent stop-start switch` lines. Those lines are only sent if **Share diagnostics** is on too. Switching **Record car data** off stops new lines; lines already in the log file stay there.

Nothing is sent while the switch is off. With it on, lines are kept in the app's private storage until they are sent, one file per day (UTC). Once a day is over its file is compressed. Together they are kept up to 5 MB or 30 files; past that the oldest days are deleted first. The current day may use at most 1 MB of that, so a burst of lines drops its own oldest lines instead of older days. They are sent the next time a line is logged with a connection, or by the background job that Android runs once there is a network after a boot, when the app is opened and about once a day (logged as `diagnostics: sent N queued lines`). The current day goes first, then the older days from oldest to newest, up to 500 lines per request and 20 requests at a time; the rest waits for the next send. After a failed upload, new lines wait 1 minute before the next try, doubling up to 15 minutes; the background job always tries. That job runs for this alone when **Check for updates automatically** is off. Switching it off discards anything not sent yet and forgets the random id, so switching it on again starts with a new one.

The switch only appears in builds made with a PostHog key. Release builds get it from the repository variables `POSTHOG_KEY` and `POSTHOG_HOST`; a local build has no key unless you set those environment variables for `build.sh`. The key is a public, write-only project key.

## Getting the log off the head unit

**Show log** in **Settings** opens the Log screen: the last 200 lines of this file, with the time but not the date, the newest at the bottom. It reads the file again every 2 seconds and follows new lines while you are at the bottom. Lines about a failure or an error are amber. Two buttons next to **Close** take it off the head unit, and nothing leaves without a tap on one of them:

- **Share** hands the whole log, the older `nostartstop.log.1` first when it exists, as one file `nostartstop-<yyyyMMdd-HHmm>.txt` to an app you pick, with the subject `No Start-Stop log <version>`. Head units rarely have a mail or messaging app, but **Bluetooth** and **Quick Share** send the file straight to a phone. Only the app you pick can read it, once; the copy is kept in the app's cache and replaced at the next share.
- **Save to Download** (Android 10 and later, **Save** in split screen) writes the whole log, the older `nostartstop.log.1` first when it exists, to `Download/nostartstop-<yyyyMMdd-HHmm>.log` on the head unit's storage, and says where. It needs no storage permission. Older Android versions do not show it: use **Share** there.

The app writes every line, from the screen and from its background services, to `nostartstop.log` in its private storage, where other apps and the head unit's file manager cannot read it: with **Record car data** on it may hold vehicle details. When it passes 512 KB it is renamed to `nostartstop.log.1` and a new file is started. Versions before this one kept it in `Android/data/com.furgo.nostartstop/files/`; the first start of this version moves up to its newest 512 KB into private storage and always deletes the old files.

The only ways out are the Log screen's buttons:

1. Open **Settings** → **Show log**.
2. Tap **Save to Download** (Android 10 and later), then copy `Download/nostartstop-….log` to a pendrive with the head unit's file manager; or tap **Share** and pick **Bluetooth** or **Quick Share** to send the file to your phone.

Each line has a date and time. Lines to look for:

- `app opened, version …, android … (sdk …), <model>, display 1920x720, 240 dpi, boot count 7, up 42 s, network up (wifi), car app 961_0000_260130, profile 961 (Raise, PSA and Opel, tested)`: app and Android version, the head unit's model name, its screen size in pixels and density, how many times the head unit has booted, seconds since it booted, the network state, and the version of the vendor car app `com.tw.car` with the CAN box profile it names. `boot count unknown` before Android 7. The profile line says `untested` for a profile whose stop-start command is only read from vendor code, `no stop-start command known` for any other, and `car app not found or not trusted` without a vendor app it can trust. A system app is trusted. On a Topway unit, where the vendor ships it as a normal app, a normal app is trusted only when it is signed with one of Topway's two certificates (`5304915c4bb7baca` on builds up to 2023, `aa6f9fb3070512ac` since, the start of their SHA-256; every one of the 444 vendor builds read is signed with one of them); an app installed under the same name with another certificate is not, and the car setup then asks which car it is. `(car app: system, cert …)`, `(car app: not a system app, cert …)` or `(car app: absent)` at the end says how the vendor app is installed, with the start of its signing certificate's SHA-256; send it in if your unit's car app is not trusted. The app still sends only the PSA command; see [docs/vendor-profiles.md](docs/vendor-profiles.md).
- `TWUtil open` / `TWUtil unavailable: …`: whether the head unit's MCU link works. With **Record car data** on, `TWUtil open, CAN box only (engine and unit ids refused: …)` means the head unit refused the engine and unit messages; the switch works the same.
- `status 00 4A …`: the raw settings frame (id 56) from the CAN box, logged whenever it changes, at most 200 lines per 24 hours.
- `function 05 12 02 01 (stop-start field=2)`: the CAN box function frame (id 57), asked for after the first status frame when the link opens and 1.5 and 5 seconds after each switch, logged when it changes since the app started (at most 40 lines each time the app connects). The field is a candidate for the real stop-start state (1 on, 2 off, 0 not reported); it is not verified and the app does not use it.
- `frame <id> …`: any other CAN box frame, only while **Record car data** is on. Logged when it changes, at most 20 lines per frame id, 64 frame ids and 2000 lines in total each time the app connects, so a frame that rarely changes is still recorded after the busy ones reached their 20. Frames 51 (trip computer), 81 and 125 are left out: they change every second while driving. The automatic switch never records them. Frame 58 is the car's list of active warnings (a count, then one code each), so with the PSA Raise box its line ends with what they say, in English: `frame 58 01 58 (car warnings: left front door open)`, `frame 58 00 (car warnings: none)`. A code whose meaning is not clear is shown as `code 2B`.
- `mark start: door open`, `mark done: door open, 4 s`, `mark not done: engine stop, 60 s`, `mark start: other (wipers on)`: an action marked on the **Mark actions** screen. The note after **Something else** keeps only letters, digits, spaces and `. , -`, at most 40 characters.
- `engine rpm=… speed=…` and `battery 12.34 V`: only while **Record car data** is on, except that `watch: battery …` is logged whenever **Switch off at engine start** is on, and the screen's own `battery …` line is then left out, since it would repeat the same readings. Logged when they change noticeably (battery by 0.5 V or more below 13.0 V, by 1.5 V or more above it, and whenever it crosses 13.0 V, the level that counts as the engine running, going up, or 12.7 V going down; so the alternator's swing between about 14 and 15 V does not fill the log), at most one of each every 10 seconds and 100 of each each time the app connects. `rpm=?` means the head unit reported it as invalid.
- `unit id …` / `unit config …`: the head unit's identity text and configuration block, once each time the app starts, only while **Record car data** is on.
- `sent stop-start switch, bit=…, rc=…`: a switch command sent to the CAN box. With **Record car data** on and the engine speed known, it ends with `, rpm=…`.
- `assumed: on (ignition on)`, `assumed: on (engine start)`, `assumed: on (engine start, same cycle)`, `assumed: off (switch sent, automatic)`, `assumed: on (switch sent, tap)`, `assumed: on (reported wrong)`, `assumed: off (set by hand)`, `assumed: unknown (ignition off)`, `assumed: unknown (automatic switch off)`, `assumed: unknown (no power messages)`, `assumed: unknown (link silent)`, `assumed: unknown (watch service not started)`: each event that sets the assumed state and why, with the state after it. An event that leaves the state as it was, such as an engine start right after an ignition on, still gets its line (at most 60 lines per 24 hours).
- `report: car shows ON, app assumed OFF, wake 5 (ignition on), 1 switch sent, 0 reports, cycle 312 s old, last switch 300 s ago (automatic), battery 14.85 V, power state 6`: a **Car shows the other state** tap, written before the shown state flips. `cycle N s old` counts from the ignition on; after an engine start it reads `engine start N s ago` instead. A battery or power state value older than 10 seconds gets its age, for example `battery 14.85 V 312 s ago`. Fields the app does not know are left out (at most 50 lines per 24 hours).
- `auto: …`: what the automatic switch did, including why it sent or did not send and whether the CAN box echoed the command. `watch: …` lines come from the background service that waits for the engine.
- `process started, pid …`, `wake <n> (<source>)`, `power state <n>` and `broadcast <action> (manifest|runtime), up … s`: what the app sees across ignition cycles, to learn how the head unit sleeps and wakes. `watch: service started (…)` says how the service was started (by the app, at boot, after update, by a broadcast, by the notification listener or restarted by the system). `listener: connected, asleep … s since boot, …` (the head unit's total sleep time, to tell a start after a wake from one right after the app was stopped) and `listener: disconnected`: Android bound or released the [background start](#background-start) listener. Only a change from the state last logged in the same boot gets a line, so the repeated binds around an ignition off show once; the first one after a reboot is always logged (at most 40 lines per 24 hours). `background start on` / `off` and `background start: opened notification access settings`: the notification access as the screen last saw it, and a tap on the control. `auto: battery …` is logged only when the voltage changes: the head unit repeats a reading several times a second at engine start. Capped at 30 `wake`, 60 `power state`, 30 `broadcast` and 60 `auto: battery` lines per 24 hours; the other `auto:` and `watch:` lines are capped too.
- `screen off, up … s` / `screen on, up … s`, `network up (…)` / `network down`: while the app is open, at most 50 network lines each time the app starts.
- `shutdown, up … s`: the head unit shut down cleanly. Android 9 and later only tell the app while it is running (open or in the background), so on those a missing line does not prove a power cut.

adb cannot pull the private file from a release build: use **Save to Download**, then `adb pull /sdcard/Download/nostartstop-….log`.

## How it works

The head unit's MCU relays CAN box frames through the framework class `android.tw.john.TWUtil`. `stubs/` holds a compile-only stub of it; the real class comes from the device.

| Action | Call |
|---|---|
| Query settings status | `write(1281, 143, 2, {56, 0})` |
| Switch stop-start | `write(1281, 128, 2, {13, value})`. Every command that changes bit 0 flips stop-start on the car, so the app sends the opposite of the echo bit in a status frame it has just asked for (the automatic switch sends 1 if no frame arrives within 5 seconds). Bit 7 ("service permanently closed") has no effect on this van and is always sent as 0 |
| Status frame | message `what = 1281`, `arg1 = 56`, 9 bytes. `byte[5]` bit 6 echoes bit 0 of the last command and clears by itself after about 8 seconds; it is **not** the stop-start state. No byte of this frame was seen to follow the real state |

These were read from the decompiled vendor app `com.tw.car` (`PsaRaiseSettingsActivity`) and checked on the van. The vendor app reads `byte[5]` bit 6 as the stop-start state, so it shows the same wrong value.

The automatic switch uses two head unit messages, found in the vendor code and checked on the van:

| Data | Call |
|---|---|
| Power state | message `what = 514`, `arg1`: 1 at ignition off, 4 as the head unit goes to sleep, 5 as it wakes, 9 while the engine cranks, then 6 a few seconds later. The head unit also answers 6 every time the link is opened |
| Battery | message `what = 1292`, `arg1 = 0`: `((b[0] & 0x7F) << 8 \| b[1]) * 0.01` V when `b[0]` bit 7 is clear. About 12.0 V with the engine off, above 13 V with it running |

The app also logs these, which come from the vendor code and are **not verified** on the van. Nothing depends on them:

| Data | Call |
|---|---|
| Function frame (candidate stop-start state) | query `write(1281, 143, 2, {57, 0})`, answered as frame 57. `byte[2]` bits 1-0 may be the state (1 on, 2 off, 0 not reported); the box may instead answer with a text list, so the raw bytes are logged |
| Engine | message `what = 1291`: `arg1` speed, `arg2` rpm (65535 invalid) |
| Head unit identity | `write(266, 255, 0)` answered by `what = 266` with a text; `write(267, 255, 0)` by `what = 267` with a block of bytes |

The screen opens the engine, battery and identity messages, together with the CAN box, only while **Record car data** is on. Turning it on takes effect for them the next time the app's screen is shown. If the head unit refuses them, the app opens the CAN box alone, as before. The automatic switch opens the CAN box alone to send; its background service opens only the power state (514) and battery messages, and reopens them if they stay silent for a minute.

## Install with adb

```sh
adb install -r build/nostartstop.apk
adb shell am start -n com.furgo.nostartstop/.MainActivity
adb logcat -s NoStartStop
```

## Build

Needs JDK 17 and the Android SDK with `build-tools/34.0.0` and `platforms/android-34`. No gradle.

### Set up the tools (macOS)

1. Install JDK 17, with either:

   ```sh
   asdf plugin add java && asdf install    # reads .tool-versions
   ```

   ```sh
   brew install --cask temurin@17
   ```

2. Install the Android SDK packages. If you have Android Studio, use its SDK Manager. Otherwise:

   ```sh
   brew install --cask android-commandlinetools
   sdkmanager "build-tools;34.0.0" "platforms;android-34" "platform-tools"
   ```

3. Point `ANDROID_HOME` at the SDK if it is not in `~/Library/Android/sdk` (Android Studio's default). For the Homebrew command line tools:

   ```sh
   export ANDROID_HOME="$(brew --prefix)/share/android-commandlinetools"
   ```

### Build the APK

```sh
sh build.sh
```

The result is `build/nostartstop.apk`, signed with the local debug key in `~/.android/debug.keystore` (created on first build). That is fine for sideloading onto your own head unit.

The launcher icon is drawn in `art/icon.svg`. After editing it, regenerate the PNGs in `res/mipmap-*` (48, 72, 96, 144 and 192 px) with Inkscape or `rsvg-convert`.

To sign with a stable key instead, set `KEYSTORE` (a PKCS12 file), `KS_PASS` and `KEY_ALIAS`. `VERSION_NAME` and `VERSION_CODE` set the version stamped into the APK.

## CI and releases

GitHub Actions (`.github/workflows/ci.yml`) runs on every push to `master` and on pull requests:

- **test**: `shellcheck` on the scripts and the unit tests (`sh test.sh`). The tests cover the CAN box frame encoding, the echo bit, the switch value and the parsing of the logged diagnostic data in `Protocol.java`, the boot id and the boot facts in `BootId.java`, the ignition cycle rules in `WakeRules.java`, the reading of the power state (ignition off, engine crank) in `PowerWatch.java`, when the automatic switch fires in `AutoSwitch.java`, what the background service does with a start, a power state, a battery reading and a tick in `WatchDecisions.java`, what the switch service does (one switch per ignition cycle, the mark written before the send, retries and timeouts) in `BootFlow.java`, the assumed stop-start state and its log lines in `AssumedState.java`, the log caps in `LogBudget.java`, the diagnostics storage (per-day files, compression, upload order and size limits) in `TelemetryStore.java`, and the version bump rules; they need only a JDK.
- **security**: `gitleaks` scans the commits for leaked secrets and `zizmor` audits the workflow file. Actions are pinned to commit SHAs.
- **build**: compiles with javac warnings as errors, builds the APK, checks its contents (launcher activity, boot components, and that the `TWUtil` stub is not packaged) and keeps it as a workflow artifact. That APK is signed with a debug key made on the runner. The job has no access to the release key.
- **release**: only when a release was decided (see below). Signs the APK from the build job with the release key and publishes it. It runs no code from the repository.

Nothing in CI talks to a head unit or a CAN box.

### Releases

Merging a pull request into `master` publishes a release automatically, depending on the prefix of the merged branch (`scripts/next-version.sh`):

| Branch prefix | Version bump | Example |
|---|---|---|
| `breaking/`, `major/` | major | `v0.3.1` → `v1.0.0` |
| `feat/`, `feature/` | minor | `v0.3.1` → `v0.4.0` |
| `fix/`, `perf/` | patch | `v0.3.1` → `v0.3.2` |
| anything else (`ci/`, `docs/`, `chore/`, `refactor/`, `test/`, `renovate/`, …) | no release | |

The release is tagged `vX.Y.Z` on the merge commit and has `nostartstop-vX.Y.Z.apk` attached. Its notes are the pull request's title and description, so write the description as a changelog for someone installing the APK. Only the repository owner's pull requests are used that way: an author can still edit a merged pull request, so anyone else's gets GitHub's generated notes. Commits pushed straight to `master` without a pull request do not release.

Runs for `master` wait in a queue and go one at a time, so pull requests merged quickly one after another each get their own release. A run does not release when the latest tag already contains its commit: a queued run that started after a later merge's run, or a re-run of a run that already released.

To release by hand instead, push a tag (the notes are then GitHub's generated list of changes):

```sh
git tag v0.2.0 && git push origin v0.2.0
```

A beta is published by hand: **Actions** → **ci** → **Run workflow** on the branch to try. It is tagged as a beta of the version that branch would release, numbered after its earlier betas (`v0.21.0-beta.1`, `-beta.2`, … for a `feat/` branch after `v0.20.3`; a branch that releases nothing gets a beta of the next patch). It is signed like a release and marked as a pre-release, so GitHub leaves it out of the latest release and only the beta program is offered it. Betas of different branches replace each other in the order they were published.

A release's version code comes from its tag (`scripts/version-code.sh`): `((major × 1000 + minor) × 100 + patch) × 100`, plus the beta number for a beta or 99 for the release itself. Codes therefore follow the tag order whatever order the builds ran in, and a release always installs over its own betas. Other builds use the run number.

[Renovate](https://docs.renovatebot.com/) (`renovate.json`) opens pull requests for new versions of the GitHub Actions (keeping them pinned to commit SHAs) and the pinned JDK patch level. It needs the Renovate GitHub App installed on the repository.

Releases are signed with the key in the secrets `RELEASE_KEYSTORE_B64` (base64 of a PKCS12 keystore, alias `release`) and `RELEASE_KEYSTORE_PASSWORD`. They belong to the GitHub environment `release`, which only `master`, `v*` tags and `feat/*`, `fix/*` and `refactor/*` branches (for betas) may use, so only the release job can read them. Each release job waits for the maintainer's approval in GitHub before it gets them: a manual run takes its steps from the branch's own `ci.yml`, so a tampered branch could otherwise read the key. A release fails if they are missing. Keep a copy of that keystore: if it is lost, later releases cannot update earlier installs.

## License

[MIT](LICENSE).
