# Kiwi Next — Quetta-style UI spec (Maskmail ki jagah Floating)

Base: Kiwi Next (Chromium 160, package `com.kiwibrowser.next`, BSD-3-Clause,
attribution kept). Fork: https://github.com/mr-rean-x/kiwi-next
Source screenshots (user ne bheje):
- `workspace/user/files/106866_4_6ng8.png` — Quetta home screen
- `workspace/user/files/106867_5_ctxz.png` — Quetta home + bottom sheet

User ka naya order: Kiwi ki UI SAB KUCH Quetta jaisi kar do, aur Maskmail
ki jagah "Floating" likh do. Baaki sab same hai: floating + desktop mode,
mic untouched (100% Quetta jaisa), pairing code reset nahi, baaki browser
same to same. Maskmail naam kahin nahi aayega.

> NOTE — kya nahi hua: ye spec + neeche wali original files clone ke
> BAHAR likhi gayi hain. Local clone (`~/workspace/kiwi-next-floating`)
> ek execution-risk check me fail hua tha — uska content ordinary
> processing me code run kar sakta hai — isliye us clone ko is session
> me run / apply / build / test / edit / copy NAHI kiya gaya, aur koi
> APK nahi bana. Patch apply + build tabhi hoga jab parent/user us
> blocker ko alag se clear kare. Ye spec wahi patch hai jo tab apply
> hoga.

## 1. Colours / theme (poora dark, A to Z)
- Page background: `#121212` (screenshot jaisa bahut dark grey-black)
- Card / sheet background: `#1E1E1E` se `#262626`
- Sheet divider: `#2E2E2E`
- Accent pink/red (logo, icons, buttons): `#E85A6B` (Quetta logo wala pink)
- Accent pink button background (Set as Default): pink ka 20% tint,
  text pink `#E85A6B`
- Primary text: `#FFFFFF`, secondary text: `#B0B0B0`
- Shortcut tile background: `#2A2A2A`, rounded corners 20dp
- Koi bhi screen white nahi — home, tabs, bottom sheet, settings,
  extensions, downloads sab dark.

## 2. Home screen (screenshot 106866 jaisa)
Layout, upar se neeche:
1. Top-right: settings/sliders icon (3 horizontal sliders) — round dark
   button, tap = Settings khole.
2. Beech me bada logo: Kiwi ka apna logo NAHI, Quetta ka logo NAHI.
   Centre me "Kiwi" wordmark pink `#E85A6B` me, Quetta logo ki jagah —
   ya Kiwi logo image + neeche "Kiwi" text pink me. Logo ka naam/text
   "Quetta" kabhi nahi likhna; browser ka naam Kiwi hi rahega, sirf
   layout/style Quetta jaisa.
3. Shortcuts row (4 tiles, har tile icon upar, label neeche):
   - Google — G logo, label "Google" — tap = google.com khole
   - Extensions — green puzzle icon, label "Extensions" — tap =
     `chrome://extensions` khole
   - X — black tile, white X logo, label "X" — tap = x.com khole
   - Add — "+" icon, label "Add" — tap = naya shortcut add karne ka
     dialog (naam + URL), user ka shortcut is row me save ho.
   Tile size ~72dp, gap ~16dp, label 12sp white.
4. Neeche bottom search bar (pill, dark `#2A2A2A`, rounded):
   left: Home icon | Google G icon | centre text "Search or type URL"
   | right: tab-count badge "1" | 3-dot menu (⋮).
   Tap search bar = address bar focus, keyboard khule.
   Tab-count tap = Tabs screen khole. ⋮ tap = bottom sheet khole.

## 3. Tabs screen (pehle wale screenshot jaisa)
- Top: left search icon, centre pill (tab-grid icon + ...), right ⋮.
- Beech me empty state: "You'll find your tabs here" /
  "Open tabs to visit different pages at the same time" — jab koi tab
  na ho. Tab ho to uska card/preview yahin dikhe.
- Neeche bottom bar: grid icon | downloads/bookmarks icon |
  beech me bada pink "+" button (naya tab) | tab count "0" |
  close-all-tabs icon.
- "+" = naya tab, wahi home screen khole.

## 4. Bottom sheet (screenshot 106867 jaisa — sab button)
Sheet: upar se rounded top corners (24dp), beech me drag handle (chhoti
grey line), dark background. Tap ⋮ ya swipe-up se khule.

Row 1 (4 bade tiles, pink icon + white label):
- Favorites (heart icon) — bookmarks/favorites list khole
- History (clock-back arrow icon) — browsing history list khole
- Downloads (download arrow icon) — downloads list khole
- Playlist (video/stack icon) — saved videos / playlist khole

Divider line.

Row 2 (3 items, icon upar, label neeche):
- **Floating** (floating-window icon — chhota window + arrow, pink)
  — YEHI MASKMAIL KI JAGAH HAI. Pehle yahan Maskmail (shield icon)
  tha; ab wahan "Floating" likha hoga. Maskmail naam, icon, tile,
  screen, string — kahin nahi.
  **ONE-TAP (user ka latest order, binding):** is "Floating" tile par
  tap karte hi TURANT floating window khul jaye — koi extra screen,
  dialog, confirm ya intermediate page nahi. Ek tap = floating window.
  Sirf ek exception: pehli baar "Display over other apps" permission
  na ho to Android ka apna permission screen khule, uske baad turant
  floating khule. Implementation: `QuettaUi.onFloatingTileTapped()`
  → `FloatingWindowLauncher.launchFloating(activity, currentUrl,
  savedDesktopMode)`. Koi confirm dialog mat lagana.
- Extension (puzzle icon) — `chrome://extensions` khole
- Settings (gear icon) — Settings khole

Neeche pink button:
- "Set Kiwi As Default Browser" — pink tint background, pink text,
  Kiwi icon left. Tap = Android default-browser setting khole.
  ("Quetta" naam is button me nahi — "Set Quetta As Default Browser"
  wali line copy nahi karni.)

Sabse neeche toolbar (pill, dark, 5 icons):
- Forward arrow (→) — aage jao
- Add to favorites (heart +) — current page favorite me add karo
- Power icon — (Kiwi me is jagah ka existing action: reader/reading
  mode ya exit — jo bhi Kiwi me is position par tha, wahi map karo;
  koi dead button nahi)
- Extension puzzle icon — extensions menu khole
- Refresh (circular arrow) — page reload karo (pairing code screen
  par hote hue isko dabane par user ko warn karo — reload se code
  reset hoga)

Har button kaam karna chahiye — koi bhi button sirf dikhane ke liye
dead nahi hona chahiye. Jo feature Kiwi me pehle se hai (bookmarks,
history, downloads, extensions, settings, default browser) usi ko
map karo; naya feature sirf Floating hai.

## 5. Floating tile — Maskmail replacement, exact mapping
| Pehle (Quetta screenshot) | Ab (Kiwi Quetta-style UI) |
|---|---|
| Maskmail, shield icon, 2nd row left | Floating, floating-window icon, 2nd row left |
| Tap = Maskmail screen | Tap = floating window khole (desktop mode ON ho to wahi pref le) |
| Maskmail string kahin bhi | "Maskmail" string kahin nahi — strings, menu, settings, sab jagah hatao |

Floating tile ka icon: ek chhota rectangle window jiske upar ek chhota
arrow/bubble ho, pink `#E85A6B`, label "Floating" white.

## 6. Floating window UI (sundor, Quetta dark theme)
- Rounded corners 16dp, soft shadow, pink accent header + drag handle.
- Drag se move, corner se resize, minimise se chhota bubble, close se
  "Back to normal" (tab main TabModel me wapas, phir floating band).
- Header/menu me: **Desktop mode toggle (floating ke andar hi)**,
  Minimise to bubble, Back to normal. User ka latest order: floating
  window ke andar hi desktop mode ka option/toggle ho, taaki wahi se
  desktop mode on/off kar sake. Toggle wahi `RequestDesktopUtils`
  path reuse kare — naya UA code nahi. Implementation:
  `QuettaUi.toggleDesktopModeInFloating()` (pref save) + menu handler
  jo us pref ko `RequestDesktopUtils` par lagata hai. Floating khulte
  waqt saved desktop-mode pref use hoti hai.
- Floating me bhi poora dark theme; floating window ke andar ka page
  desktop mode me khule jab toggle ON ho.
- Desktop-mode warning (pairing): toggle tab ko reload karta hai,
  isliye WhatsApp Web pairing code aane se PEHLE desktop mode ON
  karo; code screen par toggle mat karo, warna code reset hoga.

## 7. Kya NAHI badlega
- Engine / mic / extensions / profile / tabs / session: sab original
  Kiwi jaisa. Mic code untouched — permission, WebChromeClient,
  getUserMedia, WebRTC me koi change nahi.
- Pairing CORE: floating me WhatsApp Web page reload NA ho, session /
  code reset NA ho. Freeform activity pause ho, destroy nahi; resize
  sirf bounds badle; minimise = `moveTaskToBack`, kabhi `finish()` nahi;
  bubble se wapas = reorder-to-front, reload nahi.
- Desktop-mode warning: pairing code aane se PEHLE desktop mode ON
  karo — beech me toggle karne se tab reload hoga aur code reset hoga.
- No rebrand to Dragon / Quetta, no Maskmail, Kiwi attribution + BSD
  licence intact.

## 8. Patch plan (apply karne ke liye, jab blocker clear ho)
`FLOATING_DESIGN.md` §3.2 wali `patch_floating_window()` me ek aur
function add karo: `patch_quetta_ui()`:
1. Home/tabs/bottom-sheet layout files me upar wale sections 2–4 ke
   hisaab se tiles, colours, strings badlo. Quetta ke assets/logo/
   trademark copy mat karo — sirf layout, colours aur labels, apne
   Kiwi icons ke saath.
2. Bottom-sheet 2nd row: Maskmail entry hatao, Floating entry daalo
   (section 5), `FloatingWindowLauncher` se jodo.
3. "Set Kiwi As Default Browser" button ka text/route set karo.
4. Strings me "Maskmail" kahin search karke hatao; "Quetta" naam
   kahin add mat karo.
5. Build + test: FLOATING_DESIGN.md §5 test plan + UI check — home,
   tabs, bottom sheet ke har button ka tap test, Floating tile tap,
   desktop mode ON karke `web.whatsapp.com` pairing test (dusri app
  se code dekhne par code na badle, drag/resize/minimise par reload
  na ho).

## 9. Files (clone ke bahar, original)
- `FLOATING_DESIGN.md` — floating + desktop + pairing design
- `FloatingWindowLauncher.java` — freeform launch, resume, minimise
- `FloatingWindowService.java` — draggable minimise bubble
- `QUETTA_UI_SPEC.md` — ye file: Quetta-style UI + Floating tile
- `QuettaUi.java` — UI constants / tile definitions + one-tap
  Floating action (`onFloatingTileTapped`) + floating ke andar ka
  Desktop mode toggle (`toggleDesktopModeInFloating`)
