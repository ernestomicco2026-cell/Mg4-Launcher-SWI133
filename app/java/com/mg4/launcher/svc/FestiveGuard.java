// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.Locale;

/**
 * 1.0.3 (aggiunta finale, punto 1): una decorazione delle feste non deve mai chiudere il launcher.
 * Crash della SWI68 2.0.2 (30/12) e della SWI132 (19/12): «radius must be > 0» in Festive.Bats.draw, con la prova del
 * tema di Halloween. Qui, senza Android (provato a parte): controllo delle misure di ogni giro (raggio, densità,
 * misure della vista, passo della griglia delle zone libere), conteggio dei giri saltati e spegnimento delle
 * decorazioni al primo errore, fino al prossimo avvio, con una riga «tema.errore» al giorno.
 */
public final class FestiveGuard {
    private int skipped, errors;
    private boolean off;
    private String lastSkip = "", lastError = "", errorDay = "";

    /** Un raggio (o una distanza) usabile per un RadialGradient o un altro Shader: maggiore di zero e un numero vero. */
    public static boolean radius(float r) {
        return r > 0 && !Float.isNaN(r) && !Float.isInfinite(r);
    }

    /** Tutti numeri veri (niente NaN né infinito). */
    public static boolean finite(float... v) {
        for (float x : v) if (Float.isNaN(x) || Float.isInfinite(x)) return false;
        return true;
    }

    /** Passo e raggio della griglia delle zone libere: con un passo a zero il giro non finirebbe mai. */
    public static boolean grid(float step, float rad) {
        return radius(step) && rad >= 0 && finite(rad);
    }

    /**
     * Si può disegnare questo giro? Vista misurata (larghezza e altezza maggiori di zero), densità e raggio validi.
     * Se no il giro si salta (e si conta).
     */
    public synchronized boolean frame(int w, int h, float density, float rad) {
        if (off) return false;
        String why = w <= 0 || h <= 0 ? "vista a misura zero (" + w + "×" + h + ")"
                : !radius(density) ? "densità non valida (" + density + ")"
                : !radius(rad) ? "raggio non valido (" + rad + ")" : null;
        if (why == null) return true;
        skipped++;
        lastSkip = why;
        return false;
    }

    /** Decorazioni spente fino al prossimo avvio (dopo un errore). */
    public synchronized boolean off() {
        return off;
    }

    /**
     * Errore nel disegno delle feste: decorazioni spente fino al prossimo avvio. Ritorna la riga «tema.errore» da
     * scrivere, oppure null se oggi è già stata scritta (una al giorno).
     */
    public synchronized String error(String what, String day) {
        off = true;
        errors++;
        lastError = what;
        if (day.equals(errorDay)) return null;
        errorDay = day;
        return "decorazioni delle feste spente fino al prossimo avvio: " + what + " · la home resta disegnata senza feste";
    }

    /** Riga di verifica.temaFeste. */
    public synchronized String verifica(String theme, boolean preview) {
        return String.format(Locale.US, "tema %s · prova %s · giri saltati per misure non valide %d%s · errori %d%s · decorazioni %s",
                theme, preview ? "sì" : "no", skipped, skipped > 0 ? " (ultimo: " + lastSkip + ")" : "", errors,
                errors > 0 ? " (" + lastError + ")" : "", off ? "spente fino al prossimo avvio" : "accese");
    }

    public synchronized int skipped() {
        return skipped;
    }

    public synchronized int errors() {
        return errors;
    }
}
