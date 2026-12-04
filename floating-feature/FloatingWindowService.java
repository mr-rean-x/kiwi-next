// Copyright 2026 The Chromium Authors. All rights reserved.
// Use of this source code is governed by a BSD-style license that can be
// found in the LICENSE file.
//
// Minimise bubble for the Kiwi Next floating window. ORIGINAL code written
// for the Kiwi Next floating-window feature.
//
// The bubble is only a launcher/resumer: it never hosts a browser, a
// WebView or a page itself. Tapping it resumes the existing floating
// ChromeTabbedActivity task (no new tab, no reload), so a WhatsApp Web
// pairing code shown in the floating window survives minimise/restore.

package org.chromium.chrome.browser.floating;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

/** Draggable floating bubble. Tap = resume floating browser. Long-press = close. */
public class FloatingWindowService extends Service {
    private static final int BUBBLE_SIZE_DP = 56;
    private static final int TAP_SLOP_DP = 10;

    private WindowManager mWindowManager;
    private View mBubble;
    private WindowManager.LayoutParams mParams;
    private float mDownRawX;
    private float mDownRawY;
    private int mDownX;
    private int mDownY;
    private boolean mMoved;

    /** Start the bubble (called when the floating window is minimised). */
    public static void start(Context context) {
        context.startService(new Intent(context, FloatingWindowService.class));
    }

    /** Remove the bubble. Does NOT close any browser tab. */
    public static void stop(Context context) {
        context.stopService(new Intent(context, FloatingWindowService.class));
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        showBubble();
        return START_STICKY;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private void showBubble() {
        if (mBubble != null) return;
        mWindowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        TextView bubble = new TextView(this);
        bubble.setText("K");
        bubble.setTextSize(24);
        bubble.setGravity(Gravity.CENTER);
        bubble.setTextColor(0xFFFFFFFF);
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.OVAL);
        background.setColor(0xFFE85A6B); // Kiwi Next pink/red accent
        bubble.setBackground(background);

        int size = dp(BUBBLE_SIZE_DP);
        mParams = new WindowManager.LayoutParams(
                size,
                size,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        mParams.gravity = Gravity.TOP | Gravity.START;
        mParams.x = 0;
        mParams.y = dp(160);

        bubble.setOnTouchListener((view, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    mDownRawX = event.getRawX();
                    mDownRawY = event.getRawY();
                    mDownX = mParams.x;
                    mDownY = mParams.y;
                    mMoved = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    int dx = (int) (event.getRawX() - mDownRawX);
                    int dy = (int) (event.getRawY() - mDownRawY);
                    if (Math.abs(dx) > dp(TAP_SLOP_DP) || Math.abs(dy) > dp(TAP_SLOP_DP)) {
                        mMoved = true;
                    }
                    mParams.x = mDownX + dx;
                    mParams.y = mDownY + dy;
                    mWindowManager.updateViewLayout(mBubble, mParams);
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!mMoved) {
                        // Resume the existing floating tab. No new tab, no reload,
                        // so the WhatsApp pairing code stays the same.
                        Intent resume = new Intent(
                                FloatingWindowService.this,
                                org.chromium.chrome.browser.ChromeTabbedActivity.class);
                        resume.putExtra(
                                FloatingWindowLauncher.EXTRA_FLOATING_WINDOW, true);
                        resume.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        startActivity(resume);
                    }
                    return true;
                default:
                    return false;
            }
        });
        bubble.setOnLongClickListener(view -> {
            stopSelf();
            return true;
        });

        mBubble = bubble;
        mWindowManager.addView(mBubble, mParams);
    }

    @Override
    public void onDestroy() {
        if (mBubble != null && mWindowManager != null) {
            mWindowManager.removeView(mBubble);
            mBubble = null;
        }
        super.onDestroy();
    }
}
