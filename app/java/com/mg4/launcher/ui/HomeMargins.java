// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.ui;

/**
 * 1.0.1 (SWI68 #74, SWI133 #5 punto 5): margini intorno ai riquadri della home, senza Android (provabile a parte).
 * «Margini ridotti» (spenta di serie) stringe solo gli spazi esterni e quelli tra i riquadri: le misure interne dei
 * riquadri non cambiano, così niente si taglia o si sovrappone; i riquadri guadagnano lo spazio tolto.
 */
public final class HomeMargins {
    /** Margine verso il bordo dello schermo, spazio tra auto e pannello di destra, spazio sopra la barra (px a densità 1). */
    public final int edge, gap, barTop;

    private HomeMargins(int edge, int gap, int barTop) {
        this.edge = edge;
        this.gap = gap;
        this.barTop = barTop;
    }

    public static final HomeMargins NORMAL = new HomeMargins(20, 16, 14), REDUCED = new HomeMargins(8, 10, 8);   // 1.0.2: 8 sopra la barra, come la SWI68 (scelta di Ernesto del 20/12)

    public static HomeMargins of(boolean reduced) {
        return reduced ? REDUCED : NORMAL;
    }

    /** Larghezza del pannello di destra con lo schermo largo w e l'auto larga car. */
    public int rightWidth(int w, int car) {
        return w - 2 * edge - car - gap;
    }

    /** Altezza della parte alta (auto e pannelli) con lo schermo alto h e la barra alta bar. */
    public int topHeight(int h, int bar) {
        return h - 2 * edge - barTop - bar;
    }

    @Override
    public String toString() {
        return "bordo " + edge + " · tra i riquadri " + gap + " · sopra la barra " + barTop;
    }
}
