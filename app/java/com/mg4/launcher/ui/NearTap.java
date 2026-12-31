// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.ui;

/**
 * 1.0.3 (punto 8): tocchi vicini sui tasti di volante e sedili (barra e menu Clima). Un tocco su uno di questi tasti
 * entro {@link #WINDOW_MS} da un tocco su un ALTRO di questi tasti viene ignorato: con le dita grandi o in curva si
 * prendevano due tasti insieme. Lo stesso tasto toccato di nuovo passa sempre (i sedili si toccano più volte per il
 * livello). Senza Android, provata a parte.
 */
public final class NearTap {
    public static final long WINDOW_MS = 400;
    private String lastKey;
    private long lastAt = Long.MIN_VALUE / 2;

    /** true se il tocco va eseguito; un tocco ignorato non sposta il riferimento. */
    public synchronized boolean accept(String key, long now) {
        if (lastKey != null && !lastKey.equals(key) && now - lastAt >= 0 && now - lastAt < WINDOW_MS) return false;
        lastKey = key;
        lastAt = now;
        return true;
    }

    /** Ultimo tasto accettato (per il log). */
    public synchronized String last() {
        return lastKey;
    }
}
