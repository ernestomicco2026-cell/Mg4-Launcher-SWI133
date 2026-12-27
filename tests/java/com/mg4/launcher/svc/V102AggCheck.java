// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.HashMap;
import java.util.Map;

/** 1.0.2 aggiunta (C-P): prove senza Android delle regole nuove. */
public final class V102AggCheck {
    static int failed;

    static void check(String name, boolean ok, String why) {
        System.out.println((ok ? "OK " : "FALLITA ") + name + (ok ? "" : ": " + why));
        if (!ok) failed++;
    }

    public static void main(String[] a) {
        // C. direzione aria
        check("C giro con solo parabrezza", ClimaAria.next(0, true) == 1 && ClimaAria.next(1, true) == 2 && ClimaAria.next(2, true) == 3
                && ClimaAria.next(3, true) == 4 && ClimaAria.next(4, true) == 0, "");
        check("C rifiutato: fuori dal giro", ClimaAria.next(3, false) == 0 && ClimaAria.giro(false).contains("rifiutato"), "");
        check("C da 5/6/7 si riparte da viso", ClimaAria.next(5, true) == 0 && ClimaAria.next(7, true) == 0, "");

        // D. barra del consumo
        boolean[] v = ConsumoBarra.show("entrambi", false);
        check("D Entrambe: barra subito, anche senza valore", v[0] && v[1], "");
        v = ConsumoBarra.show("consumo", false);
        check("D Consumo senza valore: percentuale di riserva", !v[0] && v[1], "");
        v = ConsumoBarra.show("consumo", true);
        check("D Consumo con valore: solo barra", v[0] && !v[1], "");
        v = ConsumoBarra.show("batteria", true);
        check("D Batteria: niente barra", !v[0] && v[1], "");

        // G. officina comune
        long now = 1_000_000L;
        check("G vuota/0/passata/testo = nessuna", OfficinaChiave.until(null, now) == 0 && OfficinaChiave.until("", now) == 0
                && OfficinaChiave.until("0", now) == 0 && OfficinaChiave.until("999", now) == 0 && OfficinaChiave.until("abc", now) == 0, "");
        check("G futura = attiva", OfficinaChiave.until(" 2000000 ", now) == 2_000_000L, "");
        check("G sua OPPURE comune", OfficinaChiave.officina(true, false) && OfficinaChiave.officina(false, true) && !OfficinaChiave.officina(false, false), "");

        // H. retromarcia all'avvio e tasto Home
        RetroLogic r = new RetroLogic();
        r.startAt = 0;
        r.gear(RetroLogic.REVERSE, 1000);
        check("H R all'avvio non conta subito", !r.reverse() && r.pendingStartupR(), "");
        r.gear(4, 1300);
        check("H poi D: R scartata", !r.reverse() && !r.pendingStartupR() && r.startupNote.startsWith("scartata"), r.startupNote);
        r.gear(RetroLogic.REVERSE, 2000);
        r.gear(RetroLogic.REVERSE, 2300);
        check("H due R a 300 ms: ancora no", !r.reverse(), "");
        r.gear(RetroLogic.REVERSE, 2600);
        check("H due R a 600 ms: confermata", r.reverse() && r.startupNote.startsWith("confermata"), r.startupNote);
        RetroLogic r2 = new RetroLogic();
        r2.startAt = 0;
        r2.gear(RetroLogic.REVERSE, 1000);
        r2.top("com.saicmotor.hmi.aroundview", true, false, false, 1100);
        check("H telecamera davanti conferma la R", r2.reverse() && r2.startupNote.contains("telecamera"), r2.startupNote);
        RetroLogic r3 = new RetroLogic();
        r3.startAt = 0;
        r3.gear(RetroLogic.REVERSE, 20_000);
        check("H dopo 15 s la R conta subito", r3.reverse(), "");
        check("H marcia riletta se in R da 3 s senza letture", r3.staleReverse(23_500) && !r3.staleReverse(22_000), "");
        // controllo del codice: la stessa lettura ripetuta (valore in memoria) non conferma e non rinfresca
        RetroLogic r4 = new RetroLogic();
        r4.startAt = 0;
        r4.gear(RetroLogic.REVERSE, 1000, 1000);
        r4.gear(RetroLogic.REVERSE, 1700, 1000);
        r4.gear(RetroLogic.REVERSE, 2500, 1000);
        check("H stessa lettura ripetuta: R non confermata", !r4.reverse() && r4.pendingStartupR(), "");
        r4.gear(RetroLogic.REVERSE, 2600, 1650);
        check("H lettura vera dopo 650 ms: confermata", r4.reverse(), r4.startupNote);
        r4.gear(RetroLogic.REVERSE, 6000, 1650);
        check("H valore in memoria non rinfresca: marcia da rileggere", r4.staleReverse(6000), "");
        r4.gear(RetroLogic.REVERSE, 6100, 6050);
        check("H lettura vera: niente rilettura", !r4.staleReverse(6100), "");
        RetroLogic old = new RetroLogic();
        old.gear(RetroLogic.REVERSE, 100);
        check("H senza finestra d'avvio (prove vecchie) come prima", old.reverse(), "");
        check("H Home: davanti tranne R + telecamera", RetroLogic.homeLeaves(false, false) == null && RetroLogic.homeLeaves(true, false) == null
                && RetroLogic.homeLeaves(false, true) == null && RetroLogic.homeLeaves(true, true) != null, "");

        // I. temperature gomme
        GommeTemp g = new GommeTemp();
        g.read(0, 21f, 0);
        check("I fresca", g.shown(0, 0) == 21f && g.state(0) == GommeTemp.VISIBILI, "");
        g.noRead();
        check("I in marcia: ultimo valido", g.shown(0, 5 * 60_000L) == 21f && g.state(5 * 60_000L) == GommeTemp.ULTIMO_VALIDO, "");
        check("I oltre 10 min: non disponibile", Float.isNaN(g.shown(0, 10 * 60_000L + 1)) && g.state(10 * 60_000L + 1) == GommeTemp.NON_DISPONIBILI, "");
        g.read(1, 20f, 0);
        g.read(1, Float.NaN, 1000);
        check("I valore non valido: resta l'ultimo", g.shown(1, 1000) == 20f, "");

        // J. abbinamento per inizio parola
        Map<String, Object> f = new HashMap<>();
        for (String k : new String[]{"90s90s", "90s90spop", "rtl1025", "antenne", "antennebayern"}) f.put(k, 1);
        check("J inizio parola unico", "rtl1025".equals(LogoMatch.prefix(f, "rtl1025traffic", "RTL 102.5 Traffic")), "" + LogoMatch.prefix(f, "rtl1025traffic", "RTL 102.5 Traffic"));
        check("J non a confine di parola", LogoMatch.prefix(f, "90s90sx", "90s90sX") == null, "");
        check("J due candidati (antenne, antennebayern): nessuno", LogoMatch.prefix(f, "antennebayernchillout", "Antenne Bayern Chillout") == null, "");
        Map<String, Object> f2 = new HashMap<>();
        f2.put("90s90s", 1);
        f2.put("90s90sh", 1);
        check("J 90s90s Hits: due candidati a confine? solo uno", "90s90s".equals(LogoMatch.prefix(f2, "90s90shits", "90s90s Hits")), "");
        Map<String, Object> f4 = new HashMap<>();
        f4.put("kiss", 1);
        f4.put("kissfm", 1);
        check("J più candidati a confine di parola: nessun logo", LogoMatch.prefix(f4, "kissfmrock", "Kiss FM Rock") == null, "");
        check("J corto (<4) mai", LogoMatch.prefix(map("abc"), "abcradio", "abc radio") == null, "");
        check("J senza nome trasmesso: mai", LogoMatch.prefix(map("antenne"), "antennebayern", null) == null, "");

        // K. pausa allo spegnimento
        PausaRipresa p = new PausaRipresa();
        check("K appena in pausa: niente", p.update(true, false, 0) == null && p.update(true, false, 2000) == null, "");
        check("K in pausa da 3 s: ricordata", Boolean.TRUE.equals(p.update(true, false, 3100)), "");
        check("K non in onda: niente", p.update(false, false, 9000) == null, "");
        check("K decisione", "in pausa".equals(PausaRipresa.decide(true, 1, true)) && "riprendi".equals(PausaRipresa.decide(true, 1, false))
                && PausaRipresa.decide(false, 1, true).startsWith("niente"), "");

        // M. app nel riquadro
        check("M ferma da 25 s in marcia: rianima", RiquadroVivo.revive(30_000, 5_000, true, -1, -1) != null, "");
        check("M da ferma: no", RiquadroVivo.revive(30_000, 5_000, false, -1, -1) == null, "");
        check("M immagine viva: no", RiquadroVivo.revive(30_000, 15_000, true, -1, -1) == null, "");
        check("M al massimo ogni 20 s", RiquadroVivo.revive(30_000, 0, true, 20_000, -1) == null, "");
        check("M attesa che raddoppia senza immagini nuove", RiquadroVivo.gap(0) == 20_000 && RiquadroVivo.gap(1) == 40_000
                && RiquadroVivo.gap(3) == 160_000 && RiquadroVivo.gap(9) == 160_000, "");
        check("M dopo una rianimazione inutile: 30 s non bastano", RiquadroVivo.revive(50_000, 0, true, 20_000, -1, 1) == null
                && RiquadroVivo.revive(61_000, 0, true, 20_000, -1, 1) != null, "");
        check("M non mentre si tocca", RiquadroVivo.revive(30_000, 0, true, -1, 28_000) == null, "");

        System.out.println(failed == 0 ? "TUTTE OK" : failed + " FALLITE");
        System.exit(failed == 0 ? 0 : 1);
    }

    static Map<String, Object> map(String k) {
        Map<String, Object> m = new HashMap<>();
        m.put(k, 1);
        return m;
    }
}
