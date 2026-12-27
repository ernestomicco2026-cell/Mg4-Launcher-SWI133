// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.2 (aggiunta M, issue SWI69 #23): app di navigazione nel riquadro mappe che si «semi-blocca». Motivo: su Android 9
 * una sola attività alla volta è «resumed», quella dello schermo che ha il fuoco (il launcher). L'app sullo schermo
 * virtuale del riquadro resta in pausa: molte app di navigazione (ABRP, Waze, Google Maps) in pausa rallentano o
 * fermano la posizione e il disegno. La ripresa periodica (ogni 3 min) la rimetteva «davanti» per un attimo, ma tra una
 * ripresa e l'altra poteva restare ferma per minuti. Regola, senza Android (provata a parte): con l'auto in marcia e
 * l'immagine ferma da più di 20 s, l'app si rianima subito (stessa ripresa, senza riaprirla da zero); al massimo una
 * volta ogni 20 s, mai mentre l'utente sta toccando il launcher.
 */
public final class RiquadroVivo {
    public static final long FROZEN_MS = 20_000, MIN_GAP_MS = 20_000, TOUCH_QUIET_MS = 5_000;
    /** Velocità minima per «in marcia» (km/h), e massimo numero di raddoppi dell'attesa (20 → 40 → 80 → 160 s). */
    public static final float MIN_KMH = 5f;
    public static final int MAX_BACKOFF = 3;

    /**
     * Attesa minima tra due rianimazioni (controllo del codice): se l'ultima non ha portato immagini nuove (l'app è solo
     * ferma su una schermata che non cambia), l'attesa raddoppia fino a 160 s, così il fuoco non salta ogni 20 s.
     */
    public static long gap(int fruitless) {
        return MIN_GAP_MS << Math.max(0, Math.min(fruitless, MAX_BACKOFF));
    }

    /** Come revive(...) con l'attesa che cresce dopo le rianimazioni senza immagini nuove. */
    public static String revive(long now, long lastFrameAt, boolean moving, long lastReviveAt, long lastTouchAt, int fruitless) {
        if (lastReviveAt >= 0 && now - lastReviveAt < gap(fruitless)) return null;
        return revive(now, lastFrameAt, moving, lastReviveAt, lastTouchAt);
    }

    private RiquadroVivo() {}

    /** null = niente da fare, altrimenti il motivo della rianimazione. */
    public static String revive(long now, long lastFrameAt, boolean moving, long lastReviveAt, long lastTouchAt) {
        if (!moving || lastFrameAt < 0) return null;
        long still = now - lastFrameAt;
        if (still <= FROZEN_MS) return null;
        if (lastReviveAt >= 0 && now - lastReviveAt < MIN_GAP_MS) return null;
        if (lastTouchAt >= 0 && now - lastTouchAt < TOUCH_QUIET_MS) return null;
        return "immagine ferma da " + still / 1000 + " s con l'auto in marcia (app in pausa: non ha il fuoco)";
    }
}
