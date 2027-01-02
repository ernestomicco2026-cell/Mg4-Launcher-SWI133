// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import com.mg4.launcher.ui.GuidaChoice;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** 1.0.5: preferite con la levetta, frecce sulla figura, riscaldamento nella Guida, arresti col nome dell'app. */
public final class V105Check {
    private static int fails;

    private static void ok(boolean b, String what) {
        System.out.println((b ? "ok   " : "NO   ") + what);
        if (!b) fails++;
    }

    private static CrashAge crash(String... pkgs) {
        java.util.ArrayList<String> t = new java.util.ArrayList<>();
        for (String p : pkgs) {
            if (p.startsWith("nativo ")) {
                t.add("F/DEBUG: *** *** *** *** *** *** *** ***");
                t.add("F/DEBUG: Build fingerprint: 'x'");
                t.add("F/DEBUG: pid: 10, tid: 10, name: x  >>> " + p.substring(7) + " <<<");
            } else {
                t.add("E/AndroidRuntime: FATAL EXCEPTION: main");
                t.add("E/AndroidRuntime: Process: " + p + ", PID: 1");
            }
        }
        long[] at = new long[t.size()];
        Arrays.fill(at, 2000);
        return CrashAge.of(t, at, 1000, "1.0.5", "com.mg4.launcher");
    }

    public static void main(String[] a) {
        // --- 1c: preferite
        String f1 = LeverRoute.stationId(false, 89100, 0), f2 = LeverRoute.stationId(false, 94800, 0), d1 = LeverRoute.stationId(true, 0, 0x5001),
                d2 = LeverRoute.stationId(true, 0, 0x5002), f3 = LeverRoute.stationId(false, 102500, 0);
        List<String> five = Arrays.asList(f1, f2, d1, d2, f3);
        ok(LeverRoute.favoriteToTune(five, f2, true) == 2 && LeverRoute.favoriteToTune(five, f2, false) == 0, "dalla 2: avanti la 3, indietro la 1 (FM e DAB miste)");
        ok(LeverRoute.favoriteToTune(five, f3, true) == 0 && LeverRoute.favoriteToTune(five, f1, false) == 4, "in giro: dalla 5 la 1, dalla 1 la 5");
        ok(LeverRoute.favoriteToTune(five, "fm:87500", true) == 0 && LeverRoute.favoriteToTune(five, null, false) == 0, "da una non preferita: la prima");
        ok(LeverRoute.favoriteToTune(Collections.singletonList(f1), f1, true) == -1, "una sola, già in onda: elenco stazioni");
        ok(LeverRoute.favoriteToTune(Collections.singletonList(f1), f2, true) == 0, "una sola, non in onda: ci si va");
        ok(LeverRoute.favoriteToTune(Collections.<String>emptyList(), f1, true) == -1, "nessuna preferita: elenco stazioni");
        ok(LeverRoute.favoriteToTune(Arrays.asList(f1, null, f2), f1, true) == 2 && LeverRoute.favoriteToTune(Arrays.asList(null, null), f1, true) == -1,
                "preferita non sintonizzabile: si salta; tutte così: elenco");
        ok("launcher → radio (preferite) 2 → 3 di 5".equals(LeverRoute.routeText(LeverRoute.R_RADIO_FAV, 0, LeverRoute.favoriteText(1, 2, 5))), "log 2 → 3 di 5, senza nomi");
        ok(LeverRoute.checkMs(true) == 4000 && LeverRoute.checkMs(false) == 1500, "attesa prima di ✗: 4 s radio, 1,5 s il resto");
        // --- 2: frecce
        FrecceLogic l = new FrecceLogic();
        l.inizio(100);
        for (int v : new int[]{1, 2, 3, 0}) {
            l.evento(v, 200);
            ok(l.valore(true, -1, 0, -1) == v, "in marcia, avviso " + v);
        }
        l.evento(2, 300);
        ok(l.valore(false, 0, 250, -1) == 2 && l.valore(false, 1, 400, -1) == 1, "in P vale il più recente tra avviso e lettura");
        ok(l.valore(false, 0, 500, -1) == 0 && l.valore(true, -1, 0, -1) == 0, "spenta in P dopo l'avviso: non si riaccende partendo");
        l.azzera();
        ok(l.valore(true, 1, 600, -1) == 0, "collegamento perso in marcia: freccia spenta, la lettura di P non vale");
        ok(l.leggiAvm(true) && !l.leggiAvm(false), "AVM solo in marcia e senza avviso");
        l.avm(1);
        ok(l.valore(true, -1, 0, -1) == 1 && "AVM".equals(l.daDove()), "AVM presente: disegnata");
        l.evento(0, 700);
        ok(l.valore(true, -1, 0, 1) == 0 && !l.leggiAvm(true), "arrivato l'avviso: l'AVM non si legge più");
        l.azzera();
        ok(l.valore(true, -1, 0, -1) == 0 && l.daDove() == null && l.valore(true, -1, 0, 2) == 2, "assenti tutte e due: niente; telecamera come prima");
        l.inizio(1000);
        ok(l.valore(false, 1, 900, -1) == 0 && l.valore(false, 1, 1100, -1) == 1, "tornando nella home la lettura vecchia non vale");
        ok(FrecceLogic.verifica("avviso", 0, 0, 0, 0).startsWith("· ") && FrecceLogic.verifica("avviso", 2, 0, 2, 0).startsWith("✓ ")
                && FrecceLogic.verifica("AVM", 1, 1, 1, 1).startsWith("✗ "), "verifica.frecceFigura: · ✓ ✗");
        // --- 3: riscaldamento
        String lka = GuidaChoice.LKA, opd = GuidaChoice.OPD, acc = GuidaChoice.ACC, heat = GuidaChoice.HEAT;
        List<String> saved = Arrays.asList(lka, heat, opd, acc), no = Arrays.asList(lka, opd, acc), yes = Arrays.asList(lka, opd, acc, heat);
        ok(GuidaChoice.heatAfter(Arrays.asList(acc, lka, opd), no, true) && GuidaChoice.toSave(Arrays.asList(acc, lka, opd), saved, no).equals(Arrays.asList(acc, heat, lka, opd)),
                "non leggibile, si sposta un'altra voce: acceso, stessa posizione");
        ok(!GuidaChoice.heatAfter(Arrays.asList(acc, lka), no, false), "non leggibile e spento: resta spento");
        ok(!GuidaChoice.heatAfter(Arrays.asList(lka, opd), yes, true) && !GuidaChoice.toSave(Arrays.asList(lka, opd), saved, yes).contains(heat), "leggibile, spento dall'utente: si spegne");
        ok(GuidaChoice.heatAfter(Arrays.asList(lka, heat), yes, false), "leggibile, acceso: si accende");
        ok(GuidaChoice.toSave(Arrays.asList(lka), Arrays.asList(lka, opd), no).equals(Arrays.asList(lka)), "salvate senza riscaldamento: non si aggiunge");
        // --- 5: arresti
        CrashAge c = crash("com.saicvehicleservice", "com.saicmotor.weathers", "nativo com.saicvehicleservice", "com.saicvehicleservice:remoto");
        System.out.println(c.verifica);
        ok(c.verifica.startsWith("· 4 arresti di altre app: com.saicvehicleservice ×3, com.saicmotor.weathers ×1 · launcher 0"), "solo altre app: ·");
        c = crash("com.saicmotor.weathers", "com.mg4.launcher");
        ok(c.verifica.startsWith("✗ 1 arresto di altre app: com.saicmotor.weathers ×1 · launcher 1"), "launcher tra questi: ✗");
        ok(CrashAge.NONE.startsWith("✓ "), "nessuno: ✓");
        System.out.println(fails == 0 ? "TUTTE OK" : fails + " PROVE NON RIUSCITE");
        System.exit(fails == 0 ? 0 : 1);
    }
}
