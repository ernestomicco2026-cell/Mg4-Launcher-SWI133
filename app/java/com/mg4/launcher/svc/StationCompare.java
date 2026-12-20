// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.Locale;

/**
 * 1.0.1 (controllo.homeRadio, log del 19/12): due letture della radio sono la stessa stazione? Senza Android (provabile
 * a parte). Su una SWI68 2.0.0 il controllo segnava «stazione cambiata» passando da fm_8760fm a fm_easyrock: stessa
 * frequenza 87,6 MHz, era solo arrivato il nome RDS. Regole:
 * <ul>
 *   <li>banda diversa: stazione cambiata;</li>
 *   <li>FM e AM: conta la frequenza; il nome (RDS) può arrivare o cambiare dopo;</li>
 *   <li>DAB: conta il servizio (serviceId) quando è noto in tutte e due le letture; se in una manca (identificativo non
 *   ancora arrivato) si guarda il nome del servizio, e un nome vuoto non è un cambio.</li>
 * </ul>
 */
public final class StationCompare {
    /** Bande come in MediaClient (AM 1, FM 2, DAB 4). */
    public static final int AM = 1, FM = 2, DAB = 4;

    private StationCompare() {}

    public static boolean same(int bandA, int khzA, long sidA, String nameA, int bandB, int khzB, long sidB, String nameB) {
        if (bandA != bandB) return false;
        if (bandA != DAB) return khzA == khzB;
        if (sidA > 0 && sidB > 0) return sidA == sidB;
        String a = norm(nameA), b = norm(nameB);
        return a.isEmpty() || b.isEmpty() || a.equals(b);
    }

    static String norm(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
