// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.2 (aggiunta K, issue MG4 Radio #1): la sorgente salvata era in pausa allo spegnimento? Senza Android (provato a
 * parte). Si segue lo stato della sorgente salvata mentre l'auto è accesa: in pausa (o in riproduzione) per almeno 3 s
 * di fila = stato da ricordare. Così una pausa voluta resta pausa alla riaccensione, e un attimo di silenzio (cambio di
 * stazione) non conta.
 */
public final class PausaRipresa {
    public static final long STABLE_MS = 3000;
    private int candidate = -1;   // 1 in pausa, 0 suona
    private long since;

    /** active = la sorgente salvata è quella in onda. Restituisce lo stato da salvare (true pausa, false suona) o null. */
    public Boolean update(boolean active, boolean playing, long now) {
        if (!active) {
            candidate = -1;
            return null;
        }
        int c = playing ? 0 : 1;
        if (c != candidate) {
            candidate = c;
            since = now;
            return null;
        }
        return now - since >= STABLE_MS ? c == 1 : null;
    }

    /** All'accensione: cosa fare con la sorgente salvata. */
    public static String decide(boolean resumeOption, int saved, boolean pausedAtOff) {
        if (!resumeOption) return "niente (opzione spenta)";
        if (saved == 0) return "niente da riprendere";
        return pausedAtOff ? "in pausa" : "riprendi";
    }
}
