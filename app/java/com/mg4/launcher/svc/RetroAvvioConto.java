// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 1.0.1 (diagnostica, log del 19/12): conteggio di controllo.retroAvvio, senza Android (provabile a parte). Ogni riga
 * salvata è «ora|telecamera|versione»; le righe senza versione vengono dalle versioni di prima della 1.0.1. Contano per
 * il ✗ solo le volte dell'ultima settimana con la versione in uso; quelle con una versione diversa (o senza) si
 * scrivono a parte come «prima di &lt;versione&gt;», senza ✗.
 */
public final class RetroAvvioConto {
    public static final long SETTIMANA_MS = 7L * 24 * 3600 * 1000;

    /** Esito: volte con la versione in uso, volte di prima, elenco delle une e delle altre. */
    public static final class Esito {
        public int ora, prima;
        public final StringBuilder dettOra = new StringBuilder(), dettPrima = new StringBuilder();

        public boolean ok() {
            return ora == 0;
        }

        public String testo(String versione) {
            String base = ora == 0 ? "con la " + versione + " il launcher non è mai venuto davanti sopra una telecamera nell'ultima settimana"
                    : ora + " volte sopra una telecamera in retromarcia con la " + versione + " nell'ultima settimana: " + dettOra;
            return base + (prima > 0 ? " · prima della " + versione + ": " + prima + " volte (" + dettPrima + "), non contate" : "");
        }
    }

    private RetroAvvioConto() {}

    /** Riga da salvare. */
    public static String riga(long ora, String telecamera, String versione) {
        return ora + "|" + telecamera + "|" + (versione == null ? "" : versione);
    }

    public static Esito conta(String salvate, String versione, long adesso) {
        Esito e = new Esito();
        SimpleDateFormat f = new SimpleDateFormat("dd/MM HH:mm", Locale.ITALY);
        for (String l : salvate == null ? new String[0] : salvate.split("\n")) {
            String[] p = l.split("\\|", -1);
            if (p.length < 2) continue;
            long at;
            try {
                at = Long.parseLong(p[0]);
            } catch (NumberFormatException x) {
                continue;
            }
            if (adesso - at > SETTIMANA_MS) continue;
            boolean questa = p.length >= 3 && versione != null && versione.equals(p[2]);
            StringBuilder d = questa ? e.dettOra : e.dettPrima;
            d.append(d.length() == 0 ? "" : ", ").append(f.format(new Date(at))).append(' ').append(p[1]);
            if (questa) e.ora++;
            else e.prima++;
        }
        return e;
    }
}
