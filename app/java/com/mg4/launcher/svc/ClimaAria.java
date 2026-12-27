// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.2 (aggiunta C): giro del tasto «Direzione aria» del menu Clima, senza Android (provato a parte).
 * Valori SAIC della direzione (IAirConditionService 14/58, gli stessi di MG4 Clima): 0 viso, 1 viso+piedi, 2 piedi,
 * 3 parabrezza+piedi, 4 solo parabrezza (5 e 6 non sono nel giro). «Solo parabrezza» è il valore 4 che MG4 Clima manda
 * con SET_BLOWER_MODE nello sbrinamento rapido; qui cambia solo la direzione, non ventola né temperatura. Se l'auto lo
 * rifiuta (rilettura diversa), esce dal giro.
 */
public final class ClimaAria {
    public static final int WINDSCREEN = 4;

    private ClimaAria() {}

    public static int next(int mode, boolean windscreenOk) {
        switch (mode) {
            case 0: return 1;
            case 1: return 2;
            case 2: return 3;
            case 3: return windscreenOk ? WINDSCREEN : 0;
            default: return 0;
        }
    }

    /** Modalità del giro, per il log. */
    public static String giro(boolean windscreenOk) {
        return "viso, viso+piedi, piedi, parabrezza+piedi" + (windscreenOk ? ", solo parabrezza" : " (solo parabrezza rifiutato dall'auto)");
    }
}
