// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/** 1.0.3 (aggiunta finale, punto 1): le decorazioni delle feste non chiudono mai il launcher. */
public final class FestiveGuardCheck {
    static int fails;

    static void ok(boolean c, String what) {
        System.out.println((c ? "ok   " : "NO   ") + what);
        if (!c) fails++;
    }

    public static void main(String[] a) {
        ok(!FestiveGuard.radius(0f), "raggio 0: niente gradiente");
        ok(!FestiveGuard.radius(-3f), "raggio negativo: niente gradiente");
        ok(!FestiveGuard.radius(Float.NaN) && !FestiveGuard.radius(Float.POSITIVE_INFINITY), "raggio NaN o infinito: niente gradiente");
        ok(FestiveGuard.radius(57.2f), "raggio vero: si disegna");
        ok(!FestiveGuard.finite(1f, Float.NaN) && FestiveGuard.finite(1f, 2f), "coordinate NaN riconosciute");
        ok(!FestiveGuard.grid(0f, 26f) && !FestiveGuard.grid(24f, Float.NaN) && FestiveGuard.grid(24f, 26f),
                "zone libere: passo 0 (densità 0) non fa partire la griglia infinita");

        FestiveGuard g = new FestiveGuard();
        // prova di Halloween (raggio 26 dp) e di Capodanno (34 dp) con la vista ancora a misura zero
        ok(!g.frame(0, 0, 1f, 26f) && !g.frame(0, 720, 1f, 34f), "prova di Halloween e di Capodanno con la vista a misura zero: giro saltato");
        ok(!g.frame(1920, 720, 0f, 0f), "densità 0 (raggio 0): giro saltato");
        ok(!g.frame(1920, 720, 1f, Float.NaN), "raggio NaN: giro saltato");
        ok(g.frame(1920, 720, 1f, 26f), "misure valide: si disegna");
        ok(g.skipped() == 4, "giri saltati contati");
        String v = g.verifica("halloween", true);
        ok(v.startsWith("tema halloween · prova sì · giri saltati per misure non valide 4 (ultimo: raggio non valido (NaN)) · errori 0"),
                "verifica.temaFeste prima di un errore");

        String line = g.error("IllegalArgumentException: radius must be > 0", "2026-12-31");
        ok(line != null && line.startsWith("decorazioni delle feste spente fino al prossimo avvio"), "primo errore: riga tema.errore");
        ok(g.off() && !g.frame(1920, 720, 1f, 26f), "dopo un errore le decorazioni restano spente");
        ok(g.error("altro", "2026-12-31") == null, "tema.errore una sola volta al giorno");
        ok(g.error("altro", "2027-01-01") != null, "il giorno dopo di nuovo una riga");
        ok(g.verifica("capodanno", false).endsWith("errori 3 (altro) · decorazioni spente fino al prossimo avvio"), "verifica.temaFeste dopo gli errori");

        System.out.println(fails == 0 ? "TUTTE OK" : fails + " PROVE NON RIUSCITE");
        System.exit(fails == 0 ? 0 : 1);
    }
}
