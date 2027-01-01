// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/** 1.0.4 (punti 2, 3, 5, 6, 7): grafico a bassa velocità, titoli turchi, gomme in marcia, fari, copertine USB. */
public final class V104Check {
    static int fails;

    static void ok(boolean c, String what) {
        System.out.println((c ? "ok   " : "NO   ") + what);
        if (!c) fails++;
    }

    public static void main(String[] a) {
        // --- punto 2 ---
        for (float kmh : new float[]{2f, 5f, 10f, 17f, 50f}) {
            ConsumptionCore g = new ConsumptionCore();
            for (int i = 0; i < 40; i++) g.add(3f, kmh, 1f);
            boolean none = true;
            for (int i = 0; i < g.count(); i++) none &= !Float.isNaN(g.value(i));
            ok(none && g.count() == 20 && g.emptyMoving() == 0, "grafico a " + (int) kmh + " km/h costanti: nessun punto vuoto");
        }
        ConsumptionCore g = new ConsumptionCore();
        g.add(0.5f, 0f, 1f);
        g.add(0.5f, 0f, 1f);
        ok(Float.isNaN(g.value(0)), "da fermo: punto vuoto");
        g.reset();
        g.add(25f, 4f, 1f);   // partenza
        g.add(-20f, 0f, 1f);  // fermata nello stesso punto
        float v = g.value(0);
        ok(!Float.isNaN(v) && ConsumptionCore.level(v) >= 0f && ConsumptionCore.level(v) <= 1f, "partenza e fermata: nessun errore, valore sul bordo della scala");
        // media dall'accensione: stessa soglia di prima (0,02 km)
        ConsumptionCore m = new ConsumptionCore();
        for (int i = 0; i < 10; i++) m.add(18f, 6f, 1f);   // 0,0167 km
        ok(Float.isNaN(m.average()), "media: sotto 0,02 km ancora nessuna media (come prima)");
        for (int i = 0; i < 4; i++) m.add(18f, 6f, 1f);    // 0,0233 km
        ok(Math.abs(m.average() - 300f) < 0.5f, "media: sopra 0,02 km la media di prima (18 kW a 6 km/h = 300)");
        ConsumptionCore n = new ConsumptionCore();
        for (int i = 0; i < 6; i++) n.add(Float.NaN, 40f, 1f);   // in marcia senza potenza
        ok(n.emptyMoving() == 3 && n.emptyMovingRead() == 0, "in marcia senza potenza: punti vuoti contati, nessun ✗");

        // --- punto 3 ---
        ok("Çakıl Taşları".equals(TurkishTitles.fix("Çakýl Taþlarý")), "«Çakýl Taþlarý» → «Çakıl Taşları»");
        ok("İĞŞ ğ".equals(TurkishTitles.fix("ÝÐÞ ð")), "maiuscole e ð");
        String right = "Çakıl Taşları";
        ok(TurkishTitles.fix(right) == right, "titolo turco già giusto: uguale");
        ok(TurkishTitles.fix(null) == null && "".equals(TurkishTitles.fix("")), "vuoto o nullo senza errori");
        ok(TurkishTitles.active("tr") && !TurkishTitles.active("it") && !TurkishTitles.active("cs") && !TurkishTitles.active("is"),
                "solo con la lingua turca (italiano, ceco, islandese: niente)");

        // --- punto 5 ---
        GommeGiro t = new GommeGiro();
        long now = 0;
        int reads = 0;
        GommeTemp hold = new GommeTemp();
        boolean alwaysShown = true;
        for (int s = 0; s < 30 * 60; s++, now += 1000) {
            if (t.due(true, true, false, now)) {
                reads++;
                hold.read(0, 20f + s / 60f, now);
                t.result(true, 40, true, now);
            }
            alwaysShown &= !Float.isNaN(hold.shown(0, now));
        }
        ok(reads == 180 && alwaysShown, "30 minuti di marcia: una lettura ogni 10 s, valori sempre visibili");
        ok(t.verifica().startsWith("✓ in marcia: letture riuscite 180 · fallite 0"), "verifica.gomme in marcia");
        GommeTemp h2 = new GommeTemp();
        h2.read(0, 21f, 0);
        h2.read(0, Float.NaN, 10_000);
        ok(h2.shown(0, 9 * 60_000) == 21f && Float.isNaN(h2.shown(0, 11 * 60_000)), "letture non valide in marcia: ultimo valore fino a 10 minuti, poi niente");
        GommeGiro r = new GommeGiro();
        ok(!r.due(true, true, true, 0), "in R o con la telecamera: nessuna lettura");
        ok(!r.due(false, true, false, 0) && !r.due(false, false, false, 0), "interruttore spento: nessuna lettura");
        GommeGiro f = new GommeGiro();
        long tt = 0;
        for (int i = 0; i < 5; i++, tt += 10_000) {
            ok(f.due(true, true, false, tt), "giro fallito " + (i + 1) + " si tenta");
            f.result(false, 10, true, tt);
        }
        tt -= 10_000;
        ok(f.paused(tt + 30_000) && !f.due(true, true, false, tt + 59_000) && f.due(true, true, false, tt + 60_000), "dopo 5 giri falliti: pausa di 1 minuto");
        GommeGiro sl = new GommeGiro();
        sl.result(true, 5000, true, 0);
        ok(sl.verifica().contains("fallite 1"), "giro lento: saltato (contato come fallito)");
        GommeGiro x = new GommeGiro();
        for (int i = 0; i < 10; i++) x.result(false, 10, true, i * 10_000L);
        ok(x.verifica().startsWith("✗"), "✗ se in marcia nessuna lettura riesce su 10 giri");
        ok(GommeGiro.movingState(true, 0, true).equals("in marcia: lettura nuova") && GommeGiro.movingState(false, 42_000, true).equals("in marcia: ultimo valido da 42 s")
                && GommeGiro.movingState(false, -1, false).equals("non disponibili"), "testi di gomme.temp");

        // --- punto 6 ---
        ok(LuciFigura.beam(true, -1, 0, 3, 0, -1) == 2, "posizione 3 con anabbaglianti 0 e leva 0: fari disegnati");
        ok(LuciFigura.beam(true, -1, 0, 0, 0, 0) == 0, "posizione 0: niente");
        ok(LuciFigura.beam(true, -1, 0, 3, 0, 1) == 3, "abbaglianti 1: livello 3");
        ok(LuciFigura.beam(true, -1, -1, -1, -1, -1) == 0, "valori non letti: niente");
        ok(LuciFigura.beam(false, 1, 1, 3, 2, 1) == 0, "voce spenta: niente in tutti i casi");
        ok(LuciFigura.verifica(true, 0, 3, 0, -1, -1, 2, "x").startsWith("✓") && LuciFigura.verifica(true, 0, 3, 0, -1, -1, 0, "x").startsWith("✗"),
                "verifica.luci: ✗ se luci accese e fari non disegnati");

        // --- punto 7 ---
        ok(CoverSource.kind("/storage/usb3/cover.jpg") == CoverSource.LOCAL && CoverSource.kind("content://media/external/audio/albumart/4") == CoverSource.LOCAL
                && CoverSource.kind("file:///storage/x.png") == CoverSource.LOCAL, "copertina come indirizzo locale");
        ok(CoverSource.kind("https://img.example/x.jpg") == CoverSource.INTERNET && CoverSource.kind("http://x") == CoverSource.INTERNET, "indirizzo internet: ignorato");
        ok(CoverSource.kind("") == CoverSource.EMPTY && CoverSource.kind(null) == CoverSource.EMPTY, "nessuna copertina: icona generica");
        ok(CoverSource.sample(0, 0) == 0 && CoverSource.sample(20000, 20000) == 0, "immagine rotta o enorme: icona generica");
        ok(CoverSource.sample(500, 500) == 1 && CoverSource.sample(3000, 3000) == 4, "immagine ridotta alla misura in cui si mostra");

        System.out.println(fails == 0 ? "TUTTE OK" : fails + " PROVE NON RIUSCITE");
        System.exit(fails == 0 ? 0 : 1);
    }
}
