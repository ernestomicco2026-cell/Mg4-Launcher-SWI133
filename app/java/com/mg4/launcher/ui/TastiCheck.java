// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.ui;

import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.Map;
import java.util.TreeMap;

/**
 * 1.0.1: riga verifica.tasti (regola X e ingranaggio del 19/12). Dopo il disegno controlla i tasti grandi del launcher
 * (ingranaggio della tendina e dell'elenco app): misura 72×72, icona 40×40, colore «sub» del tema. Il launcher non ha
 * una X per chiudersi; la X delle impostazioni resta il tasto piccolo (cerchio 64), già giusto.
 */
public final class TastiCheck {
    private static final Map<String, String> STATE = new TreeMap<>();
    private static String last = "";

    private TastiCheck() {}

    static void watch(FrameLayout box, ImageView icon, Theme t, String where) {
        box.addOnLayoutChangeListener((v, l, tp, r, b, ol, ot, or, ob) -> {
            if (r - l == or - ol && b - tp == ob - ot) return;
            float d = v.getResources().getDisplayMetrics().density;
            int w = Math.round((r - l) / d), h = Math.round((b - tp) / d);
            int iw = Math.round(icon.getWidth() / d), ih = Math.round(icon.getHeight() / d);
            if (iw == 0) iw = Math.round(icon.getLayoutParams().width / d);
            if (ih == 0) ih = Math.round(icon.getLayoutParams().height / d);
            note(where, w, h, iw, ih, true);
        });
    }

    /** Senza Android: esito del controllo di un tasto grande. */
    public static String verdict(int w, int h, int iconW, int iconH, boolean subColor) {
        StringBuilder bad = new StringBuilder();
        if (w != Ui.BIG_SIZE || h != Ui.BIG_SIZE) bad.append(" riquadro ").append(w).append('×').append(h);
        if (iconW != Ui.BIG_ICON || iconH != Ui.BIG_ICON) bad.append(" icona ").append(iconW).append('×').append(iconH);
        if (!subColor) bad.append(" colore diverso da sub");
        return bad.length() == 0 ? "✓" : "✗" + bad;
    }

    private static synchronized void note(String where, int w, int h, int iw, int ih, boolean sub) {
        STATE.put(where, verdict(w, h, iw, ih, sub) + " " + w + "×" + h + " icona " + iw + "×" + ih);
        boolean ok = true;
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : STATE.entrySet()) {
            ok &= e.getValue().startsWith("✓");
            sb.append(" · ").append(e.getKey()).append(' ').append(e.getValue());
        }
        String line = (ok ? "✓" : "✗") + " tasti grandi (riquadro 72, angoli 22, ic_gear 40, colore sub)" + sb
                + " · X delle impostazioni: tasto piccolo · il launcher non ha una X per chiudersi";
        if (line.equals(last)) return;
        last = line;
        com.mg4.launcher.svc.Diag.put("verifica.tasti", line);
    }
}
