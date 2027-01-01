// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.HashMap;
import java.util.Map;

/** 1.0.2: prove senza Android di Festa del Paese (paese dei loghi), abbinamento dei loghi, luci sulla figura e tasti Guida. */
public final class V102Check {
    static int failed;

    static void check(String name, boolean ok, String why) {
        System.out.println((ok ? "OK " : "FALLITA ") + name + (ok ? "" : ": " + why));
        if (!ok) failed++;
    }

    public static void main(String[] a) {
        // --- Festa del Paese: stesso paese dei loghi ---
        // it-CH, fuso Europe/Rome, lingua it, nessuna scelta a mano → IT (lingua e regione non d'accordo: vince il fuso)
        String[] auto = PaeseScelta.order("it", "IT", "CH", "IT");
        check("it-CH + Europe/Rome + it → IT", "IT".equals(auto[0]) && "fuso".equals(auto[1]), auto[0] + " " + auto[1]);
        check("nessuna scelta a mano → automatico", "IT".equals(PaeseScelta.pick("auto", auto[0])), PaeseScelta.pick("auto", auto[0]));
        check("scelta loghi «FR» → FR", "FR".equals(PaeseScelta.pick("FR", auto[0])), PaeseScelta.pick("FR", auto[0]));
        check("scelta «fr,IT» → il primo, FR", "FR".equals(PaeseScelta.pick("fr,IT", "DE")), PaeseScelta.pick("fr,IT", "DE"));
        check("scelta vuota → automatico", "DE".equals(PaeseScelta.pick("", "DE")) && "DE".equals(PaeseScelta.pick(null, "DE")), "");
        check("manual()", PaeseScelta.manual("FR") && !PaeseScelta.manual("auto") && !PaeseScelta.manual(null), "");
        check("lingua e regione d'accordo (de-DE)", "DE".equals(PaeseScelta.order("de", "DE", "DE", "AT")[0]), "");
        check("inglese non fa accordo (en-GB con fuso IT)", "IT".equals(PaeseScelta.order("en", "GB", "GB", "IT")[0]), "");
        check("senza dati → IT", "IT".equals(PaeseScelta.order("xx", null, null, null)[0]), "");

        // --- loghi: esatto, alias, inizio; niente corrispondenze furbe ---
        Map<String, Object> files = new HashMap<>();
        for (String k : new String[]{"radioobservador", "radiocomercial", "tsfradionoticias", "antena2portugal", "beatfm", "rtl1025", "m80"})
            files.put(k, 1);
        Map<String, String> alias = new HashMap<>();
        alias.put("obsrvdor", "radioobservador");   // sigla RDS dai log (PT alias.txt)
        alias.put("comrcial", "radiocomercial");
        alias.put("antena2", "antena2portugal");
        check("esatto", "beatfm".equals(LogoMatch.exact(files, alias, "beatfm")), "");
        check("alias PT obsrvdor → radioobservador", "radioobservador".equals(LogoMatch.exact(files, alias, "obsrvdor")), "");
        check("alias PT antena2 → antena2portugal", "antena2portugal".equals(LogoMatch.exact(files, alias, "antena2")), "");
        check("«radio» tolto o aggiunto", "radiocomercial".equals(LogoMatch.exact(files, alias, "comercial")), "");
        check("inizio: tsfradionoticiaslisboa", "tsfradionoticias".equals(LogoMatch.prefix(files, "tsfradionoticiaslisboa", "TSF Radio Noticias Lisboa")), "");
        check("inizio senza confine di parola non vale: m80valng", LogoMatch.prefix(files, "m80valng", "M80VALNG") == null, "");
        check("mai tra due cifre: rtl10256", LogoMatch.prefix(files, "rtl10256", "RTL 10256") == null, "");
        check("niente furbe: beat → nessun logo", LogoMatch.exact(files, alias, "beat") == null && LogoMatch.prefix(files, "beat", "Beat") == null, "");
        check("niente furbe: solo frequenza", LogoMatch.exact(files, alias, "fm9330") == null && LogoMatch.prefix(files, "fm9330", "FM 93.30") == null, "");

        // --- luci sulla figura ---
        check("interruttore spento: niente fari anche con fari accesi", LuciFigura.beam(false, 1, 1, 3, 2, 1) == 0, "");
        check("interruttore spento: niente frecce", LuciFigura.lever(false, 3) == 0, "");
        check("acceso: anabbaglianti", LuciFigura.beam(true, 1, 1, 3, 0, 0) == 2, "");
        check("acceso: abbaglianti", LuciFigura.beam(true, 1, 1, 3, 0, 1) == 3, "");
        // 1.0.4 (punto 6): corretta. Posizione 3 = fari accesi (livello 2): l'auto non manda mai gli anabbaglianti
        check("acceso: posizione 3 = fari", LuciFigura.beam(true, 1, 0, 3, 0, -1) == 2, "");
        check("acceso senza dati dettagliati: fari dal vecchio stato", LuciFigura.beam(true, 1, -1, -1, -1, -1) == 2, "");
        check("acceso senza nessun dato: niente", LuciFigura.beam(true, -1, -1, -1, -1, -1) == 0, "");
        check("acceso: frecce dalla leva", LuciFigura.lever(true, 2) == 2 && LuciFigura.lever(true, 7) == 0, "");
        check("lettura per sola temperatura gomme", LuciFigura.readWanted(false, true) && !LuciFigura.readWanted(false, false), "");
        check("stop mai con interruttore spento", !LuciFigura.brake(false, 1, -20f, true) && !LuciFigura.brake(false, -1, -20f, true), "");
        check("stop: si accende solo oltre 2 kW di recupero", LuciFigura.brake(true, -1, -2.5f, false) && !LuciFigura.brake(true, -1, -1.5f, false), "");
        check("stop: accesa resta fino a -1 kW, poi si spegne", LuciFigura.brake(true, -1, -1.5f, true) && !LuciFigura.brake(true, -1, -0.5f, true), "");
        check("stop: consumo positivo o NaN = spento", !LuciFigura.brake(true, -1, 8f, true) && !LuciFigura.brake(true, -1, Float.NaN, true), "");
        check("stop con segnale diretto", LuciFigura.brake(true, 1, 10f, false) && !LuciFigura.brake(true, 0, -10f, true), "");

        // --- tasti Guida ---
        check("valori validi 0/1", GuidaTasti.valid(0) == 0 && GuidaTasti.valid(1) == 1 && GuidaTasti.valid(2) == -1 && GuidaTasti.valid(-1) == -1, "");
        check("tasti nascosti finché i comandi non sono verificati", !GuidaTasti.COMANDI_VERIFICATI && !GuidaTasti.shown(0) && !GuidaTasti.shown(1), "");
        check("con comandi verificati: nascosto solo senza fonte", !GuidaTasti.shown(-1, true) && !GuidaTasti.shown(3, true) && GuidaTasti.shown(0, true), "");
        check("solo in P", GuidaTasti.blocked(1) == null && GuidaTasti.blocked(0) != null && GuidaTasti.blocked(-1) != null, "");

        // --- nome nel riquadro grande (issue SWI69 #20) ---
        String[] n = RadioNome.of(true, false, "RTL102.5", "102,5", "MHz", "Radio");
        check("FM con RDS → nome della stazione", "RTL102.5".equals(n[0]) && "RDS".equals(n[1]), n[0] + " " + n[1]);
        n = RadioNome.of(true, false, "", "93,30", "MHz", "Radio");
        check("FM senza RDS → frequenza", "93,30 MHz".equals(n[0]) && "frequenza".equals(n[1]), n[0]);
        n = RadioNome.of(true, true, "Radio Deejay", "", "", "Radio");
        check("DAB → servizio", "Radio Deejay".equals(n[0]) && "DAB".equals(n[1]), n[0]);
        n = RadioNome.of(true, true, "", "", "", "Radio");
        check("DAB senza nome → sorgente", "Radio".equals(n[0]) && "sorgente".equals(n[1]), n[0]);
        n = RadioNome.of(false, false, "", "", "", "Bluetooth");
        check("altra sorgente senza titolo → sorgente", "Bluetooth".equals(n[0]), n[0]);
        n = RadioNome.of(false, false, "Brano", "", "", "Bluetooth");
        check("altra sorgente → titolo", "Brano".equals(n[0]) && "media".equals(n[1]), n[0]);
        System.out.println(failed == 0 ? "TUTTE OK" : failed + " FALLITE");
        System.exit(failed == 0 ? 0 : 1);
    }
}
