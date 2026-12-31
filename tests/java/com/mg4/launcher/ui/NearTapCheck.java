// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.ui;

/** 1.0.3 (punto 8): regola dei 400 ms su volante e sedili. */
public final class NearTapCheck {
    public static void main(String[] a) {
        int fails = 0;
        NearTap n = new NearTap();
        if (!n.accept("volante", 1000)) fails++;
        if (n.accept("sedile sinistro", 1300)) fails++;          // altro tasto entro 400 ms: ignorato
        if (!n.accept("volante", 1350)) fails++;                 // stesso tasto: passa
        if (!n.accept("sedile sinistro", 1750)) fails++;         // 400 ms dopo: passa
        if (!n.accept("sedile sinistro", 1800)) fails++;         // sedile toccato più volte per il livello: passa
        if (n.accept("sedile destro", 2199)) fails++;            // 399 ms: ignorato
        if (!n.accept("sedile destro", 2200)) fails++;           // 400 ms esatti: passa
        System.out.println(fails == 0 ? "TUTTE OK" : fails + " PROVE NON RIUSCITE");
        System.exit(fails == 0 ? 0 : 1);
    }
}
