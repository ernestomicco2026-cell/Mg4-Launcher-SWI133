// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.2: regole dei tasti «Abbaglianti automatici» e «Riconoscimento cartelli», senza Android (provate a parte).
 * Il firmware SWI133 non dice se in marcia si possono cambiare: si comandano solo in P e fermi. Valori dell'auto: 0
 * spento, 1 acceso; ogni altro valore (non valido, riservato) = tasto nascosto e nessun comando.
 */
public final class GuidaTasti {
    /**
     * Interruttore unico per le quattro varianti (scelta di Ernesto sulla SWI132): finché non si sa con certezza quale
     * valore accende e quale spegne (il firmware ha i setter 54 e 78 ma non scrive il significato dei valori), i tasti
     * restano nascosti e nessun comando parte, nemmeno dai profili. Le letture di studio continuano.
     */
    public static final boolean COMANDI_VERIFICATI = false;

    private GuidaTasti() {}

    public static int valid(int v) {
        return v == 0 || v == 1 ? v : -1;
    }

    /** parked: 1 in P e ferma, 0 no, -1 non letto. null = si può comandare, altrimenti il motivo (per il log). */
    public static String blocked(int parked) {
        if (parked == 1) return null;
        if (parked == 0) return "non in P: solo in P (in marcia il firmware non dice se è permesso)";
        return "marcia o velocità non lette: nessun comando";
    }

    /** Il tasto si mostra solo con i comandi verificati e se la fonte c'è (valore 0 o 1). */
    public static boolean shown(int v) {
        return shown(v, COMANDI_VERIFICATI);
    }

    static boolean shown(int v, boolean verified) {
        return verified && valid(v) >= 0;
    }

    public static String word(int v) {
        return v == 1 ? "acceso" : v == 0 ? "spento" : "non disponibile";
    }
}
