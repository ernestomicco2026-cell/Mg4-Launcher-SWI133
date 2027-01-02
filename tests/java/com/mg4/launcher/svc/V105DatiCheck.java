// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.Map;
import java.util.TreeMap;

/** 1.0.5, studio dei dati 4G: protezione dei log, una richiesta al giorno, contatori di rete, letture permesse. */
public final class V105DatiCheck {
    private static int fails;

    private static void ok(boolean b, String what) {
        System.out.println((b ? "ok   " : "NO   ") + what);
        if (!b) fails++;
    }

    private static Map<String, Long> m(Object... kv) {
        Map<String, Long> o = new TreeMap<>();
        for (int i = 0; i < kv.length; i += 2) o.put((String) kv[i], ((Number) kv[i + 1]).longValue());
        return o;
    }

    public static void main(String[] a) {
        // --- protezione: 20 righe vere (forma dei log di oggi) restano identiche
        String[] vere = {
                "auto.proprietà = 1253 disponibili; TPMS sì, temp. interna no (solo ambient = esterna)",
                "clima.ricircolo = 1 (0 interno, 1 esterno, 2 auto, -1 non supportato)",
                "home.predefinita = nostra",
                "nav.push.altro = codice 11",
                "radio.preferiti = 0 stazioni",
                "veicolo.bind = ok",
                "01:00:25  avvio.boot = ricevuto alle 01:00:25 (locked) · 25 s dall'accensione",
                "01:00:27  finestra = 0×0 · margini sistema 0,0,0,0",
                "13:49:04  radio.corrente = banda 4, 194064 kHz, Radio Maria",
                "13:49:27  ricarica.wireless = valore 0 riservato (prima 8 bloccata dalla chiave (PEPS)) · caricatore presente",
                "01-01 01:00:15.788 E/AndroidRuntime( 3602): \tat android.app.ActivityThread$H.handleMessage(ActivityThread.java:1650)",
                "01-01 01:00:17.279 E/AndroidRuntime( 3658): \tat android.database.sqlite.SQLiteDatabase.openDatabase(SQLiteDatabase.java:739)",
                "pneumatici (grezzo AS/AD/PS/PD) = 220 / 220 / 220 / 220",
                "12-31 13:49:05.788 W/StaticLayout( 3352): maxLineHeight should not be -1.  maxLines:2 lineCount:2",
                "12-31 13:49:04.500 I/MG4L    ( 3352): loghi.stazioni = 2 con logo, 0 senza",
                "12-30 08:00:00.000 F/DEBUG   ( 100):     #01 pc 0000000000012345  /system/lib64/libc.so (abort+120)",
                "12-30 08:00:00.000 F/DEBUG   ( 100):     x0  0000000000000000  x1  000000000000123c  x2  0000007fdb000012  x3  0000000000000008",
                "12-30 08:00:00.000 E/AndroidRuntime( 100): android.view.WindowManager$BadTokenException: token=Token{1a2b3c4 ActivityRecord{5d6e7f8 u0 com.mg4.launcher/.MainActivity t12}}",
                "I/Choreographer( 100): Davey! duration=812ms; Flags=1, IntendedVsync=91234567890, OldestInputEvent=9223372036854775807, NewestInputEvent=0",
                "java.lang.SecurityException: Permission Denial: startForeground from pid=100, uid=10062 requires android.permission.FOREGROUND_SERVICE"};
        ok(vere.length == 20, "20 righe");
        for (String r : vere) ok(r.equals(Riservato.pulisci(r)), "identica: " + r.substring(0, Math.min(60, r.length())));
        ok("assign: 5 · Vincolo = sì · designer=x · gettoni: 3".equals(Riservato.pulisci("assign: 5 · Vincolo = sì · designer=x · gettoni: 3")), "parole nostre non toccate");
        // --- 10 righe con codici finti
        String S = "S3GRETO99";
        String[] finte = {"avnid = " + S, "avn_id = " + S + " ok", "token = " + S, "{\"token\":\"" + S + " x\",\"a\":1}", "uid:" + S, "sign=" + S + "==", "aesKey, x aesKey: " + S,
                "AVN-LOGIN-TOKEN: Bearer " + S, "I/Veh: vin='" + S + "' iccid=" + S + " imei: " + S, "imsi 222109876543210 e iccid 8939100000012345678"};
        for (String r : finte) {
            String p = Riservato.pulisci(r);
            ok(!p.contains(S) && !p.matches("(?s).*[0-9]{15}.*") && p.contains(Riservato.NASCOSTO), "nascosta: " + p);
            ok(p.equals(Riservato.pulisci(p)), "due volte = una volta");
        }
        ok(Riservato.pulisci("{\"token\":\"x\",\"a\":1}").equals("{\"token\":<nascosto>,\"a\":1}"), "il resto della riga resta");
        ok(Riservato.pulisci("{\\\"avnid\\\":\\\"" + S + "\\\"}").indexOf(S) < 0, "JSON dentro un testo");
        Riservato.log("token=a uid=b");
        ok(Riservato.ultimi() == 2, "conta i valori nascosti");
        ok(Riservato.pulisci(null) == null && Riservato.pulisci("").isEmpty(), "vuoto");

        // --- una richiesta al giorno
        DatiLogic.Giorni g = new DatiLogic.Giorni("");
        ok(g.libero("2027-01-02"), "primo giorno: sì");
        g.usa("2027-01-02");
        g = new DatiLogic.Giorni(g.salva());
        ok(!g.libero("2027-01-02"), "secondo avvio lo stesso giorno: no");
        ok(!g.libero("2027-01-01"), "orologio indietro di un giorno: no");
        g = new DatiLogic.Giorni(g.salva());
        ok(!g.libero("2027-01-02"), "orologio rimesso a posto lo stesso giorno: no");
        ok(g.libero("2027-01-03"), "giorno dopo: sì");
        g = new DatiLogic.Giorni("2030-05-05");   // richiesta fatta con una data sbagliata in avanti
        int si = 0;
        for (String d : new String[]{"2027-01-02", "2027-01-02", "2027-01-03", "2027-01-04", "2027-01-04"}) {
            if (g.libero(d)) si++;
            g = new DatiLogic.Giorni(g.salva());
        }
        ok(si == 0 && g.libero("2027-01-05"), "data sbagliata in avanti: dopo 3 giorni si ricomincia");

        // --- letture permesse
        for (int c = 0; c < 90; c++) {
            boolean t = c == 42 || c == 45 || c == 48 || c == 53 || c == 55;
            if (DatiLogic.permesso(DatiLogic.TBOX, c) != t || DatiLogic.permesso(DatiLogic.VEICOLO, c) != (c == 3 || c == 27)) ok(false, "codice " + c);
        }
        ok(!DatiLogic.permesso("com.saicmotor.sdk.systemsettings.IGdprService", 13) && !DatiLogic.permesso(DatiLogic.TBOX, 54), "gli altri servizi e codici: vietati");
        ok(DatiLogic.segnale(0).equals("assente") && DatiLogic.segnale(99).equals("assente") && DatiLogic.segnale(5).equals("debole")
                && DatiLogic.segnale(12).equals("medio") && DatiLogic.segnale(25).equals("buono"), "fasce del segnale");
        ok(DatiLogic.operatore(new int[][]{{-1, 0}, {222, 10}, {208, 1}}).equals("paese 222, rete 10") && DatiLogic.operatore(new int[0][]).equals("nessuna antenna valida"), "operatore");
        ok(DatiLogic.numero(12) == 12 && DatiLogic.numero("34") == 34 && DatiLogic.numero(-5) == -1 && DatiLogic.numero("abc") == -1 && DatiLogic.numero(null) == -1
                && DatiLogic.numero("999999999999999999999") == -1, "numeri");
        ok(DatiLogic.categoria(10007, true).equals("non attivata") && DatiLogic.categoria(10003, true).equals("rifiutata dal server")
                && DatiLogic.categoria(10003, false).equals("rete assente") && DatiLogic.categoria(5, true).equals("altro"), "categorie degli errori");
        String t = DatiLogic.traffico(0, new long[]{1000, 300, 700}, 12, 250, 1, "eth0 50 MB");
        System.out.println(t);
        ok(t.startsWith("totale 1000 · usato 300 · rimasto 700 · avviso sì (12 caratteri) · usato da ieri +50 · schermo da ieri eth0 50 MB"), "riga del traffico");
        ok(DatiLogic.traffico(0, new long[]{-1, 10, -1}, 0, 250, 3, "0 MB").contains("totale non valido · usato 10 · rimasto non valido · avviso no · usato da 3 giorni ripartito"), "non validi e mese nuovo");
        ok(DatiLogic.verifica(1, 3, 0).startsWith("✓ solo letture · tentativi di oggi 1 su 1 al massimo · valori nascosti 3") && DatiLogic.verifica(2, 0, 0).startsWith("✗")
                && DatiLogic.verifica(0, 0, 1).startsWith("✗"), "verifica.studioDati");

        // --- contatori
        ContatoriRete c = new ContatoriRete();
        c.leggi("1", "2027-01-02", m("eth0", 100, "wlan0", 10));
        String allora = c.totali();
        c.leggi("1", "2027-01-02", m("eth0", 150));                 // wlan0 sparita
        c.leggi("1", "2027-01-02", m("eth0", 150, "wlan0", 4));     // tornata da zero
        ok(c.delGiorno("2027-01-02", "eth0") == 150 && c.delGiorno("2027-01-02", "wlan0") == 14, "interfaccia che sparisce e torna");
        c = ContatoriRete.carica(c.salva());
        c.leggi("2", "2027-01-02", m("eth0", 200));                 // avvio nuovo, valore già più alto di prima
        ok(c.delGiorno("2027-01-02", "eth0") == 350, "riavvio: si riparte senza sottrarre");
        c.leggi("2", "2027-01-03", m("eth0", 230));
        ok(c.delGiorno("2027-01-02", "eth0") == 350 && c.delGiorno("2027-01-03", "eth0") == 30, "cambio di giorno");
        ok(!c.leggi("2", "2027-01-03", m("eth0", 230)) && !c.leggi("2", null, m("eth0", 900)), "niente di nuovo, o orologio non a posto: non si scrive");
        c.leggi("2", "2027-01-03", m("eth0", 20));
        ok(c.delGiorno("2027-01-03", "eth0") == 50, "contatore ripartito da zero");
        for (int i = 0; i < 60; i++) c.leggi("x" + i, String.format(java.util.Locale.US, "2027-%02d-%02d", 2 + i / 28, 1 + i % 28), m("eth0", 5));
        ok(c.quantiGiorni() == 40, "ultimi 40 giorni");
        ContatoriRete k = new ContatoriRete();
        k.leggi("1", "2027-01-02", m("eth0", 5_000_000));
        allora = k.totali();
        k.leggi("1", "2027-01-03", m("eth0", 65_000_000));
        ok(k.daAllora(allora).equals("eth0 60 MB") && ContatoriRete.carica("rotto").quantiGiorni() == 0 && ContatoriRete.carica(null).quantiGiorni() == 0, "MB tra due letture, file rovinato");
        System.out.println(fails == 0 ? "TUTTE OK" : fails + " PROVE NON RIUSCITE");
        System.exit(fails == 0 ? 0 : 1);
    }
}
