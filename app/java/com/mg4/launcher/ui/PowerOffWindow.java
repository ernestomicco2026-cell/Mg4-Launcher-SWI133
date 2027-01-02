// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.ui;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;

import com.mg4.launcher.svc.Diag;
import com.mg4.launcher.svc.VehicleClient;

/**
 * 1.0.5 (punto 4): finestra trasparente sopra l'app davanti, come quella del Menu rapido, che ospita la conferma di
 * {@link PowerOff} chiesta dalla tendina. Qui non c'è nessun comando: regole, conferma e spegnimento restano in PowerOff.
 */
public final class PowerOffWindow {
    /** Tempo lasciato a PowerOff per scrivere un eventuale errore dopo la conferma; intanto i tocchi passano sotto. */
    private static final long LINGER_MS = 5000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static FrameLayout root;
    private static WindowManager wm;
    private static final Runnable REMOVE = PowerOffWindow::remove;

    private PowerOffWindow() {}

    /** true se la conferma (o l'avviso) è sullo schermo. */
    public static boolean isOpen() {
        return root != null && root.getChildCount() > 0;
    }

    /** Mostra la conferma; restituisce null se la finestra non si apre, altrimenti la risposta di PowerOff.ask. */
    static Boolean ask(AccessibilityService svc, VehicleClient v) {
        remove();
        if (v == null) return null;
        Context c = svc.getApplicationContext();
        FrameLayout r = new FrameLayout(svc);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-1, -1, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT);
        WindowManager w = (WindowManager) svc.getSystemService(Context.WINDOW_SERVICE);
        try {
            w.addView(r, lp);
        } catch (Throwable e) {
            return null;
        }
        root = r;
        wm = w;
        r.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
            @Override
            public void onChildViewAdded(View parent, View child) {
                MAIN.removeCallbacks(REMOVE);
                touchable(r, lp, true);
            }

            @Override
            public void onChildViewRemoved(View parent, View child) {
                touchable(r, lp, false);
                MAIN.removeCallbacks(REMOVE);
                MAIN.postDelayed(REMOVE, LINGER_MS);
            }
        });
        return PowerOff.ask(r, Theme.current(c, new Prefs(c)), v);
    }

    private static void touchable(FrameLayout r, WindowManager.LayoutParams lp, boolean on) {
        int f = on ? lp.flags & ~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE : lp.flags | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        if (root != r || f == lp.flags) return;
        lp.flags = f;
        try {
            wm.updateViewLayout(r, lp);
        } catch (Throwable ignored) {
            // finestra già tolta dal sistema
        }
    }

    /** Telecamera, retromarcia o chiamata: la conferma non resta davanti. */
    public static void close(String why) {
        if (isOpen()) Diag.put("auto.spegnimento", "conferma chiusa: " + why);
        remove();
    }

    private static void remove() {
        MAIN.removeCallbacks(REMOVE);
        FrameLayout r = root;
        root = null;
        if (r == null) return;
        r.setOnHierarchyChangeListener(null);
        try {
            wm.removeView(r);
        } catch (Throwable ignored) {
            // finestra già tolta dal sistema
        }
    }
}
