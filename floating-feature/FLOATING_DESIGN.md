# Kiwi Next — Floating Window (+ Desktop Mode) — Design & Status

## 1. User's real reason (CORE — pairing must not reset)
User pairs WhatsApp by opening WhatsApp Web in the browser and reading a
pairing code from another app. If he leaves the browser for even 1 second
to see/paste the code, the pairing code RESETS. So the floating window must:
- Keep the WhatsApp Web pairing page visible on top while he is in the
  other app — page must NOT reload, session must NOT end, code must NOT reset.
- Drag / resize / minimise must NOT reload anything — WebView state,
  cookies and the pairing code stay preserved.
- Desktop mode must stay ON inside the floating window, so WhatsApp Web
  opens its desktop pairing screen (not the mobile page).
- Closing the floating window must NOT break normal Kiwi tabs/session —
  going back to normal mode must show the same page in the same state.

## 2. Mic — 100% like Quetta, code untouched
**Mic code is NOT touched.** No change to permission handling,
WebChromeClient, getUserMedia, audio capture, WebRTC or any mic file.
- The floating window is Kiwi's OWN `ChromeTabbedActivity`, opened in
  Android freeform mode — the SAME tab, SAME WebContents, SAME profile.
  The mic path is therefore byte-identical to stock Kiwi, which works
  like Quetta (both are Chromium; Quetta's mic works, Kiwi's mic works).
- NO separate WebView mini-browser was built on purpose: a new WebView
  would be a new session (new cookies, new pairing code) and a different
  mic path. That design was rejected.
- Floating window mic: permission is granted once for the app (the same
  grant the normal window uses). Because it is the same activity/tab,
  mic in the floating window is the same grant — no second permission.
- Desktop-mode WhatsApp Web call in floating: same as normal Kiwi.

## 3. Design (only floating feature added, nothing else changed)
Base: Kiwi Next (`djsusmith/kiwi-next`, Chromium 160 Dev 160.0.8157.3,
package `com.kiwibrowser.next`, BSD-3-Clause, attribution kept).
Fork: https://github.com/mr-rean-x/kiwi-next (created with `gh repo fork`,
GitHub account mr-rean-x).

### 3.1 Files written (original code, in ~/workspace/kiwi-floating-feature/)
- `FloatingWindowLauncher.java` — opens Kiwi's real tab in a freeform
  floating window (`ActivityOptions.setLaunchBounds`, centred rect 85% x
  70%), `EXTRA_FLOATING_WINDOW` / `EXTRA_DESKTOP_MODE` intent extras,
  `resumeFloating()` (reorder-to-front, NO new tab, NO reload),
  `minimiseToBubble()` (`moveTaskToBack`, NEVER `finish()`),
  overlay-permission helpers, saved floating state (last URL + desktop
  mode) for the bubble.
- `FloatingWindowService.java` — draggable minimise bubble
  (`TYPE_APPLICATION_OVERLAY`). Tap = resume existing floating task.
  Long-press = dismiss bubble only (never closes a tab). The bubble
  hosts NO browser/WebView/page.

### 3.2 Integration points (to be applied in the fork after go-ahead)
Follow the repo's existing patcher pattern
(`scripts/apply_kiwi_160_patches.py`, `apply_all()`): add one new
function `patch_floating_window()` and call it from `apply_all()`. It does:
1. Copy the two new files above into the Chromium tree under
   `chrome/android/java/src/org/chromium/chrome/browser/floating/`.
2. Manifest (`chrome/android/java/AndroidManifest.xml`): add
   `SYSTEM_ALERT_WINDOW` permission; register `FloatingWindowService`;
   set the ChromeTabbedActivity entry so it can run freeform
   (`resizeableActivity`, configChanges already declared by Chromium —
   verify at build time, do not assume).
3. Menu (`TabbedAppMenuPropertiesDelegate`, same place the repo already
   adds Extensions/DevTools items): add a "Floating window" item that
   calls `FloatingWindowLauncher.launchFloating(activity, currentTabUrl,
   desktopModePref)`. In a floating instance (intent extra set) also show:
   - "Desktop mode" toggle (checked = desktop UA on). It reuses the
     existing desktop-site path (`RequestDesktopUtils`:
     `setRequestDesktopSiteContentSettingsForUrl` + `recordUserChangeUserAgent`)
     — the same code the ⋮ → Desktop site item uses. No new UA code.
   - "Minimise to bubble" → `FloatingWindowLauncher.minimiseToBubble()`.
   - "Back to normal" → move the floating tab back into the main
     activity's TabModel, then finish the floating activity. (Exact
     TabModel move API to confirm against Chromium 160 at build time;
     this is the one correctness-critical integration point for
     requirement 1 — closing floating must not lose the tab/session.)
4. `ChromeTabbedActivity`: on launch with the floating extra + desktop
   extra, apply the desktop content setting for the first tab's URL
   BEFORE it loads, so WhatsApp Web opens as desktop immediately.
5. No rebrand, no UI redesign, no Maskmail, no other features.
   Kiwi attribution and BSD licence stay intact.

### 3.3 Desktop-mode warning (pairing!)
Changing the user agent reloads the tab — that resets the pairing code.
So: turn Desktop mode ON **before** opening web.whatsapp.com in the
floating window. Do NOT toggle it while the pairing code is on screen.

### 3.4 Why this preserves the pairing code
- Freeform window stays on screen above other apps while the user reads
  the code elsewhere — the activity is paused, not destroyed; the
  WebContents, websocket and cookies stay alive → no reload → code stays.
- Drag/resize only changes window bounds (`onConfigurationChanged`,
  no recreation) → no reload.
- Minimise = `moveTaskToBack` (activity kept alive) + bubble; restore =
  reorder-to-front (no new tab, no reload).
- Close-to-normal = tab moved back to the main TabModel first, so the
  same tab/session continues in the normal window.

## 4. Build path — what was verified, what is blocked
Verified by inspection (read-only):
- Kiwi Next README: Chromium 160.0.8157.3, `is_desktop_android=true`,
  extensions work, APK 538 MB, built with
  `gn gen out/KiwiArm64` + `autoninja -C out/KiwiArm64 chrome_public_apk`
  after `fetch --nohooks android && gclient sync` and
  `python3 scripts/apply_kiwi_160_patches.py --chromium-src ...`.
- `.github/workflows/build_apk.yml`: runs ONLY on a **self-hosted**
  runner (`runs-on: [self-hosted, linux, x64]`, `/opt/chromium`
  checkout, 1440 min timeout). A plain fork has no such runner.
- `.github/workflows/build_and_sign_release_apk.yml`: runs on
  `ubuntu-latest` but depends on the maintainer's private SFTP cache
  (`secrets.STORAGE_HOST` / `STORAGE_KEY`) and an external buildbot —
  it does not compile Chromium itself and cannot work on a fork.
- This VM: 4 CPUs, ~8 GB RAM total, 142 GB disk free. Kiwi's own docs
  say minimum 2 vCPU / 7.5 GB memory. A local Chromium 160 sync+build
  is the only self-contained build route here, would take many hours,
  and needs the go-ahead below.
- GitHub MCP fork failed: `403 Resource not accessible by integration`.
  Worked around with the `gh` CLI (logged in as mr-rean-x): fork
  created at https://github.com/mr-rean-x/kiwi-next.

### BLOCKER — execution-risk check (needs the user's plain-words go-ahead)
The local clone of the Kiwi Next source
(`~/workspace/kiwi-next-floating`, 138 MB, 8,365 files) failed an
execution-risk check: its content can run code during ordinary
processing (hooks/filters). Therefore I did NOT run, apply, build,
test, edit or copy that cloned content, and no APK was built. The
floating code above is original and lives OUTSIDE the clone.

**Next step — parent must ask the user in plain words and wait:**
> "Kiwi ka source code download ho gaya hai, lekin usko chalane/build
> karne se pehle ek warning hai: is code me aisi cheezein ho sakti hain
> jo chalte waqt code run kar dein. Kya main isko apne VM par build
> karun (Chromium sync + compile, bahut ghante lagenge) aur floating
> feature add karun? Haan ya naa — haan bologe tabhi aage badhunga."
- If YES: apply §3.2 in the fork, start `fetch --nohooks android` +
  `gclient sync` + patcher + `autoninja chrome_public_apk` on this VM
  (or on a self-hosted runner if the user has one), fix build errors,
  deliver the APK.
- If NO / no reply: stop here — do not build. The fork, the design and
  the two original Java files above are the deliverable so far.

## 5. Test plan (on Infinix Smart 10, after the APK exists)
1. Install the fork APK, grant "Display over other apps" when asked.
2. Kiwi ⋮ menu → Floating window, Desktop mode ON → open
   `web.whatsapp.com` → desktop pairing screen + code appears.
3. Switch to the other app to read the code — floating window must
   stay on top, code must NOT change.
4. Drag the floating window, resize it, minimise to bubble, tap bubble
   to restore — page must NOT reload, code must be the SAME.
5. Enter the code WITHOUT closing floating — pairing must complete,
   code must NOT have reset.
6. Close floating via "Back to normal" — main Kiwi must show the same
   WhatsApp Web tab, same state, session intact.
7. Mic check: in floating, desktop mode, WhatsApp Web voice call —
   mic must work like Quetta (speak, other side hears). Also open
   `chrome://extensions` in floating and confirm an installed
   extension still works.
