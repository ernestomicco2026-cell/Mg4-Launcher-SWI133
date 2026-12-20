// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.ui;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** 1.0.1: prove senza Android della scelta dei tasti Guida (GuidaChoice) e della regola dei margini (HomeMargins). */
public final class V101UiCheck {
    static int failed;

    static void check(String name, boolean ok, String why) {
        System.out.println((ok ? "OK " : "FALLITA ") + name + (ok ? "" : ": " + why));
        if (!ok) failed++;
    }

    static void eq(String name, Object got, Object want) {
        check(name, want.equals(got), got + " invece di " + want);
    }

    public static void main(String[] a) {
        String lka = GuidaChoice.LKA, opd = GuidaChoice.OPD, acc = GuidaChoice.ACC, heat = GuidaChoice.HEAT;
        List<String> all = Arrays.asList(lka, opd, acc, heat, "profili", "modalita", "recupero", "pedale");
        List<String> sup = Arrays.asList(lka, opd, acc, heat);
        // di serie: tutti i tasti, nell'ordine di prima
        eq("di serie tutti i tasti", GuidaChoice.visibleTiles(all, sup, true), Arrays.asList(lka, opd, acc, heat));
        eq("riscaldamento spento dalla sua opzione", GuidaChoice.visibleTiles(all, sup, false), Arrays.asList(lka, opd, acc));
        eq("ordine scelto dall'utente", GuidaChoice.visibleTiles(Arrays.asList(acc, "modalita", lka), sup, true), Arrays.asList(acc, lka));
        eq("tasto che l'auto non ha: non compare", GuidaChoice.visibleTiles(all, Arrays.asList(lka, acc), true), Arrays.asList(lka, acc));
        eq("nessun tasto scelto", GuidaChoice.visibleTiles(Arrays.asList("modalita", "recupero"), sup, true), Collections.<String>emptyList());
        eq("righe (profilo, modalità, recupero) non sono tasti", GuidaChoice.isTile("modalita") || GuidaChoice.isTile("profili"), false);
        eq("ordine nelle impostazioni: salvate poi le altre", GuidaChoice.order(Arrays.asList(acc, lka), Arrays.asList(lka, opd, acc)),
                Arrays.asList(acc, lka, opd));
        eq("salvate non più riportate dall'auto restano", GuidaChoice.toSave(Arrays.asList(lka), Arrays.asList("profili", lka, acc), Arrays.asList(lka, acc)),
                Arrays.asList(lka, "profili"));
        eq("doppioni salvati ignorati", GuidaChoice.visibleTiles(Arrays.asList(lka, lka, acc), sup, true), Arrays.asList(lka, acc));

        // margini: spenti di serie = misure di prima; ridotti = riquadri più grandi, nulla fuori dallo schermo
        HomeMargins n = HomeMargins.of(false), r = HomeMargins.of(true);
        eq("margini normali come prima (20, 16, 14)", n.edge + "," + n.gap + "," + n.barTop, "20,16,14");
        check("ridotti più stretti", r.edge < n.edge && r.gap < n.gap && r.barTop < n.barTop, r.toString());
        for (int bar : new int[]{100, 125, 150}) for (int car : new int[]{720}) {
            check("ridotti: pannello più largo (barra " + bar + ")", r.rightWidth(1920, car) > n.rightWidth(1920, car), "");
            check("ridotti: parte alta più alta (barra " + bar + ")", r.topHeight(720, bar) > n.topHeight(720, bar), "");
            check("niente fuori dallo schermo (barra " + bar + ")", r.rightWidth(1920, car) > 0 && r.topHeight(720, bar) > 0
                    && 2 * r.edge + car + r.gap + r.rightWidth(1920, car) == 1920 && 2 * r.edge + r.barTop + bar + r.topHeight(720, bar) == 720, "");
        }
        System.out.println(failed == 0 ? "TUTTE OK" : failed + " FALLITE");
        if (failed > 0) System.exit(1);
    }
}
