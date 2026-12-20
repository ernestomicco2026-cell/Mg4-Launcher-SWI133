// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.apps;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;

import com.mg4.launcher.svc.Diag;

import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * 1.0.1: icone delle app MG4 secondo il tema (regola comune del 19/12). Tema chiaro: l'icona chiara indicata dal
 * meta-data {@code mg4.icona_giorno} dell'app; tema scuro: android:icon, che è la scura. Un'app senza il meta-data
 * (versione vecchia, o app di altri autori) si mostra con la sua icona di sempre. Le icone di AllGo, SAIC e delle app
 * esterne non si toccano.
 */
public final class AppIcons {
    public static final String META = "mg4.icona_giorno";

    private AppIcons() {}

    /** Pacchetto di un'app MG4 (com.mg4.*, it.mg4.*). Serve solo per contare quelle ancora senza meta-data. */
    public static boolean mg4Package(String pkg) {
        return pkg != null && (pkg.startsWith("com.mg4.") || pkg.startsWith("it.mg4."));
    }

    /** Risorsa dell'icona chiara dichiarata dall'app, 0 se non c'è. */
    public static int dayIconRes(Context c, String pkg) {
        try {
            ApplicationInfo ai = c.getPackageManager().getApplicationInfo(pkg, PackageManager.GET_META_DATA);
            return ai.metaData == null ? 0 : ai.metaData.getInt(META, 0);
        } catch (Throwable e) {
            return 0;
        }
    }

    /** true se l'app ha le due icone (meta-data presente): allora va mostrata nella variante del tema, senza ritocchi. */
    public static boolean themed(Context c, String pkg) {
        return dayIconRes(c, pkg) != 0;
    }

    /**
     * Icona da mostrare. Con il tema chiaro e il meta-data: l'icona chiara dell'app; altrimenti l'icona di sempre
     * (dell'attività se nota, se no dell'app). Null se l'app non c'è.
     */
    public static Drawable forTheme(Context c, String pkg, ComponentName cn, boolean day, String where) {
        PackageManager pm = c.getPackageManager();
        int res = dayIconRes(c, pkg);
        Drawable d = null;
        if (day && res != 0) {
            try {
                d = pm.getResourcesForApplication(pkg).getDrawable(res, null);
            } catch (Throwable ignored) {
                d = null;   // risorsa sparita: si torna all'icona normale
            }
        }
        boolean light = d != null;
        if (d == null) {
            try {
                d = cn != null ? pm.getActivityIcon(cn) : pm.getApplicationIcon(pkg);
            } catch (Throwable e) {
                return null;
            }
        }
        note(where, pkg, day, res != 0, light);
        return d;
    }

    // ---- verifica.icone: una riga sola, scritta quando cambia -----------------------------------------------------
    private static final Map<String, String> SEEN = new TreeMap<>();
    private static String lastLine = "";
    private static boolean lastDay;
    private static String barSizes = "";

    /** Misure delle icone nella barra in basso (tasti originali e scorciatoie alle app), per la riga di verifica. */
    public static synchronized void barSizes(String sizes) {
        barSizes = sizes;
        write();
    }

    private static synchronized void note(String where, String pkg, boolean day, boolean meta, boolean light) {
        if (day != lastDay) {
            SEEN.clear();
            lastDay = day;
        }
        String state = !meta ? (mg4Package(pkg) ? "senza" : null) : (day == light ? "giusta" : "sbagliata");
        if (state == null) return;   // app di altri autori: resta com'è, non si conta
        SEEN.put(where + ":" + pkg, state);
        write();
    }

    private static void write() {
        int ok = 0, wrong = 0;
        TreeSet<String> without = new TreeSet<>(), bad = new TreeSet<>();
        for (Map.Entry<String, String> e : SEEN.entrySet()) {
            String pkg = e.getKey().substring(e.getKey().indexOf(':') + 1);
            if ("giusta".equals(e.getValue())) ok++;
            else if ("sbagliata".equals(e.getValue())) {
                wrong++;
                bad.add(pkg);
            } else without.add(pkg);
        }
        boolean sizesOk = barSizes.isEmpty() || !barSizes.contains("diverse");
        String line = (wrong == 0 && sizesOk ? "✓" : "✗") + " tema " + (lastDay ? "chiaro" : "scuro")
                + " · icone MG4 con la variante giusta " + ok
                + (wrong > 0 ? " · variante sbagliata " + wrong + " " + bad : "")
                + " · senza meta-data " + without.size() + (without.isEmpty() ? "" : " " + without)
                + (barSizes.isEmpty() ? "" : " · barra " + barSizes);
        if (line.equals(lastLine)) return;
        lastLine = line;
        Diag.put("verifica.icone", line);
    }
}
