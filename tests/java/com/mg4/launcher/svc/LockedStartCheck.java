// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.3 (avvio prima dello sblocco): «servizio connesso → osservatore scatta → sblocco» con utente bloccato.
 * Zero accessi alle preferenze prima dello sblocco; migrateOld e checkCommon una sola volta dopo lo sblocco.
 * Il finto launcher qui sotto fa gli stessi passi di HomeMode.onLockedStart / OfficinaComune.check / HomeMode.onUnlocked.
 */
public final class LockedStartCheck {
    static int fails;

    static void ok(boolean c, String what) {
        System.out.println((c ? "ok   " : "NO   ") + what);
        if (!c) fails++;
    }

    /** Finto launcher: conta accessi alle preferenze, migrateOld e checkCommon. */
    static final class Fake {
        final LockedStart ls = new LockedStart();
        boolean unlocked;
        int prefsLocked, prefs, migrate, check;
        boolean firstCheck;

        void prefsAccess() {
            if (!unlocked) prefsLocked++;   // sul vero Android: IllegalStateException
            prefs++;
        }

        void serviceConnected(long now) {
            if (!unlocked) ls.connected(false, now);   // solo l'osservatore, nessuna preferenza
            else unlockedNow(now);
        }

        void observerFired(long now) {
            if (!ls.observer(unlocked, now)) return;   // rimandato
            checkCommon();
        }

        void unlockedNow(long now) {
            unlocked = true;
            ls.unlocked(now);
            migrateOld();
            if (!firstCheck) {
                firstCheck = true;
                checkCommon();
            }
        }

        void migrateOld() {
            prefsAccess();
            migrate++;
        }

        void checkCommon() {
            prefsAccess();   // HomeMode.commonChanged / enabled
            check++;
        }
    }

    public static void main(String[] a) {
        Fake f = new Fake();
        f.serviceConnected(1000);
        f.observerFired(1500);
        f.observerFired(2500);
        ok(f.prefsLocked == 0 && f.migrate == 0 && f.check == 0, "prima dello sblocco: zero accessi alle preferenze, niente migrateOld né checkCommon");
        ok(f.ls.deferred() == 3, "accessi rimandati contati (collegamento + 2 osservatori)");
        ok(f.ls.line().startsWith("utente non ancora sbloccato"), "riga di verifica prima dello sblocco");
        f.unlockedNow(13_500);
        ok(f.prefsLocked == 0, "nessun accesso alle preferenze a utente bloccato");
        ok(f.migrate == 1 && f.check == 1, "allo sblocco migrateOld e checkCommon una sola volta");
        ok(f.ls.line().equals("accessi rimandati allo sblocco 3 · sblocco arrivato dopo 12.5 s · migrateOld e checkCommon fatti allo sblocco"),
                "verifica.avvioBloccato: accessi rimandati e secondi (Locale.US)");
        f.observerFired(20_000);
        ok(f.check == 2 && f.migrate == 1, "dopo lo sblocco l'osservatore controlla subito, migrateOld non si ripete");
        ok(!f.ls.unlocked(30_000), "un secondo avviso di sblocco non rifà il primo controllo");

        Fake g = new Fake();
        g.unlocked = true;
        g.serviceConnected(500);
        ok(g.migrate == 1 && g.check == 1 && g.ls.line().startsWith("avvio a utente già sbloccato"), "avvio a utente già sbloccato: tutto subito");

        Fake h = new Fake();
        h.serviceConnected(0);
        h.unlocked = true;   // sblocco arrivato senza il suo avviso: lo scopre l'osservatore
        h.observerFired(4000);
        ok(h.check == 1 && h.prefsLocked == 0, "sblocco senza avviso: l'osservatore fa il primo controllo");

        System.out.println(fails == 0 ? "TUTTE OK" : fails + " PROVE NON RIUSCITE");
        System.exit(fails == 0 ? 0 : 1);
    }
}
