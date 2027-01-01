// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** 1.0.3: prove senza Android di levetta, loghi, controlli rimandati, officina comune, grafico, elenco USB, tocchi vicini. */
public final class V103Check {
    private static int fails;

    private static void ok(boolean c, String what) {
        System.out.println((c ? "ok   " : "NO   ") + what);
        if (!c) fails++;
    }

    public static void main(String[] a) {
        // --- punto 1: levetta ---
        // 1.0.4 (punto 1): corretta. Nella 1.0.3 questa prova si aspettava 297 = avanti e 298 = indietro, ma sono il volume.
        ok(LeverRoute.action(true, 300) == LeverRoute.NEXT && LeverRoute.action(true, 299) == LeverRoute.PREV
                && LeverRoute.action(true, 301) == LeverRoute.PRESS, "levetta: 300/299/301 dall'avviso SAIC");
        ok(LeverRoute.action(true, 297) == LeverRoute.NONE && LeverRoute.action(true, 298) == LeverRoute.NONE, "levetta: 297/298 (volume) nessun comando");
        ok(LeverRoute.action(false, 300) == LeverRoute.NONE && LeverRoute.action(false, 5) == LeverRoute.NONE,
                "levetta: dal broadcast di SystemUI nessun comando (niente doppioni)");
        ok(LeverRoute.action(true, 24) == LeverRoute.NONE, "levetta: altri tasti nessun comando");
        String b = LeverRoute.signature(1, "fm:101500", "", true);
        ok(LeverRoute.route(LeverRoute.NEXT, b, LeverRoute.signature(1, "fm:102000", "", true), true, false, 3) == LeverRoute.R_CAR,
                "levetta: se l'auto ha già cambiato stazione il launcher non fa niente");
        ok(LeverRoute.route(LeverRoute.NEXT, b, b, true, false, 3) == LeverRoute.R_RADIO_FAV, "levetta: radio ferma + preferite → preferite");
        ok(LeverRoute.route(LeverRoute.NEXT, b, b, true, false, 0) == LeverRoute.R_RADIO_LIST, "levetta: radio ferma senza preferite → elenco stazioni");
        ok(LeverRoute.route(LeverRoute.NEXT, b, b, true, true, 3) == LeverRoute.R_MG4RADIO, "levetta: con MG4 Radio collegata → MG4 Radio");
        ok(LeverRoute.route(LeverRoute.PRESS, b, b, true, false, 3) == LeverRoute.R_SOURCE, "levetta: pressione con la radio → play/pausa");
        ok(LeverRoute.route(LeverRoute.NEXT, b, b, false, false, 3) == LeverRoute.R_SOURCE, "levetta: altra sorgente → brano successivo");
        ok("chiamata".equals(LeverRoute.ignored(true, true, true)) && "R".equals(LeverRoute.ignored(false, true, true))
                && "AA-CarPlay".equals(LeverRoute.ignored(false, false, true)) && LeverRoute.ignored(false, false, false) == null,
                "levetta: chiamata, R e AA/CarPlay → niente");
        ok(LeverRoute.nextFavorite(Arrays.asList("a", "b", "c"), "c", true) == 0 && LeverRoute.nextFavorite(Arrays.asList("a", "b", "c"), "a", false) == 2,
                "levetta: preferite in cerchio");
        ok(LeverRoute.nextFavorite(Arrays.asList("a", "b"), "z", true) == 0 && LeverRoute.nextFavorite(Collections.<String>emptyList(), "a", true) == -1,
                "levetta: stazione non preferita → la prima; nessuna preferita → -1");
        ok(LeverRoute.WAIT_MS == 500, "levetta: attesa 500 ms");

        // --- punto 2: loghi ---
        ok(LogoMatch.cleanName("#RTL 102.5").equals("RTL 102.5") && LogoMatch.cleanName("# GAMMA RADIO #").equals("GAMMA RADIO")
                && LogoMatch.cleanName("Radio #1").equals("Radio #1"), "loghi: «#» davanti tolto (e quello in fondo solo se c'era davanti)");
        ok(LogoMatch.generic("radio") && LogoMatch.generic("radiofm") && LogoMatch.generic("thehits") && !LogoMatch.generic("radioteddy"),
                "loghi: parole generiche riconosciute");
        Map<String, Object> files = new HashMap<>();
        files.put("radio", 1);
        ok(LogoMatch.prefix(files, "radioteddy", "Radio TEDDY") == null, "loghi: «Radio TEDDY» non prende il logo «radio»");
        files.put("antenne", 1);
        ok("antenne".equals(LogoMatch.prefix(files, "antennebayern", "Antenne Bayern")), "loghi: inizio parola non generico funziona ancora");
        ok(DabLogoRule.check(5, 5, true, true, true) == null, "logo DAB: due letture uguali → si salva");
        ok(DabLogoRule.check(5, 5, true, true, false) != null && DabLogoRule.check(5, 6, true, true, true) != null
                && DabLogoRule.check(5, 5, true, false, true) != null && DabLogoRule.check(0, 0, true, true, true) != null,
                "logo DAB: letture diverse, stazione cambiata, logo mancante, servizio ignoto → non si salva");
        ok(CheckGate.state(true, 0) == CheckGate.READY && CheckGate.state(false, 119_000) == CheckGate.WAIT
                && CheckGate.state(false, 120_000) == CheckGate.SKIP, "verifiche: si aspetta 2 minuti, poi «non controllato»");
        ok(!CheckGate.clockOk(0) && CheckGate.clockOk(1_800_000_000_000L), "verifiche: orologio non ancora giusto all'avvio");

        // --- punto 4: officina comune ---
        long now = 1_800_000_000_000L;
        ok(OfficinaChiave.migrate(now + 1000, "", now) == now + 1000, "officina: vecchia officina futura → chiave comune");
        ok(OfficinaChiave.migrate(now + 1000, String.valueOf(now + 5000), now) == 0, "officina: chiave comune più lontana → niente");
        ok(OfficinaChiave.migrate(now - 1, "", now) == 0, "officina: vecchia scaduta → niente");
        ok(OfficinaChiave.until("abc", now) == 0 && OfficinaChiave.until(String.valueOf(now - 1), now) == 0, "officina: chiave non valida o passata → spenta");

        // --- punto 5B: grafico dei consumi ---
        ConsumptionCore g = new ConsumptionCore();
        ok(Float.isNaN(g.average()) && g.count() == 0, "grafico: vuoto all'accensione");
        for (int i = 0; i < 60; i++) g.add(18f, 100f, 1f);   // 18 kW a 100 km/h = 18 kWh/100 km
        ok(g.count() == 30 && Math.abs(g.value(29) - 18f) < 0.01f, "grafico: un punto ogni 2 s, 18 kW a 100 km/h = 18 kWh/100 km");
        ok(Math.abs(g.now() - 18f) < 0.01f && Math.abs(g.average() - 18f) < 0.01f, "grafico: consumo di adesso e media");
        for (int i = 0; i < 10; i++) g.add(-30f, 60f, 1f);   // frenata: −50 kWh/100 km
        ok(g.value(g.count() - 1) < 0 && ConsumptionCore.level(g.value(g.count() - 1)) == 0f, "grafico: in frenata sotto lo zero (fermo al bordo −10)");
        ok(ConsumptionCore.level(0) == 0.25f && ConsumptionCore.level(30) == 1f && ConsumptionCore.level(99) == 1f, "grafico: scala fissa −10..30");
        g.add(5f, 0f, 1f);
        g.add(5f, 0f, 1f);
        ok(Float.isNaN(g.value(g.count() - 1)) && Float.isNaN(g.now()), "grafico: auto ferma → buco, niente valore");
        for (int i = 0; i < 700; i++) g.add(15f, 80f, 1f);
        ok(g.count() == ConsumptionCore.POINTS, "grafico: al massimo 300 punti (10 minuti)");
        g.reset();
        ok(g.count() == 0 && g.total() == 0 && Float.isNaN(g.average()), "grafico: riparte da zero");

        // --- punto 6: elenco USB ---
        ok(UsbWindow.offset(300, 299) == 0 && UsbWindow.shown(300) == 300, "USB: fino a 500 brani tutti");
        ok(UsbWindow.offset(2000, 1000) == 750 && UsbWindow.shown(2000) == 500, "USB: oltre 500, la finestra attorno al brano in onda");
        ok(UsbWindow.offset(2000, 1990) == 1500 && UsbWindow.offset(2000, -1) == 0, "USB: finestra in fondo, brano non trovato → dall'inizio");
        ok(UsbWindow.serviceIndex(750, 3, 2000) == 753 && UsbWindow.serviceIndex(0, 600, 2000) == -1, "USB: tocco → indice giusto nel servizio");
        ok(UsbWindow.reread(true, true, 0) && !UsbWindow.reread(false, true, 60_000) && UsbWindow.reread(false, false, 5_000)
                && UsbWindow.reread(false, true, 120_000), "USB: elenco riletto di rado");

        System.out.println(fails == 0 ? "TUTTE OK" : fails + " PROVE NON RIUSCITE");
        System.exit(fails == 0 ? 0 : 1);
    }
}
