// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.2 (issue SWI68 #78): cosa disegnare sulla figura dell'auto, senza Android (provato a parte).
 * <ul>
 *   <li>Interruttore «Luci e gomme sulla figura» ACCESO = fari e frecce visibili; SPENTO = niente (di serie spento).
 *   Fino alla 1.0.1 i fari accesi si disegnavano anche a interruttore spento (riga fuori dal controllo), e con
 *   l'interruttore acceso un'auto senza dati dei fari tornava al disegno vuoto: sembrava invertito.</li>
 *   <li>Temperatura delle gomme: segue il suo interruttore (Impostazioni › Home), non quello delle luci; la lettura serve
 *   se almeno uno dei due è acceso.</li>
 *   <li>Luce di stop (scelta di Ernesto, uguale nelle quattro varianti): solo estetica, sulla figura della home con
 *   l'interruttore acceso; accesa con un segnale di frenata, oppure, se il segnale non c’è, recuperando oltre 2 kW (spenta sopra −1 kW).</li>
 * </ul>
 */
public final class LuciFigura {
    private LuciFigura() {}

    /**
     * Livello fari: 0 niente, 2 fari accesi, 3 abbaglianti. Valori dell'auto: -1 = non letto.
     * lights = vecchio stato unico «fari accesi» (1 acceso).
     *
     * 1.0.4 (punto 6, issue SWI68 #92): l'auto NON fa mai sapere che gli anabbaglianti sono accesi. In tutti i log delle 4
     * varianti «anabbaglianti» vale 0 e la leva 0, anche di notte in marcia; cambia solo la luce di posizione, che vale 3
     * con le luci accese. Quindi posizione 3 = fari accesi (livello 2). Il livello 1 («solo posizione») NON si usa più per
     * questo dato: l'auto non distingue posizione e anabbaglianti. Non tornare indietro (i fari sparivano dalla figura).
     */
    public static final int NONE = 0, BEAM = 2, HIGH = 3;

    public static int beam(boolean on, int lights, int lowBeam, int sideLight, int lightSwitch, int highBeam) {
        if (!on) return NONE;
        if (highBeam == 1) return HIGH;
        if (lowBeam == 1 || lightSwitch == 2 || sideLight == 3) return BEAM;
        boolean known = lowBeam >= 0 || sideLight >= 0 || lightSwitch >= 0 || highBeam >= 0;
        if (!known) return lights == 1 ? BEAM : NONE;
        return NONE;
    }

    /** 1.0.4: le luci risultano accese (per verifica.luci). */
    public static boolean lightsOn(int lights, int lowBeam, int sideLight, int lightSwitch, int highBeam) {
        return highBeam == 1 || lowBeam == 1 || lightSwitch == 2 || sideLight == 3 || (lowBeam < 0 && sideLight < 0 && lightSwitch < 0 && highBeam < 0 && lights == 1);
    }

    /** 1.0.4 (punto 6): riga verifica.luci con i valori letti e il livello disegnato; ✗ se acceso, luci accese e niente fari. */
    public static String verifica(boolean on, int lowBeam, int sideLight, int lightSwitch, int highBeam, int lights, int drawn, String rest) {
        boolean bad = on && lightsOn(lights, lowBeam, sideLight, lightSwitch, highBeam) && drawn < BEAM;
        return (bad ? "✗ " : "✓ ") + "letti: anabbaglianti " + lowBeam + " · posizione " + sideLight + " · leva luci " + lightSwitch
                + " · abbaglianti " + highBeam + " · livello disegnato " + drawn + " · " + rest;
    }

    /** Frecce: la leva solo con l'interruttore acceso (0 spenta, 1 sinistra, 2 destra, 3 quattro frecce). */
    public static int lever(boolean on, int lever) {
        return on && lever > 0 && lever <= 3 ? lever : 0;
    }

    /** Il servizio auto legge abbaglianti, leva e temperatura gomme solo se serve a qualcosa. */
    public static boolean readWanted(boolean figure, boolean tyreTemp) {
        return figure || tyreTemp;
    }

    /**
     * Luce di stop, regola unica dei 4 launcher (allineamento 1.0.2, come la SWI68): solo disegno, solo con l'interruttore
     * acceso; si accende recuperando oltre 2 kW (consumo sotto −2 kW) e si spegne appena il consumo torna sopra −1 kW,
     * così tra −2 e −1 kW resta com'era e non lampeggia. brakeSignal 1 frenata, 0 no, -1 assente; wasOn = accesa ora.
     */
    public static final float STOP_ON_KW = -2f, STOP_OFF_KW = -1f;

    public static boolean brake(boolean on, int brakeSignal, float kw, boolean wasOn) {
        if (!on) return false;
        if (brakeSignal >= 0) return brakeSignal == 1;
        if (Float.isNaN(kw)) return false;
        return wasOn ? kw < STOP_OFF_KW : kw < STOP_ON_KW;
    }

    /** Riga verifica.luci. */
    public static String riga(boolean figure, boolean tyreTemp, int beam, int lever, boolean tempShown, String stop) {
        return "interruttore luci " + (figure ? "acceso" : "spento") + " · fari " + new String[]{"niente", "posizione (non più usato)", "accesi",
                "abbaglianti"}[Math.max(0, Math.min(3, beam))] + " · frecce " + (lever == 0 ? "spente" : lever == 3 ? "quattro" : lever == 1 ? "sinistra" : "destra")
                + " · temperatura gomme " + (tyreTemp ? (tempShown ? "accesa, mostrata" : "accesa, dato non pronto") : "spenta")
                + " · stop " + stop;
    }
}
