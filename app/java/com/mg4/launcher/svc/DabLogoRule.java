// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.3 (punto 2, SWI68 #81): un logo trasmesso in DAB si salva solo se è sicuro che sia della stazione in onda. Con la
 * ricezione debole un'immagine di un'altra stazione del multiplex finiva salvata sotto «90s90s». Regola (scelta di
 * Ernesto del 28/12, «doppia lettura uguale»): due letture del logo a distanza di almeno un giro, con la stessa
 * stazione (stesso SId) prima, in mezzo e dopo, e immagini uguali. Altrimenti si scarta. Senza Android.
 */
public final class DabLogoRule {
    private DabLogoRule() {}

    /** null = si salva; altrimenti il motivo per scartarlo. */
    public static String check(long sidFirst, long sidNow, boolean firstPresent, boolean secondPresent, boolean equal) {
        if (sidFirst <= 0 || sidNow <= 0) return "servizio DAB non noto";
        if (sidFirst != sidNow) return "stazione cambiata mentre arrivava il logo";
        if (!firstPresent || !secondPresent) return "logo non arrivato nelle due letture";
        if (!equal) return "le due letture danno immagini diverse (ricezione debole o immagine di un'altra stazione)";
        return null;
    }
}
