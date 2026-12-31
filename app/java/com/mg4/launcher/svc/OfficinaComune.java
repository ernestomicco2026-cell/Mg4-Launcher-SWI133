// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 1.0.3 (allegato 1, regola comune di tutte le app MG4): una sola officina, comune.
 * Settings.Global «mg4_officina_fino» = ora di fine in millisecondi UTC, scritta come testo (vuota, 0, non numerica o
 * passata = spenta); «mg4_officina_da» = pacchetto dell'app che l'ha accesa (solo per i log). Qualunque app MG4 (e lo
 * Store) la accende e la spegne per tutte: il launcher la scrive da Impostazioni → Sistema e la segue dal vivo con un
 * ContentObserver. Settings.Global si legge anche prima dello sblocco (nessuna lettura della memoria CE).
 */
public final class OfficinaComune {
    public static final String KEY = "mg4_officina_fino", KEY_DA = "mg4_officina_da";
    private static volatile String lastDone = "nessuna azione";
    private static volatile long lastDayLine;

    private static ContentObserver observer;
    private static Handler handler;
    private static volatile long known = -1;   // ultima fine vista (0 = nessuna)
    private static final Runnable[] expiry = new Runnable[1];

    private OfficinaComune() {}

    public static long until(Context c) {
        try {
            return OfficinaChiave.until(Settings.Global.getString(c.getContentResolver(), KEY), System.currentTimeMillis());
        } catch (Throwable e) {
            return 0;
        }
    }

    public static boolean active(Context c) {
        return until(c) > 0;
    }

    /** Il launcher può scrivere la chiave (WRITE_SECURE_SETTINGS con la firma platform). */
    public static boolean canWrite(Context c) {
        try {
            return c.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) == android.content.pm.PackageManager.PERMISSION_GRANTED;
        } catch (Throwable e) {
            return false;
        }
    }

    private static String raw(Context c, String key) {
        try {
            String v = Settings.Global.getString(c.getContentResolver(), key);
            return v == null ? "" : v;
        } catch (Throwable e) {
            return "";
        }
    }

    /** Accende l'officina per tutte le app fino a {@code until}. false se la chiave non si può scrivere. */
    public static boolean write(Context c, long until, String why) {
        if (!canWrite(c)) {
            Diag.put("officina.stato", "non scritta: manca il permesso di scrivere le impostazioni di sistema (" + why + ")");
            return false;
        }
        try {
            boolean ok = Settings.Global.putString(c.getContentResolver(), KEY, String.valueOf(until));
            Settings.Global.putString(c.getContentResolver(), KEY_DA, c.getPackageName());
            return ok;
        } catch (Throwable e) {
            Diag.put("officina.stato", "non scritta: " + e.getClass().getSimpleName() + " (" + why + ")");
            return false;
        }
    }

    /** «Termina»: scrive «0». */
    public static boolean terminate(Context c) {
        return write(c, 0, "Termina");
    }

    /** Cosa ha fatto il launcher all'ultimo cambio (per verifica.officina). */
    static void done(String what) {
        lastDone = what;
    }

    /** verifica.officina: chiave letta, permesso, osservatore, stato, cosa ha fatto il launcher. */
    public static void verifica(Context c) {
        long u = until(c);
        String r = raw(c, KEY), da = raw(c, KEY_DA);
        Diag.put("verifica.officina", "chiave «" + (r.isEmpty() ? "vuota" : r) + "» · permesso di scrivere " + (canWrite(c) ? "sì" : "no")
                + " · osservatore " + (observer != null ? "registrato" : "no") + " · " + (u > 0 ? "accesa fino al "
                + new SimpleDateFormat("dd/MM HH:mm", Locale.US).format(new Date(u)) + (da.isEmpty() ? "" : " da " + da) : "spenta")
                + " · launcher: " + lastDone);
    }

    /** 1.0.3: regole dell'avvio prima dello sblocco (una sola per processo). */
    static final LockedStart LOCKED = new LockedStart();
    private static boolean firstCheck;

    /**
     * Osservatore della chiave comune (solo Settings.Global, leggibile anche prima dello sblocco). Non apre preferenze:
     * si può chiamare dal servizio di accessibilità appena collegato.
     */
    public static synchronized void watch(Context c) {
        Context app = c.getApplicationContext();
        if (observer != null) return;
        handler = new Handler(Looper.getMainLooper());
        observer = new ContentObserver(handler) {
            @Override
            public void onChange(boolean selfChange) {
                check(app, "cambio");
            }
        };
        try {
            app.getContentResolver().registerContentObserver(Settings.Global.getUriFor(KEY), false, observer);
        } catch (Throwable e) {
            Diag.error("officina.comune", "ascolto non riuscito: " + e.getClass().getSimpleName());
        }
    }

    /** All'avvio, a utente sbloccato: osservatore (se manca) e primo controllo completo, una sola volta. */
    public static synchronized void start(Context c) {
        Context app = c.getApplicationContext();
        watch(app);
        if (!StartGuard.unlocked(app)) return;   // il primo controllo lo fa lo sblocco
        if (firstCheck) return;
        firstCheck = true;
        check(app, "avvio");
    }

    static void check(Context app, String why) {
        // prima dello sblocco: niente preferenze (HomeMode le aprirebbe); il controllo completo si fa allo sblocco
        if (!LOCKED.observer(StartGuard.unlocked(app), android.os.SystemClock.elapsedRealtime())) {
            Diag.put("verifica.avvioBloccato", LOCKED.line());
            return;
        }
        long u = until(app);
        long was = known;
        known = u;
        if (expiry[0] != null) handler.removeCallbacks(expiry[0]);
        if (u > 0) {
            expiry[0] = () -> check(app, "scadenza");
            handler.postDelayed(expiry[0], Math.min(u - System.currentTimeMillis() + 1000, 24L * 3600_000L));
        }
        String da = raw(app, KEY_DA);
        if (was == u) {
            // mentre è attiva, al massimo una riga al giorno
            long day = System.currentTimeMillis() / 86_400_000L;
            if (u > 0 && day != lastDayLine) {
                lastDayLine = day;
                Diag.put("officina.stato", "accesa da " + (da.isEmpty() ? "?" : da) + " fino al " + new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(new Date(u)));
            }
            verifica(app);
            return;
        }
        if (u > 0) {
            lastDayLine = System.currentTimeMillis() / 86_400_000L;
            Diag.put("officina.stato", "accesa da " + (da.isEmpty() ? "?" : da) + " fino al " + new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(new Date(u)));
            if (was <= 0) HomeMode.commonChanged(app, true, was == 0);   // alla prima lettura niente home MG aperta
        } else if (was > 0) {
            Diag.put("officina.stato", "spenta (" + (System.currentTimeMillis() >= was ? "scaduta" : "Termina da " + (da.isEmpty() ? "?" : da)) + ")");
            HomeMode.commonChanged(app, false, true);
        } else if ("avvio".equals(why)) {
            Diag.put("officina.stato", "spenta");
        }
        verifica(app);
    }
}
