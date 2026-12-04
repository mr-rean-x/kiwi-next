# Floating window feature (for Kiwi Next)

Original floating-window feature for the Kiwi Next fork (Chromium 160),
written for the `mr-rean-x/kiwi-next` fork. Kiwi attribution and the
BSD-3-Clause licence are intact — see the repo root `LICENSE`.

## What it adds
- **Floating window:** Kiwi's own `ChromeTabbedActivity` opened in Android
  freeform mode — the same tab, WebContents and profile, so extensions and
  mic keep working exactly like normal Kiwi (Quetta-like mic behaviour).
  Draggable, resizable, minimise to a floating bubble, restore without
  reload — so a WhatsApp Web pairing code does not reset when you leave
  the browser for a second to copy the code.
- **Desktop mode in floating:** toggle inside the floating window, reusing
  Kiwi's existing desktop-site path. Turn it ON before the pairing code
  appears — toggling mid-pairing reloads the tab and resets the code.
- **Quetta-style UI:** dark home / tabs / bottom-sheet layout like the
  Quetta screenshots, with a **Floating** tile where Maskmail was.
  Maskmail is NOT included anywhere.
- **Mic untouched:** no changes to permission, WebChromeClient,
  getUserMedia or WebRTC code.

## Files
- `FLOATING_DESIGN.md` — full design + patch spec (section 3.2).
- `FloatingWindowLauncher.java` — freeform launch, resume, minimise.
- `FloatingWindowService.java` — draggable minimise bubble (overlay).
- `QuettaUi.java` — Quetta-style colours, home shortcuts, bottom sheet,
  one-tap Floating tile, in-floating desktop-mode toggle.
- `QUETTA_UI_SPEC.md` — full Quetta-style UI spec.
