// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import android.content.Context;
import android.provider.Settings;

/**
 * 1.0.3 (allegato 2, regola comune): il tema deciso dal launcher per le altre app MG4. Oltre a UiModeManager il launcher
 * scrive Settings.Global «mg4_tema» = «giorno» o «notte» a ogni cambio, e «» quando smette di decidere (officina, home MG
 * tornata predefinita, launcher disattivato o in disinstallazione). Si scrive solo se il valore cambia.
 */
public final class ThemeKey {
    public static final String KEY = "mg4_tema";
    private static volatile String written;
    private static volatile String last = "non ancora scritta";

    private ThemeKey() {}

    /** Senza Android: valore della chiave. day null = tema non ancora deciso (si lascia com'è: null). */
    public static String value(Boolean day, boolean deciding) {
        if (!deciding) return "";
        if (day == null) return null;
        return day ? "giorno" : "notte";
    }

    /** Scrive la chiave se cambia. why per il log. */
    public static void write(Context c, Boolean day, String why) {
        // 1.0.3: il valore dipende dalle impostazioni del launcher (memoria CE): si calcola solo dopo lo sblocco
        if (!StartGuard.unlocked(c)) {
            Diag.put("tema.chiave", "rimandata allo sblocco · " + why);
            return;
        }
        String v = value(day, HomeMode.active(c));
        if (v == null) return;
        String now = read(c);
        if (v.equals(now) && v.equals(written)) return;
        boolean ok;
        try {
            ok = Settings.Global.putString(c.getContentResolver(), KEY, v);
        } catch (Throwable e) {
            ok = false;
        }
        written = ok ? v : written;
        last = (ok ? "scritta «" + v + "»" : "non scritta (manca il permesso di scrivere le impostazioni di sistema)") + " · " + why;
        Diag.put("tema.chiave", last);
    }

    public static String read(Context c) {
        try {
            String v = Settings.Global.getString(c.getContentResolver(), KEY);
            return v == null ? "" : v;
        } catch (Throwable e) {
            return "";
        }
    }

    /** Per verifica.tema: chiave scritta sì/no e uguale al tema deciso. */
    public static String verifica(Context c, Boolean day) {
        String want = value(day, HomeMode.active(c));
        String now = read(c);
        boolean same = want == null || want.equals(now);
        return "mg4_tema «" + now + "» · " + (same ? "uguale al tema deciso" : "DIVERSA dal tema deciso («" + want + "»)") + " · " + last;
    }
}
