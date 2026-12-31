// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.Locale;

/**
 * 1.0.3 (aggiunta «avvio prima dello sblocco», come la correzione della SWI68 2.0.3): regole senza Android per
 * l'officina comune all'accensione. Il servizio di accessibilità parte prima che l'utente sia sbloccato, quando le
 * preferenze (memoria cifrata CE) non si possono aprire. Prima dello sblocco si registra solo l'osservatore di
 * Settings.Global; il passaggio dalla vecchia officina (migrateOld) e il primo controllo completo (checkCommon) si fanno
 * una sola volta, allo sblocco. Provata a parte (tests/java).
 */
public final class LockedStart {
    private boolean unlocked, firstDone, sawLocked;
    private int deferred;
    private long lockedAt = -1, unlockedAt = -1;

    /** Servizio collegato (o ricevitore di avvio). true = si può fare subito il controllo completo. */
    public synchronized boolean connected(boolean unlockedNow, long now) {
        if (!unlockedNow) {
            if (!sawLocked) lockedAt = now;
            sawLocked = true;
            deferred++;   // migrateOld + checkCommon rimandati
            return false;
        }
        return unlocked(now);
    }

    /** L'osservatore della chiave comune è scattato. true = controllo completo adesso; false = rimandato allo sblocco. */
    public synchronized boolean observer(boolean unlockedNow, long now) {
        if (unlockedNow && !unlocked) return unlocked(now);   // sblocco arrivato senza il suo avviso
        if (unlockedNow) return true;
        if (!sawLocked) lockedAt = now;
        sawLocked = true;
        deferred++;
        return false;
    }

    /** Utente sbloccato. true solo la prima volta: allora migrateOld e il primo checkCommon. */
    public synchronized boolean unlocked(long now) {
        unlocked = true;
        if (firstDone) return false;
        firstDone = true;
        unlockedAt = now;
        return true;
    }

    public synchronized boolean isUnlocked() {
        return unlocked;
    }

    public synchronized int deferred() {
        return deferred;
    }

    /** Riga di verifica.avvioBloccato (Locale.US, senza dati personali). */
    public synchronized String line() {
        if (!sawLocked) return "avvio a utente già sbloccato: nessun accesso rimandato";
        if (unlockedAt < 0) return "utente non ancora sbloccato · accessi rimandati " + deferred + " (preferenze mai aperte prima dello sblocco)";
        return String.format(Locale.US, "accessi rimandati allo sblocco %d · sblocco arrivato dopo %.1f s · migrateOld e checkCommon fatti allo sblocco",
                deferred, (unlockedAt - lockedAt) / 1000.0);
    }
}
