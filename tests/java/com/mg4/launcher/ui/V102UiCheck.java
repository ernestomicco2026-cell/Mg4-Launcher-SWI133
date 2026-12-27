// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.ui;

import java.util.Arrays;
import java.util.List;

/** 1.0.2: tasti nuovi del menu Guida aggiunti una volta agli elenchi salvati prima, dopo l'ultimo tasto. */
public final class V102UiCheck {
    public static void main(String[] a) {
        int failed = 0;
        List<String> out = GuidaChoice.addNew(Arrays.asList("lka", "acc", "riscaldamento", "profili", "modalita"));
        boolean ok = out.equals(Arrays.asList("lka", "acc", "riscaldamento", "abbaglianti", "cartelli", "profili", "modalita"));
        System.out.println((ok ? "OK " : "FALLITA ") + "dopo LKA, ACC e riscaldamento: " + out);
        if (!ok) failed++;
        List<String> again = GuidaChoice.addNew(out);
        ok = again.equals(out);
        System.out.println((ok ? "OK " : "FALLITA ") + "una volta sola: " + again);
        if (!ok) failed++;
        List<String> none = GuidaChoice.addNew(Arrays.asList("profili"));
        ok = none.equals(Arrays.asList("abbaglianti", "cartelli", "profili"));
        System.out.println((ok ? "OK " : "FALLITA ") + "senza tasti salvati: in testa: " + none);
        if (!ok) failed++;
        ok = Arrays.asList(GuidaChoice.TILES).indexOf("abbaglianti") == 4 && Arrays.asList(GuidaChoice.TILES).indexOf("cartelli") == 5;
        System.out.println((ok ? "OK " : "FALLITA ") + "ordine di serie: " + Arrays.toString(GuidaChoice.TILES));
        if (!ok) failed++;
        HomeMargins r = HomeMargins.REDUCED;
        ok = r.edge == 8 && r.gap == 10 && r.barTop == 8;
        System.out.println((ok ? "OK " : "FALLITA ") + "margini ridotti 8/10/8 come la SWI68: " + r);
        if (!ok) failed++;
        System.out.println(failed == 0 ? "TUTTE OK" : failed + " FALLITE");
        System.exit(failed == 0 ? 0 : 1);
    }
}
