// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.3 (punto 6): quale parte dell'elenco dei brani USB si mostra. Al massimo {@link #MAX} righe: con un elenco più
 * lungo si mostra la finestra attorno al brano in onda (che resta circa a metà). Senza Android, provata a parte.
 */
public final class UsbWindow {
    public static final int MAX = 500;

    private UsbWindow() {}

    /** Primo indice mostrato. total = brani nell'elenco, current = brano in onda (−1 se non trovato). */
    public static int offset(int total, int current) {
        if (total <= MAX || current < 0) return 0;
        return Math.max(0, Math.min(current - MAX / 2, total - MAX));
    }

    /** Righe mostrate. */
    public static int shown(int total) {
        return Math.max(0, Math.min(total, MAX));
    }

    /** Indice nell'elenco del servizio della riga toccata; −1 se la riga non esiste. */
    public static int serviceIndex(int offset, int row, int total) {
        int i = offset + row;
        return row < 0 || row >= MAX || i < 0 || i >= total ? -1 : i;
    }

    /** Si rilegge l'elenco? Mai letto, brano in onda non trovato (dopo 5 s), o vecchio di 2 minuti. */
    public static boolean reread(boolean never, boolean currentFound, long sinceRead) {
        return never || (!currentFound && sinceRead >= 5_000) || sinceRead >= 120_000;
    }
}
