// Copyright 2026 The Chromium Authors. All rights reserved.
// Use of this source code is governed by a BSD-style license that can be
// found in the LICENSE file.
//
// Floating-window launcher for Kiwi Next (fork of Kiwi Browser, BSD-3-Clause).
// ORIGINAL code written for the Kiwi Next floating-window feature.
// Mic/audio code is intentionally NOT touched anywhere here: this launcher
// opens Kiwi's own ChromeTabbedActivity in Android freeform mode, so the
// tab, its WebContents, extensions and the whole getUserMedia / mic path
// stay exactly as in stock Kiwi (and therefore work like Quetta).
//
// WHY freeform instead of a WebView mini-browser:
//   WhatsApp Web pairing resets its code if the page reloads or the session
//   is lost. A separate WebView would be a NEW session (new cookies, new
//   pairing code). A freeform ChromeTabbedActivity keeps the SAME tab and
//   the SAME WebContents alive while it floats over other apps, so the
//   pairing page never reloads when the user switches apps, drags, resizes
//   or minimises the window.

package org.chromium.chrome.browser.floating;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.net.Uri;
import android.provider.Settings;

import org.chromium.chrome.browser.ChromeTabbedActivity;

/**
 * Opens Kiwi's real browser tab in an Android freeform (floating) window
 * and brings it back. No WebView is created here on purpose.
 */
public class FloatingWindowLauncher {
    /** Intent extra: this ChromeTabbedActivity instance is the floating one. */
    public static final String EXTRA_FLOATING_WINDOW =
            "org.chromium.chrome.browser.floating.FLOATING_WINDOW";
    /** Intent extra: open the first tab with the desktop user agent. */
    public static final String EXTRA_DESKTOP_MODE =
            "org.chromium.chrome.browser.floating.DESKTOP_MODE";

    private static final String PREFS = "kiwi_floating_window";
    private static final String KEY_LAST_URL = "last_url";
    private static final String KEY_DESKTOP_MODE = "desktop_mode";

    /** Default floating window size: 85% wide, 70% tall, centred. */
    private static final float FLOAT_WIDTH_FRACTION = 0.85f;
    private static final float FLOAT_HEIGHT_FRACTION = 0.70f;

    private FloatingWindowLauncher() {}

    /** True when the app may draw the minimise bubble over other apps. */
    public static boolean isOverlayGranted(Context context) {
        return Settings.canDrawOverlays(context);
    }

    /** Opens the system screen where the user grants "Display over other apps". */
    public static void requestOverlayPermission(Activity activity) {
        Intent intent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + activity.getPackageName()));
        activity.startActivity(intent);
    }

    /** Remembers the floating tab's URL + desktop-mode choice for the bubble. */
    public static void saveFloatingState(Context context, String url, boolean desktopMode) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LAST_URL, url == null ? "" : url)
                .putBoolean(KEY_DESKTOP_MODE, desktopMode)
                .apply();
    }

    public static String getLastFloatingUrl(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY_LAST_URL, "");
    }

    public static boolean getLastDesktopMode(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_DESKTOP_MODE, false);
    }

    /** Floating bounds for this screen, centred. */
    public static Rect getFloatingBounds(Activity activity) {
        int width = activity.getResources().getDisplayMetrics().widthPixels;
        int height = activity.getResources().getDisplayMetrics().heightPixels;
        int floatWidth = (int) (width * FLOAT_WIDTH_FRACTION);
        int floatHeight = (int) (height * FLOAT_HEIGHT_FRACTION);
        int left = (width - floatWidth) / 2;
        int top = (height - floatHeight) / 3;
        return new Rect(left, top, left + floatWidth, top + floatHeight);
    }

    /**
     * Opens {@code url} in Kiwi's own ChromeTabbedActivity as a freeform
     * floating window. The tab is a real Kiwi tab: extensions, cookies,
     * session and mic all work exactly as in the normal window.
     *
     * <p>IMPORTANT for WhatsApp pairing: set {@code desktopMode=true} BEFORE
     * opening web.whatsapp.com. Toggling desktop mode afterwards reloads
     * the tab (user-agent change), which resets the pairing code.
     */
    public static void launchFloating(Activity activity, String url, boolean desktopMode) {
        saveFloatingState(activity, url, desktopMode);
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        intent.setClass(activity, ChromeTabbedActivity.class);
        intent.putExtra(EXTRA_FLOATING_WINDOW, true);
        intent.putExtra(EXTRA_DESKTOP_MODE, desktopMode);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_MULTIPLE_TASK
                | Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT);
        ActivityOptions options = ActivityOptions.makeBasic();
        options.setLaunchBounds(getFloatingBounds(activity));
        activity.startActivity(intent, options.toBundle());
    }

    /**
     * Brings the already-running floating window back to the front WITHOUT
     * opening a new tab. This is what the minimise bubble calls: resuming
     * must never reload the page, otherwise the WhatsApp pairing code
     * would reset.
     */
    public static void resumeFloating(Activity activity) {
        Intent intent = new Intent(activity, ChromeTabbedActivity.class);
        intent.putExtra(EXTRA_FLOATING_WINDOW, true);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(intent);
    }

    /**
     * Minimises the floating window to the bubble WITHOUT finishing the
     * activity: moveTaskToBack keeps the tab/WebContents alive, so the
     * pairing page, cookies and session survive. Never call finish() here.
     */
    public static void minimiseToBubble(Activity activity) {
        FloatingWindowService.start(activity);
        activity.moveTaskToBack(true);
    }
}
