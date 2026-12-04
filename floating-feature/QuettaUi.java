// Copyright 2026 The Chromium Authors. All rights reserved.
// Use of this source code is governed by a BSD-style license that can be
// found in the LICENSE file.
//
// Quetta-style UI constants + tile definitions for Kiwi Next.
// ORIGINAL code written for the Kiwi Next Quetta-style UI feature.
// This file lives OUTSIDE the Kiwi/Chromium source tree (see
// QUETTA_UI_SPEC.md). It only defines colours, labels and the one-tap
// Floating action — it does not copy any Quetta asset, logo or code.
//
// USER ORDER (latest, binding):
//   - Bottom sheet me jo "Floating" button hai (Maskmail ki jagah wala),
//     us par tap karte hi TURANT floating window khul jaye — koi extra
//     screen ya confirm nahi.
//   - Floating window ke ANDAR hi desktop mode ka option/toggle bhi ho,
//     taaki wahi se desktop mode on/off kar sake.
//   - Maskmail naam kahin nahi aayega.

package org.chromium.chrome.browser.floating;

import android.app.Activity;

/**
 * Quetta-style UI: colours, home shortcuts, bottom-sheet tiles and the
 * one-tap Floating action. No Quetta trademark, logo or asset is used —
 * only the layout/colours the user asked for, with Kiwi's own icons.
 */
public final class QuettaUi {
    private QuettaUi() {}

    // ---- Colours (screenshots jaisa dark theme) ----
    public static final int BG_PAGE = 0xFF121212;
    public static final int BG_CARD = 0xFF2A2A2A;
    public static final int BG_SHEET = 0xFF1E1E1E;
    public static final int DIVIDER = 0xFF2E2E2E;
    /** Quetta logo wala pink/red accent. */
    public static final int ACCENT_PINK = 0xFFE85A6B;
    public static final int TEXT_PRIMARY = 0xFFFFFFFF;
    public static final int TEXT_SECONDARY = 0xFFB0B0B0;

    // ---- Home shortcuts (row of 4) ----
    public static final String[] HOME_SHORTCUT_LABELS =
            {"Google", "Extensions", "X", "Add"};
    public static final String[] HOME_SHORTCUT_URLS =
            {"https://www.google.com", "chrome://extensions",
             "https://x.com", null}; // Add = user adds own shortcut

    // ---- Bottom-sheet tiles ----
    // Row 1: Favorites, History, Downloads, Playlist.
    // Row 2: Floating (Maskmail ki jagah), Extension, Settings.
    // "Maskmail" string is deliberately absent everywhere.
    public static final String[] SHEET_ROW1_LABELS =
            {"Favorites", "History", "Downloads", "Playlist"};
    public static final String[] SHEET_ROW2_LABELS =
            {"Floating", "Extension", "Settings"};

    /** Label of the tile that replaces Maskmail. */
    public static final String FLOATING_TILE_LABEL = "Floating";
    public static final String SET_DEFAULT_BUTTON_TEXT =
            "Set Kiwi As Default Browser";

    // ---- One-tap Floating action ----
    //
    // Bottom-sheet "Floating" tile ka onClick handler sirf ye ek call
    // kare — koi extra screen, dialog, confirm ya intermediate page
    // nahi. Pehli baar overlay permission na ho to sirf system
    // permission screen khule (Android ka apna), uske baad turant
    // floating window khule.
    //
    // Desktop mode: floating window ke ANDAR hi toggle hota hai.
    // Floating window khulte waqt saved desktop-mode pref use hoti hai
    // (default OFF); floating window ke header/menu me "Desktop mode"
    // toggle se user wahi se on/off kar sakta hai. Toggle wahi
    // RequestDesktopUtils path reuse karta hai jo normal ⋮ → Desktop
    // site use karta hai — naya UA code nahi.
    //
    // WARNING (pairing): desktop-mode toggle tab ko reload karta hai.
    // Isliye WhatsApp Web pairing code aane se PEHLE desktop mode ON
    // karo; code screen par hote hue toggle mat karo, warna code reset
    // ho jayega.
    public static void onFloatingTileTapped(Activity activity, String currentUrl) {
        if (activity == null) return;
        if (!FloatingWindowLauncher.isOverlayGranted(activity)) {
            FloatingWindowLauncher.requestOverlayPermission(activity);
            return;
        }
        boolean desktopMode = FloatingWindowLauncher.getLastDesktopMode(activity);
        FloatingWindowLauncher.launchFloating(activity, currentUrl, desktopMode);
    }

    /**
     * Floating window ke andar ka Desktop mode toggle.
     * @return naya desktop-mode state (toggle ke baad).
     * NOTE: caller ko ye toggle pairing code aane se pehle karna hai;
     * code screen par toggle karne se reload + code reset hoga.
     */
    public static boolean toggleDesktopModeInFloating(Activity activity, String url) {
        boolean next = !FloatingWindowLauncher.getLastDesktopMode(activity);
        FloatingWindowLauncher.saveFloatingState(activity, url, next);
        // Asal UA change RequestDesktopUtils se hota hai (existing
        // desktop-site path) — yahan sirf pref save hoti hai; activity
        // ka menu handler us pref ko RequestDesktopUtils par lagata hai.
        return next;
    }
}
