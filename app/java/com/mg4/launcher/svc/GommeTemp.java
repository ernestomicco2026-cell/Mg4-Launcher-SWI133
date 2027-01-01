// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.2 (aggiunta I, issue SWI68 #80): temperatura delle gomme che non sparisce in marcia, senza Android (provata a parte).
 * Causa: in marcia il launcher non fa letture nuove (regola di sicurezza della figura) e azzerava i valori, quindi la riga
 * spariva appena l'auto partiva. Ora si tiene l'ultimo valore valido di ogni gomma per al massimo 10 minuti: vale sia in
 * marcia (nessuna lettura nuova) sia quando una lettura arriva non valida.
 */
public final class GommeTemp {
    public static final long MAX_AGE_MS = 10 * 60_000L;
    public static final int VISIBILI = 0, ULTIMO_VALIDO = 1, NON_DISPONIBILI = 2;

    private final float[] last = {Float.NaN, Float.NaN, Float.NaN, Float.NaN};
    private final long[] lastAt = {-1, -1, -1, -1};
    private final boolean[] fresh = new boolean[4];

    /** Lettura nuova (NaN = non valida). */
    public void read(int i, float v, long now) {
        fresh[i] = !Float.isNaN(v);
        if (fresh[i]) {
            last[i] = v;
            lastAt[i] = now;
        }
    }

    /** Nessuna lettura nuova (in marcia): i valori di prima non sono più «freschi». */
    public void noRead() {
        java.util.Arrays.fill(fresh, false);
    }

    /** Valore da mostrare: fresco, altrimenti l'ultimo valido se ha al massimo 10 minuti, altrimenti NaN. */
    public float shown(int i, long now) {
        if (fresh[i]) return last[i];
        return lastAt[i] >= 0 && now - lastAt[i] <= MAX_AGE_MS ? last[i] : Float.NaN;
    }

    /** Stato complessivo, per il log. */
    public int state(long now) {
        boolean anyFresh = false, anyShown = false;
        for (int i = 0; i < 4; i++) {
            anyFresh |= fresh[i];
            anyShown |= !Float.isNaN(shown(i, now));
        }
        return anyFresh ? VISIBILI : anyShown ? ULTIMO_VALIDO : NON_DISPONIBILI;
    }

    /** 1.0.4: da quanti ms c'è l'ultimo valore valido più recente (-1 se nessuno). */
    public long ageMs(long now) {
        long best = -1;
        for (long t : lastAt) if (t >= 0 && (best < 0 || t > best)) best = t;
        return best < 0 ? -1 : now - best;
    }

    public static String name(int st) {
        return st == VISIBILI ? "visibili" : st == ULTIMO_VALIDO ? "ultimo valido (al massimo 10 min)" : "non disponibili";
    }

    public void clear() {
        java.util.Arrays.fill(last, Float.NaN);
        java.util.Arrays.fill(lastAt, -1);
        java.util.Arrays.fill(fresh, false);
    }
}
