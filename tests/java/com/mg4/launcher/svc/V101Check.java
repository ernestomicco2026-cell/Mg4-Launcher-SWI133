// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/** 1.0.1: prove senza Android del conteggio di controllo.retroAvvio per versione e del confronto delle stazioni. */
public final class V101Check {
    static int failed;

    static void check(String name, boolean ok, String why) {
        System.out.println((ok ? "OK " : "FALLITA ") + name + (ok ? "" : ": " + why));
        if (!ok) failed++;
    }

    public static void main(String[] a) {
        long now = 1_800_000_000_000L, day = 24L * 3600 * 1000;
        // retroAvvio: le righe vecchie (senza versione) e quelle di un'altra versione non danno ✗
        String saved = (now - 5 * day) + "|com.saicmotor.hmi.aroundview\n" + RetroAvvioConto.riga(now - 2 * day, "aroundview", "1.0.0") + "\n"
                + RetroAvvioConto.riga(now - day, "aroundview", "1.0.1");
        RetroAvvioConto.Esito e = RetroAvvioConto.conta(saved, "1.0.1", now);
        check("una volta con la versione in uso", e.ora == 1 && !e.ok(), e.ora + "");
        check("due volte prima (riga vecchia e 1.0.0)", e.prima == 2, e.prima + "");
        check("testo con «prima della»", e.testo("1.0.1").contains("prima della 1.0.1: 2 volte"), e.testo("1.0.1"));
        RetroAvvioConto.Esito old = RetroAvvioConto.conta((now - day) + "|aroundview\n" + RetroAvvioConto.riga(now - day, "x", "1.0.0"), "1.0.1", now);
        check("solo eventi di prima: nessun ✗", old.ok() && old.prima == 2, old.testo("1.0.1"));
        RetroAvvioConto.Esito week = RetroAvvioConto.conta(RetroAvvioConto.riga(now - 8 * day, "x", "1.0.1"), "1.0.1", now);
        check("più vecchio di una settimana: non conta", week.ok() && week.prima == 0, week.testo("1.0.1"));
        check("righe rovinate ignorate", RetroAvvioConto.conta("abc\n|x|1.0.1\n\n", "1.0.1", now).ok(), "");
        check("nessuna riga", RetroAvvioConto.conta("", "1.0.1", now).ok() && RetroAvvioConto.conta(null, "1.0.1", now).ok(), "");

        // homeRadio: stessa frequenza con il nome RDS nuovo = nessun cambio
        int FM = StationCompare.FM, DAB = StationCompare.DAB;
        check("FM 87,6: nome RDS arrivato (8760fm → easyrock)", StationCompare.same(FM, 87600, 0, "87.60FM", FM, 87600, 0, "Easy Rock"), "");
        check("FM frequenza diversa = cambio", !StationCompare.same(FM, 87600, 0, "Easy Rock", FM, 101500, 0, "Easy Rock"), "");
        check("banda diversa = cambio", !StationCompare.same(FM, 87600, 0, "X", DAB, 0, 0x5201L, "X"), "");
        check("DAB stesso servizio, nome aggiornato", StationCompare.same(DAB, 0, 0x5201L, "Radio 1", DAB, 0, 0x5201L, "RADIO 1 HD"), "");
        check("DAB servizio diverso = cambio", !StationCompare.same(DAB, 0, 0x5201L, "Radio 1", DAB, 0, 0x5202L, "Radio 2"), "");
        check("DAB identificativo arrivato dopo (0 → servizio), stesso nome", StationCompare.same(DAB, 0, 0, "Radio 1", DAB, 0, 0x5201L, "Radio 1"), "");
        check("DAB senza identificativo e nome diverso = cambio", !StationCompare.same(DAB, 0, 0, "Radio 1", DAB, 0, 0x5201L, "Radio 2"), "");
        check("DAB nome non ancora arrivato: nessun cambio", StationCompare.same(DAB, 0, 0, "", DAB, 0, 0x5201L, "Radio 2"), "");
        check("AM: conta la frequenza", StationCompare.same(StationCompare.AM, 999, 0, "a", StationCompare.AM, 999, 0, "b"), "");
        System.out.println(failed == 0 ? "TUTTE OK" : failed + " FALLITE");
        if (failed > 0) System.exit(1);
    }
}
