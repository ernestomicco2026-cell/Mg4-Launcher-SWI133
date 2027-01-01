// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/** 1.0.4 (punto 1): tabella giusta della levetta e del volume, gesti che SystemUI manda con un altro codice. */
public final class V104LeverCheck {
    static int fails;

    static void ok(boolean c, String what) {
        System.out.println((c ? "ok   " : "NO   ") + what);
        if (!c) fails++;
    }

    public static void main(String[] a) {
        for (int v : new int[]{297, 298}) {
            ok(LeverRoute.action(true, v) == LeverRoute.NONE && LeverRoute.volume(true, v), v + " = volume: nessuna azione");
            ok(LeverRoute.route(LeverRoute.action(true, v), "1|fm:101500||1", "1|fm:101500||1", true, false, 3) == LeverRoute.R_NONE,
                    v + " con la radio: nessun instradamento");
        }
        ok(!LeverRoute.volume(false, 297) && !LeverRoute.volume(true, 300), "volume solo dall'avviso SAIC 297/298");
        ok(LeverRoute.action(true, 300) == LeverRoute.NEXT && LeverRoute.action(true, 299) == LeverRoute.PREV && LeverRoute.action(true, 301) == LeverRoute.PRESS,
                "300 avanti, 299 indietro, 301 pressione");
        String b = LeverRoute.signature(2, "", "brano 3", true);
        ok(LeverRoute.route(LeverRoute.NEXT, b, b, false, false, 0) == LeverRoute.R_SOURCE, "USB ferma: avanti lo esegue il launcher (un comando)");
        ok(LeverRoute.route(LeverRoute.NEXT, b, LeverRoute.signature(2, "", "brano 4", true), false, false, 0) == LeverRoute.R_CAR,
                "USB già cambiata dall'auto: niente");
        ok(LeverRoute.route(LeverRoute.PRESS, b, b, false, true, 0) == LeverRoute.R_SOURCE, "pressione con USB: play/pausa");
        // SWI133, punto 1d: 300 con SystemUI 5 = avanti; 300 con SystemUI 10 = niente; 300 senza SystemUI = avanti
        long down = 10_000, check = 10_600;
        ok(!LeverRoute.sysConflict(LeverRoute.NEXT, 5, 10_020, down, check), "300 con SystemUI 5: avanti");
        ok(LeverRoute.sysConflict(LeverRoute.NEXT, 10, 10_020, down, check), "300 con SystemUI 10: niente");
        ok(!LeverRoute.sysConflict(LeverRoute.NEXT, -1, 0, down, check), "300 senza SystemUI: avanti");
        ok(!LeverRoute.sysConflict(LeverRoute.PREV, 4, 9_700, down, check) && LeverRoute.sysConflict(LeverRoute.PREV, 13, 9_700, down, check),
                "299 con SystemUI 4 avanti / 13 niente (anche se arriva poco prima della pressione)");
        ok(!LeverRoute.sysConflict(LeverRoute.NEXT, 10, 5_000, down, check), "un codice di SystemUI di un gesto vecchio non conta");
        ok(!LeverRoute.sysConflict(LeverRoute.PRESS, 9, 10_020, down, check), "la pressione (301) non guarda SystemUI");
        System.out.println(fails == 0 ? "TUTTE OK" : fails + " PROVE NON RIUSCITE");
        System.exit(fails == 0 ? 0 : 1);
    }
}
