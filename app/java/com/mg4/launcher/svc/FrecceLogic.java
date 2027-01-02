// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.5 (punto 2): quale freccia disegnare sulla figura dell'auto. Senza Android, provabile a parte. In P vale la lettura
 * di sempre o l'avviso della leva, il più recente; in marcia l'avviso, poi la proprietà dell'AVM (finché in questo
 * collegamento non è arrivato nessun avviso), poi quella già letta dalla telecamera delle frecce, come prima.
 * Valori: 0 spenta, 1 sinistra, 2 destra, 3 quattro frecce; -1 non si sa.
 */
public final class FrecceLogic {
    private int evento = -1, avm = -1;
    private long eventoAt, inizioAt;

    /** Si comincia (o si ricomincia) ad ascoltare: di prima non vale più niente. */
    public void inizio(long ora) {
        azzera();
        inizioAt = ora;
    }

    /** Home non più davanti o collegamento perso: nessuna freccia rimasta accesa. */
    public void azzera() {
        evento = avm = -1;
        eventoAt = 0;
    }

    public void evento(int valore, long ora) {
        evento = valore >= 1 && valore <= 3 ? valore : 0;
        eventoAt = ora;
        avm = -1;
    }

    /** Lettura della proprietà dell'AVM; -1 = non c'è, o non è il momento di leggerla. */
    public void avm(int valore) {
        avm = valore;
    }

    /** L'AVM si legge solo in marcia e solo finché l'avviso non ha mai parlato. */
    public boolean leggiAvm(boolean inMarcia) {
        return inMarcia && evento < 0;
    }

    public boolean serveGiro() {
        return evento < 0;
    }

    /** letta/lettaAt = lettura in P e sua ora (0 = ora non nota); telecamera = leva già letta dalla telecamera. */
    public int valore(boolean inMarcia, int letta, long lettaAt, int telecamera) {
        if (inMarcia) return evento >= 0 ? evento : avm >= 0 ? avm : Math.max(0, telecamera);
        if (lettaAt > 0 && lettaAt < inizioAt) letta = -1;   // di prima che la home tornasse davanti
        if (letta < 0) return Math.max(0, evento);
        if (evento >= 0 && eventoAt > lettaAt) return evento;
        if (letta == 0 && evento > 0) evento = 0;   // spenta dopo l'ultimo avviso: non si riaccende partendo
        return letta;
    }

    /** Da dove arriva la freccia in marcia: "avviso", "AVM" o null (telecamera o niente). */
    public String daDove() {
        return evento >= 0 ? "avviso" : avm >= 0 ? "AVM" : null;
    }

    /** Riga verifica.frecceFigura. */
    public static String verifica(String fonte, int avviso, int avm, int disegnate, int mancate) {
        int n = avviso + avm;
        return (mancate > 0 ? "✗ " : disegnate == 0 ? "· " : "✓ ") + "fonte " + fonte + " · frecce arrivate in marcia in questo avvio " + n
                + (n > 0 ? " (avviso " + avviso + ", AVM " + avm + ")" : "") + " · disegnate " + disegnate
                + (mancate > 0 ? " · NON disegnate " + mancate : "");
    }
}
