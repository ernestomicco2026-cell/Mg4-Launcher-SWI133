// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/** 1.0.2 (aggiunta G): lettura della chiave comune «mg4_officina_fino», senza Android (provata a parte). */
public final class OfficinaChiave {
    private OfficinaChiave() {}

    /** Fine valida (ms UTC, maggiore di adesso) oppure 0: vuota, 0, passata o non numerica = nessuna officina comune. */
    public static long until(String raw, long now) {
        if (raw == null) return 0;
        try {
            long v = Long.parseLong(raw.trim());
            return v > now ? v : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * 1.0.3 (allegato 1): passaggio dalla vecchia officina propria del launcher. Valore da scrivere nella chiave comune,
     * oppure 0 se non serve: si scrive la fine vecchia solo se è ancora futura e più lontana di quella già scritta.
     */
    public static long migrate(long own, String commonRaw, long now) {
        if (own <= now) return 0;
        long common = until(commonRaw, now);
        return own > common ? own : 0;
    }

    /** Il launcher è in officina se è attiva la sua OPPURE quella comune (fino alla 1.0.2; dalla 1.0.3 solo la comune). */
    public static boolean officina(boolean launcher, boolean common) {
        return launcher || common;
    }
}
