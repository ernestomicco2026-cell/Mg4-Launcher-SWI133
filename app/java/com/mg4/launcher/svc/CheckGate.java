// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.3 (punto 2): controlli che appena accesa l'auto segnavano ✗ per sbaglio (radio non ancora in onda, orologio al
 * 01/01). Si fanno solo quando le condizioni ci sono; se entro 2 minuti dall'avvio non succede, «non controllato».
 * Senza Android.
 */
public final class CheckGate {
    public static final long WAIT_MS = 2 * 60_000L;
    /** 01/01/2025 00:00 UTC: prima di questa data l'orologio non è ancora stato messo (dopo l'accensione è al 01/01). */
    public static final long CLOCK_OK_FROM = 1_735_689_600_000L;

    public static final int WAIT = 0, READY = 1, SKIP = 2;

    private CheckGate() {}

    public static boolean clockOk(long nowMs) {
        return nowMs >= CLOCK_OK_FROM;
    }

    /** READY = si controlla; WAIT = si aspetta ancora; SKIP = 2 minuti passati senza condizioni: «non controllato». */
    public static int state(boolean ready, long sinceStartMs) {
        if (ready) return READY;
        return sinceStartMs >= WAIT_MS ? SKIP : WAIT;
    }
}
