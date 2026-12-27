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
 * 1.0.2 (aggiunta G): «Modalità officina per tutte le app», chiave comune con MG4 Store.
 * Settings.Global «mg4_officina_fino» = ora di fine in millisecondi (UTC, testo). Vuota, 0 o passata = nessuna officina
 * comune. La scrive solo lo Store: il launcher la legge e ne segue i cambi, non la scrive mai. Il launcher è in officina
 * se è attiva la sua (1/3/7 giorni, HomeMode) OPPURE quella comune.
 */
public final class OfficinaComune {
    public static final String KEY = "mg4_officina_fino";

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

    /** All'avvio: legge la chiave e ne segue i cambi. */
    public static synchronized void start(Context c) {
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
        check(app, "avvio");
    }

    static void check(Context app, String why) {
        long u = until(app);
        long was = known;
        known = u;
        if (expiry[0] != null) handler.removeCallbacks(expiry[0]);
        if (u > 0) {
            expiry[0] = () -> check(app, "scadenza");
            handler.postDelayed(expiry[0], Math.min(u - System.currentTimeMillis() + 1000, 24L * 3600_000L));
        }
        if (was == u) return;
        if (u > 0) {
            Diag.put("officina.comune", "attiva fino al " + new SimpleDateFormat("dd/MM HH:mm", Locale.US).format(new Date(u)) + " (" + why + ")");
            if (was <= 0) HomeMode.commonChanged(app, true, was == 0);   // alla prima lettura niente home MG aperta
        } else if (was > 0) {
            Diag.put("officina.comune", (System.currentTimeMillis() >= was ? "finita" : "annullata") + " (" + why + ")");
            HomeMode.commonChanged(app, false, true);
        } else if ("avvio".equals(why)) {
            Diag.put("officina.comune", "nessuna (" + why + ")");
        }
        HomeMode.verifica(app);
    }
}
