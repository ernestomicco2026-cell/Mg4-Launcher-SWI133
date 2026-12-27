// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.2 (aggiunta D, segnalazione SWI132 R25): cosa mostrare «accanto alla batteria», senza Android (provato a parte).
 * Con «Entrambe» la barra del consumo c'è da subito, vuota finché non arriva il primo valore (prima restava nascosta fino
 * al primo valore valido e, se il primo giro dava «non letto», non compariva più finché non si cambiava la scelta).
 */
public final class ConsumoBarra {
    public static final String BATTERY = "batteria", POWER = "consumo", BOTH = "entrambi";

    private ConsumoBarra() {}

    /** {barra del consumo visibile, riga della batteria visibile}. */
    public static boolean[] show(String mode, boolean hasValue) {
        if (BOTH.equals(mode)) return new boolean[]{true, true};
        if (POWER.equals(mode)) return new boolean[]{hasValue, !hasValue};   // senza valore la percentuale fa da riserva
        return new boolean[]{false, true};
    }
}
