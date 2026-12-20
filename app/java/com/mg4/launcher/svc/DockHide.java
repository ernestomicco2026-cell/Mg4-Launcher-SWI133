// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;

/**
 * 1.3.4 (issue #57, decisione di Ernesto): opzione «Nascondi sempre il dock di sistema», SPENTA di serie.
 * <p>
 * Accesa: Settings.Global "policy_control" = "immersive.navigation=*", così Android tiene nascosta la barra di
 * navigazione (il dock SAIC a sinistra) su tutte le app; Indietro e Home restano con i gesti del launcher. Il launcher
 * ha la firma platform (WRITE_SECURE_SETTINGS). È l'unico punto del launcher che tocca policy_control.
 * <p>
 * Mai lasciare il sistema cambiato: al momento dell'accensione si salva il valore che c'era (anche "assente") e lo si
 * rimette quando l'opzione si spegne, prima della disinstallazione (pulsante Disinstalla), prima di un aggiornamento
 * installato dal launcher e a ogni avvio se l'opzione risulta spenta. Ogni errore: riga dock.sistema e nient'altro
 * (il launcher fa quello che faceva prima).
 * <p>
 * 1.4.1 (punto 4, SWI133 #3): il dock va tolto nelle altre app ma deve restare nel launcher originale SAIC
 * (com.saicmotor.hmi.launcher, letto dal firmware R69; sulla SWI133 lo stesso pacchetto in launcher_my24_P 0.9.0_EH32_MCE24, R36). Il launcher scrive solo le SUE parti nella voce
 * «immersive.navigation» («*» e l'eccezione «-com.saicmotor.hmi.launcher») e conserva tutto il resto scritto da altre app
 * (MG4 Control, MG4 Camera Mod…); spegnendo l'opzione toglie solo le parti che aveva aggiunto lui. Dopo ogni scrittura
 * il valore si rilegge e va nel log dock.sistema.
 */
public final class DockHide {
    public static final String KEY = "policy_control";
    /** Valore scritto dalla 1.3.4 alla 1.4.0 (tutto il valore, senza eccezioni). */
    public static final String VALUE = "immersive.navigation=*";
    static final String NAV = "immersive.navigation";
    /** 1.4.1: eccezione per il launcher originale SAIC. */
    public static final String OUR_EXC = "-" + BootWatcher.MG_HOME;
    private static final String FILE = "mg4_dock";
    private static final String APPLIED = "applicato", PREV = "prima", PREV_NULL = "prima_assente";
    /** 1.4.1: parti aggiunte dal launcher («*» e l'eccezione); assenti = scritto da una versione vecchia (tutto il valore). */
    private static final String ADDED_STAR = "aggiunto_tutte", ADDED_EXC = "aggiunta_eccezione";
    /** 1.0.1: eccezioni aggiunte per le altre app SAIC originali (elenco separato da virgole). */
    private static final String ADDED_SAIC = "aggiunte_app_saic";

    private DockHide() {}

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    static String read(Context c) {
        return Settings.Global.getString(c.getContentResolver(), KEY);
    }

    static boolean write(Context c, String v) {
        return Settings.Global.putString(c.getContentResolver(), KEY, v);
    }

    /** Il launcher ha messo le sue parti e non le ha ancora tolte? */
    public static boolean applied(Context c) {
        return sp(c).getBoolean(APPLIED, false);
    }

    /** Mette il sistema d'accordo con l'opzione (all'avvio, dopo il cambio nelle impostazioni o di profilo). */
    public static synchronized void sync(Context c, String why) {
        boolean on = new com.mg4.launcher.ui.Prefs(c).hideDock();
        if (on) apply(c, why);
        else restore(c, why);
    }

    // ---- 1.4.1 (punto 4): parti del valore -------------------------------------------------------------------------

    /** Elementi della voce immersive.navigation (vuota se non c'è). */
    static java.util.List<String> navItems(String v) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (v == null) return out;
        for (String part : v.split(":")) {
            String p = part.trim();
            if (!p.startsWith(NAV + "=")) continue;
            for (String it : p.substring(NAV.length() + 1).split(",")) if (!it.trim().isEmpty()) out.add(it.trim());
        }
        return out;
    }

    /** Il valore ha le parti del launcher: dock nascosto su tutte le app tranne il launcher originale. */
    public static boolean ourPartsIn(String v) {
        java.util.List<String> n = navItems(v);
        return n.contains("*") && n.contains(OUR_EXC);
    }

    /** Rifà il valore con la voce immersive.navigation nuova (null = togliere la voce), le altre voci come sono. */
    static String withNav(String v, java.util.List<String> nav) {
        StringBuilder b = new StringBuilder();
        boolean placed = false;
        if (v != null) for (String part : v.split(":")) {
            String p = part.trim();
            if (p.isEmpty()) continue;
            if (p.startsWith(NAV + "=")) {
                if (placed || nav == null || nav.isEmpty()) continue;
                p = NAV + "=" + android.text.TextUtils.join(",", nav);
                placed = true;
            }
            b.append(b.length() == 0 ? "" : ":").append(p);
        }
        if (!placed && nav != null && !nav.isEmpty()) b.append(b.length() == 0 ? "" : ":").append(NAV).append('=').append(android.text.TextUtils.join(",", nav));
        return b.length() == 0 ? null : b.toString();
    }

    /** Aggiunge le parti del launcher: {valore nuovo, «*» aggiunto (1/0), eccezione aggiunta (1/0)}. */
    static Object[] merge(String v) {
        return merge(v, java.util.Collections.<String>emptyList());
    }

    /**
     * 1.0.1 (issue MG4-Energy #3): come {@link #merge(String)}, più un'eccezione per ogni altra app SAIC originale, così
     * la barra laterale resta nelle app SAIC e sparisce solo nelle app esterne. {valore, «*», eccezione, eccezioni SAIC
     * aggiunte (List)}.
     */
    static Object[] merge(String v, java.util.List<String> saic) {
        java.util.List<String> n = navItems(v);
        boolean star = !n.contains("*"), exc = !n.contains(OUR_EXC);
        if (star) n.add(0, "*");
        if (exc) n.add(OUR_EXC);
        java.util.List<String> added = new java.util.ArrayList<>();
        for (String e : saic) if (!OUR_EXC.equals(e) && !n.contains(e)) {
            n.add(e);
            added.add(e);
        }
        return new Object[]{withNav(v, n), star, exc, added};
    }

    /** Toglie solo le parti aggiunte dal launcher. */
    static String unmerge(String v, boolean star, boolean exc) {
        return unmerge(v, star, exc, java.util.Collections.<String>emptyList());
    }

    static String unmerge(String v, boolean star, boolean exc, java.util.Collection<String> saic) {
        java.util.List<String> n = navItems(v);
        if (star) n.remove("*");
        if (exc) n.remove(OUR_EXC);
        n.removeAll(saic);
        return withNav(v, n);
    }

    /** 1.0.1: eccezioni «-pacchetto» per le app SAIC originali installate (pacchetti com.saicmotor.*), in ordine. */
    static java.util.List<String> saicExceptions(Context c) {
        java.util.TreeSet<String> out = new java.util.TreeSet<>();
        try {
            for (android.content.pm.ApplicationInfo ai : c.getPackageManager().getInstalledApplications(0))
                if (saicPackage(ai.packageName)) out.add("-" + ai.packageName);
        } catch (Throwable ignored) {
            // elenco non leggibile: resta solo l'eccezione del launcher originale
        }
        return new java.util.ArrayList<>(out);
    }

    /** App SAIC originale (la barra laterale resta), senza Android. */
    public static boolean saicPackage(String pkg) {
        return pkg != null && pkg.startsWith("com.saicmotor.");
    }

    /** Tutte le eccezioni volute sono nel valore. */
    static boolean allIn(String v, java.util.List<String> saic) {
        java.util.List<String> n = navItems(v);
        return n.contains("*") && n.contains(OUR_EXC) && n.containsAll(saic);
    }

    private static java.util.Set<String> addedSaic(SharedPreferences p) {
        java.util.Set<String> out = new java.util.HashSet<>();
        for (String e : p.getString(ADDED_SAIC, "").split(",")) if (!e.trim().isEmpty()) out.add(e.trim());
        return out;
    }

    /** 1.0.1 (verifica.energia): la barra laterale resta nelle app SAIC (opzione spenta, o eccezioni presenti)? */
    public static boolean keepsSaicBar(Context c) {
        try {
            if (!new com.mg4.launcher.ui.Prefs(c).hideDock()) return true;
            return allIn(read(c), saicExceptions(c));
        } catch (Throwable e) {
            return false;
        }
    }

    private static void apply(Context c, String why) {
        try {
            SharedPreferences p = sp(c);
            String now = read(c);
            java.util.List<String> saic = saicExceptions(c);
            if (allIn(now, saic)) {
                if (!p.getBoolean(APPLIED, false)) p.edit().putBoolean(APPLIED, true).putBoolean(ADDED_STAR, false).putBoolean(ADDED_EXC, false).commit();
                Diag.putSettled("dock.sistema", "nascosto tranne il launcher originale (già) · " + why + " · " + show(now));
                return;
            }
            boolean legacy = p.getBoolean(APPLIED, false) && !p.contains(ADDED_STAR);
            if (!p.getBoolean(APPLIED, false)) {
                // valore di prima salvato PRIMA di scrivere (commit: sul disco subito)
                p.edit().putString(PREV, now).putBoolean(PREV_NULL, now == null).putBoolean(APPLIED, true).commit();
            }
            Object[] m = merge(now, saic);
            boolean star = (Boolean) m[1] || legacy && VALUE.equals(now), exc = (Boolean) m[2];
            @SuppressWarnings("unchecked") java.util.List<String> added = (java.util.List<String>) m[3];
            // con un valore della 1.4.0 il «*» era nostro: resta nostro
            boolean ok = write(c, (String) m[0]);
            String back = read(c);
            ok = ok && allIn(back, saic);
            if (ok) {
                java.util.Set<String> all = addedSaic(p);
                all.addAll(added);
                p.edit().putBoolean(ADDED_STAR, star || p.getBoolean(ADDED_STAR, false)).putBoolean(ADDED_EXC, exc || p.getBoolean(ADDED_EXC, false))
                        .putString(ADDED_SAIC, android.text.TextUtils.join(",", all)).commit();
            }
            Diag.put("dock.sistema", (ok ? "nascosto nelle app esterne, resta nelle " + (saic.size() + (saic.contains(OUR_EXC) ? 0 : 1)) + " app SAIC" : "scrittura non riuscita") + " · " + why
                    + " · riletto: " + show(back) + " · parti nostre: " + (star ? "«*» " : "") + (exc ? "«" + OUR_EXC + "» " : "")
                    + (added.isEmpty() ? "" : added.size() + " eccezioni SAIC ") + (star || exc || !added.isEmpty() ? "" : "nessuna nuova")
                    + (legacy ? " · aggiornato dal valore della 0.6.0" : ""));
            if (!ok) restore(c, "scrittura non riuscita");
        } catch (Throwable e) {
            Diag.put("dock.sistema", "errore all'accensione (" + e.getClass().getSimpleName() + "): " + why);
            try {
                restore(c, "errore all'accensione");
            } catch (Throwable ignored) {
            }
        }
    }

    /** Toglie le parti del launcher (o rimette il valore di prima, se scritto dalla 1.4.0). Sicura da chiamare sempre. */
    public static synchronized void restore(Context c, String why) {
        try {
            SharedPreferences p = sp(c);
            if (!p.getBoolean(APPLIED, false)) return;
            String prev = p.getBoolean(PREV_NULL, true) ? null : p.getString(PREV, null);
            String now = read(c);
            boolean ok = true;
            String note;
            if (!p.contains(ADDED_STAR)) {
                // valore della 1.4.0: si rimette quello di prima solo se nessuno l'ha cambiato
                if (VALUE.equals(now)) ok = write(c, prev);
                note = VALUE.equals(now) ? "valore di prima: " + show(prev) : "cambiato da altri: lasciato";
            } else {
                String want = unmerge(now, p.getBoolean(ADDED_STAR, false), p.getBoolean(ADDED_EXC, false), addedSaic(p));
                boolean same = want == null ? now == null : want.equals(now);
                if (!same) ok = write(c, want);
                note = "tolte solo le parti nostre";
            }
            if (ok) p.edit().putBoolean(APPLIED, false).remove(PREV).remove(PREV_NULL).remove(ADDED_STAR).remove(ADDED_EXC).remove(ADDED_SAIC).commit();
            Diag.put("dock.sistema", (ok ? "rimesso com'era" : "ripristino non riuscito (si riprova al prossimo avvio)")
                    + " · " + why + " · " + note + " · riletto: " + show(read(c)));
        } catch (Throwable e) {
            Diag.put("dock.sistema", "errore nel ripristino (" + e.getClass().getSimpleName() + "): " + why);
        }
    }

    private static String show(String v) {
        return v == null ? "assente" : v.isEmpty() ? "vuoto" : v;
    }

    /** Testo per il Controllo funzioni / diagnostica. */
    public static String checkText(Context c) {
        boolean on = new com.mg4.launcher.ui.Prefs(c).hideDock();
        String now;
        try {
            now = read(c);
        } catch (Throwable e) {
            now = "non leggibile";
        }
        // 1.4.1 (punto 4): si guardano solo le parti del launcher
        return "opzione " + (on ? "accesa" : "spenta") + " · parti nostre (" + NAV + "=*," + OUR_EXC + ") "
                + (ourPartsIn(now) ? "presenti" : "assenti") + " · " + KEY + " = " + show(now)
                + (applied(c) ? "" : " · nessuna parte scritta dal launcher");
    }
}
