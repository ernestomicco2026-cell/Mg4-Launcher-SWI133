// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.Locale;

/**
 * 1.0.4 (punto 5, issue SWI68 #80): quando leggere le temperature delle gomme. Senza Android, provata a parte.
 * Con l'interruttore acceso e la home davanti: in P ogni 5 s (come prima), in marcia ogni 10 s (le stesse proprietà
 * SENSOR_TIRE_TEMP che il modulo «Gomme» del quadro legge già in marcia: una lettura, non un comando). In R o con una
 * telecamera davanti nessuna lettura nuova. Un giro fallito (o lento) si salta; dopo 5 giri falliti di fila si aspetta
 * 1 minuto prima di riprovare.
 */
public final class GommeGiro {
    public static final long PARKED_MS = 5_000, MOVING_MS = 10_000, PAUSE_MS = 60_000, SLOW_MS = 1_500;
    public static final int MAX_FAILS = 5;

    private long lastAt = -1, pauseUntil = -1;
    private int fails, movingOk, movingFail, movingRounds;

    /** Si legge adesso? wanted = interruttore acceso; moving = non in P; blocked = R o telecamera davanti. */
    public synchronized boolean due(boolean wanted, boolean moving, boolean blocked, long now) {
        if (!wanted || blocked) return false;
        if (pauseUntil >= 0 && now < pauseUntil) return false;
        return lastAt < 0 || now - lastAt >= (moving ? MOVING_MS : PARKED_MS);
    }

    /** Esito del giro: ok = almeno una gomma letta, nel tempo. tookMs = durata della lettura. */
    public synchronized void result(boolean ok, long tookMs, boolean moving, long now) {
        lastAt = now;
        boolean good = ok && tookMs <= SLOW_MS;
        if (moving) {
            movingRounds++;
            if (good) movingOk++;
            else movingFail++;
        }
        if (good) {
            fails = 0;
            pauseUntil = -1;
        } else if (++fails >= MAX_FAILS) {
            fails = 0;
            pauseUntil = now + PAUSE_MS;
        }
    }

    /** Di nuovo in P dopo la marcia (o il contrario): la prossima lettura subito. */
    public synchronized void reset() {
        lastAt = -1;
    }

    public synchronized boolean paused(long now) {
        return pauseUntil >= 0 && now < pauseUntil;
    }

    /** verifica.gomme: letture riuscite e fallite in marcia. ✗ se in marcia non ne riesce nessuna su almeno 10 giri. */
    public synchronized String verifica() {
        boolean bad = movingRounds >= 10 && movingOk == 0;
        return String.format(Locale.US, "%s in marcia: letture riuscite %d · fallite %d (su %d giri, ogni %d s) · in P ogni %d s · "
                        + "ultimo valore valido al massimo %d min · solo con l'interruttore delle temperature acceso",
                bad ? "✗" : "✓", movingOk, movingFail, movingRounds, MOVING_MS / 1000, PARKED_MS / 1000, GommeTemp.MAX_AGE_MS / 60_000);
    }

    /** Testo di gomme.temp in marcia. */
    public static String movingState(boolean fresh, long ageMs, boolean any) {
        if (fresh) return "in marcia: lettura nuova";
        if (any) return "in marcia: ultimo valido da " + Math.max(0, ageMs / 1000) + " s";
        return "non disponibili";
    }
}
