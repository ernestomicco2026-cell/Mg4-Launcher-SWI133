// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * "Usa come home predefinita" e "Modalità officina".
 * <ul>
 *   <li>Interruttore spento (permanente): home predefinita = home MG, niente avvio all'accensione, niente
 *       riconferma della home. Il launcher resta usabile come app normale.</li>
 *   <li>Officina (1.0.3, comune a tutte le app MG4, {@link OfficinaComune}): home MG predefinita, il launcher non viene
 *       davanti da solo, niente aggiornamenti né popup; alla fine tutto com'era.</li>
 * </ul>
 */
public final class HomeMode {
    private static final String K_ENABLED = "homePredefinita", K_UNTIL = "officinaFinoA", K_PREV = "officinaHomePrima";

    private HomeMode() {}

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences("mg4launcher", Context.MODE_PRIVATE);
    }

    /**
     * 1.0.3 (avvio prima dello sblocco): le preferenze stanno nella memoria cifrata (CE) e non si aprono prima dello
     * sblocco (IllegalStateException, il crash della SWI68 2.0.2). Prima dello sblocco si usa il valore di serie.
     */
    private static boolean ready(Context c) {
        return StartGuard.unlocked(c);
    }

    /** Interruttore salvato; prima dello sblocco il valore di serie (acceso). */
    private static boolean switchOn(Context c) {
        return !ready(c) || sp(c).getBoolean(K_ENABLED, true);
    }

    /** Valore dell'interruttore (spento anche durante l'officina). Prima dello sblocco: acceso, salvo officina comune. */
    public static boolean enabled(Context c) {
        return switchOn(c) && !officina(c);
    }

    /** Logica di avvio e riconferma della home attive? */
    public static boolean active(Context c) {
        return enabled(c) && !HomeLock.uninstalling(c);   // 1.0.4: durante la disinstallazione comanda la home MG
    }

    public static String reason(Context c) {
        if (HomeLock.uninstalling(c)) return "disinstallazione in corso";
        if (officina(c)) return "officina";
        if (!ready(c)) return "attiva (prima dello sblocco: valore di serie)";
        return sp(c).getBoolean(K_ENABLED, true) ? "attiva" : "interruttore spento";
    }

    /** 1.0.3 (allegato 1): officina attiva = officina comune di tutte le app MG4 (non c'è più quella del launcher). */
    public static boolean officina(Context c) {
        return OfficinaComune.active(c);
    }

    public static long officinaUntil(Context c) {
        return OfficinaComune.until(c);
    }

    /** Officina comune iniziata o finita (letta da OfficinaComune): home MG predefinita, poi tutto com'era. */
    static void commonChanged(Context c, boolean on, boolean open) {
        if (on) {
            apply(c, false);   // home MG di nuovo predefinita, il launcher non viene davanti da solo
            if (open) openMg(c);   // all'avvio del launcher (prima lettura) non si apre la home MG sopra l'utente
            OfficinaComune.done("home MG ridata" + (open ? " e aperta" : ""));
        } else if (switchOn(c)) {
            apply(c, true);
            openOurs(c);
            OfficinaComune.done("home del launcher di nuovo predefinita e launcher riaperto");
        } else {
            OfficinaComune.done("fine officina: interruttore della home spento come prima, niente da rimettere");
        }
    }

    /** verifica.officina (comune). */
    public static void verifica(Context c) {
        OfficinaComune.verifica(c);
    }

    public static String officinaDate(Context c) {
        return new SimpleDateFormat("dd/MM", Locale.US).format(new Date(officinaUntil(c)));
    }

    /** «Attiva fino al <giorno> alle <ora>». */
    public static String officinaDayTime(Context c, String fmt) {
        Date d = new Date(officinaUntil(c));
        return String.format(fmt, new SimpleDateFormat("dd/MM", Locale.US).format(d), new SimpleDateFormat("HH:mm", Locale.US).format(d));
    }

    /**
     * All'accensione e periodicamente: passaggio dalla vecchia officina propria (allegato 1) e lettura della chiave
     * comune con il suo osservatore.
     */
    public static void checkExpiry(Context c) {
        if (!ready(c)) {
            watchCommon(c);   // prima dello sblocco solo l'osservatore di Settings.Global
            return;
        }
        migrateOld(c);
        OfficinaComune.start(c);
    }

    /** Solo l'osservatore della chiave comune: nessuna preferenza aperta (si può chiamare prima dello sblocco). */
    public static void watchCommon(Context c) {
        OfficinaComune.watch(c);
    }

    /**
     * Allo sblocco (una sola volta, da BootAccessibility o dal ricevitore di avvio): passaggio dalla vecchia officina
     * e primo controllo completo della chiave comune.
     */
    public static void onUnlocked(Context c) {
        if (!ready(c)) return;
        if (OfficinaComune.LOCKED.unlocked(android.os.SystemClock.elapsedRealtime()))
            Diag.put("verifica.avvioBloccato", OfficinaComune.LOCKED.line());
        checkExpiry(c);   // migrateOld non ha più niente da fare dopo la prima volta; il primo checkCommon è uno solo
    }

    /** Servizio di accessibilità collegato prima dello sblocco: solo l'osservatore, il resto allo sblocco. */
    public static void onLockedStart(Context c) {
        watchCommon(c);
        OfficinaComune.LOCKED.connected(false, android.os.SystemClock.elapsedRealtime());
        Diag.put("verifica.avvioBloccato", OfficinaComune.LOCKED.line());
    }

    /** Passaggio dalla vecchia officina propria alla chiave comune. Solo dopo lo sblocco. */
    static void migrateOld(Context c) {
        if (!ready(c)) return;
        SharedPreferences s = sp(c);
        long own = s.getLong(K_UNTIL, 0);
        if (own > 0) {
            String raw = null;
            try {
                raw = android.provider.Settings.Global.getString(c.getContentResolver(), OfficinaComune.KEY);
            } catch (Throwable ignored) {
            }
            long w = OfficinaChiave.migrate(own, raw, System.currentTimeMillis());
            boolean prev = s.getBoolean(K_PREV, true);
            boolean ok = w <= 0 || OfficinaComune.write(c, w, "passaggio dalla vecchia officina");
            // il vecchio stato si cancella; l'interruttore torna quello di prima dell'officina
            s.edit().remove(K_UNTIL).remove(K_PREV).putBoolean(K_ENABLED, prev).apply();
            Diag.put("officina.stato", "passaggio dalla vecchia officina del launcher: " + (w <= 0 ? "scaduta o già coperta dalla comune, niente da scrivere"
                    : ok ? "fine " + new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(new Date(w)) + " scritta nella chiave comune"
                    : "chiave comune non scrivibile") + "; vecchio stato cancellato");
        }
    }

    /**
     * Interruttore "Usa come home predefinita". Durante l'officina (comune a tutte le app) cambia solo la scelta salvata:
     * l'officina resta, si termina con «Termina».
     */
    public static void setEnabled(Context c, boolean on) {
        if (on) HomeDefault.request(c);   // 1.0.0: solo un gesto dell'utente toglie la home a un altro launcher
        sp(c).edit().putBoolean(K_ENABLED, on).apply();
        if (officina(c)) {
            Diag.put("home.predefinita", "scelta salvata (" + (on ? "accesa" : "spenta") + "): vale alla fine dell'officina");
            return;
        }
        apply(c, on);
        if (on) openOurs(c);
        else openMg(c);
    }

    /** Accende l'officina comune per alcuni giorni (tutte le app MG4). false se la chiave non si può scrivere. */
    public static boolean startOfficina(Context c, int days) {
        long until = System.currentTimeMillis() + days * 24L * 60 * 60 * 1000;
        return OfficinaComune.write(c, until, "Impostazioni → Sistema, " + days + " giorni");
    }

    /** «Termina»: spegne l'officina comune per tutte le app. */
    public static boolean end(Context c, String why) {
        return OfficinaComune.terminate(c);
    }

    /** Effetto dell'interruttore sulla home predefinita. */
    private static void apply(Context c, boolean on) {
        // 1.0.3 (allegato 2): quando il launcher smette di decidere (officina, home MG) la chiave del tema torna «»;
        // quando torna a decidere la riscrive DayNight alla prossima sincronizzazione
        if (!on) ThemeKey.write(c, null, "il launcher smette di decidere (" + reason(c) + ")");
        else if (DayNight.instance() != null) DayNight.instance().syncSystem("il launcher torna a decidere");
        new Thread(() -> {
            if (on) {
                HomeLock.apply(c, "interruttore acceso");
            } else {
                HomeLock.release(c, officina(c) ? "officina" : "interruttore spento");
                HomeDefault.setMg(c);
            }
            diag(c);
        }, "mg4-home").start();
    }

    public static void diag(Context c) {
        if (!ready(c)) {
            // riga ridotta: solo la chiave comune, nessuna preferenza
            Diag.put("home.predefinita", officina(c) ? "MG (officina) · prima dello sblocco" : "valore di serie (nostra) · prima dello sblocco");
            return;
        }
        String v = active(c) ? "nostra" : "MG (" + (officina(c) ? "officina" : "interruttore spento") + ")";
        Diag.put("home.predefinita", v);
    }

    private static void openMg(Context c) {
        HomeLock.release(c, "home MG aperta");
        try {
            c.startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setComponent(HomeDefault.MG)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable e) {
            Diag.error("home MG", e.toString());
        }
    }

    public static void openOurs(Context c) {
        try {
            c.startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setComponent(HomeDefault.ours(c))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
        } catch (Throwable e) {
            Diag.error("avvio launcher", e.toString());
        }
    }
}
