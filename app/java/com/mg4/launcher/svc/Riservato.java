// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 1.0.5 (protezione dei log): l'unica funzione che pulisce tutto il testo che esce dal launcher (log inviati e salvati,
 * rapporti, registro dei crash delle altre app). Il valore dei campi riservati e i numeri di 15 cifre o più (IMSI, IMEI,
 * ICCID) diventano «<nascosto>». Conta il nome del campo seguito da «=» o «:», quindi «assign» e «Vincolo» restano.
 * <p>
 * Restano anche quattro cose dei log di oggi che non sono dati personali e servono a capire i guasti: gli indirizzi a 16
 * cifre degli arresti nativi (righe F/DEBUG o «pc»; nessun codice della SIM ha 16 cifre), Long.MAX_VALUE, il token di finestra
 * di Android («token=Token{…») e l'uid Linux dei permessi negati («uid=10062 requires android.permission…»).
 * Senza Android, provata a parte.
 */
public final class Riservato {
    public static final String NASCOSTO = "<nascosto>";

    private static final Pattern CAMPI = Pattern.compile(
            "(?<![A-Za-z0-9])((?:[A-Za-z0-9]+[_-])*(?:avn[_-]?id|(?:[A-Za-z]+)?token|user[_-]?id|uid|sign|signature|aes[_-]?key|imsi|iccid|imei|vin))"
                    + "(\\\\?[\"']?\\s*[=:]\\s*)(?!Token\\{|<nascosto>|\\d{4,7} requires android\\.permission)"
                    + "(\\\\?\"[^\"\\n]*\"?|'[^'\\n]*'?|(?:Bearer\\s+)?[^\\s,;&\"'}\\])]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern NUMERI = Pattern.compile("(?<![0-9.])[0-9]{15,}(?![0-9])");

    /** Valori nascosti nell'ultimo log preparato, per verifica.studioDati. */
    private static volatile int ultimi;

    private Riservato() {}

    public static int ultimi() {
        return ultimi;
    }

    /** Come {@link #pulisci}, e ricorda quanti valori ha nascosto. */
    public static String log(String testo) {
        int[] n = new int[1];
        String t = pulisci(testo, n);
        ultimi = n[0];
        return t;
    }

    public static String pulisci(String testo) {
        return pulisci(testo, new int[1]);
    }

    private static String pulisci(String testo, int[] n) {
        if (testo == null || testo.isEmpty()) return testo;
        Matcher m = CAMPI.matcher(testo);
        StringBuffer sb = new StringBuffer(testo.length());
        while (m.find()) {
            n[0]++;
            m.appendReplacement(sb, Matcher.quoteReplacement(m.group(1) + m.group(2) + NASCOSTO));
        }
        m.appendTail(sb);
        String t = sb.toString();
        m = NUMERI.matcher(t);
        sb = new StringBuffer(t.length());
        while (m.find()) {
            String v = m.group();
            if (v.equals("9223372036854775807") || indirizzoNativo(t, m.start(), m.end())) {
                m.appendReplacement(sb, v);
                continue;
            }
            n[0]++;
            m.appendReplacement(sb, NASCOSTO);
        }
        m.appendTail(sb);
        return sb.toString();
    }

    /** Parola di 16 cifre esadecimali in una riga F/DEBUG o dopo «pc»: un indirizzo di memoria. */
    private static boolean indirizzoNativo(String t, int da, int a) {
        while (da > 0 && Character.digit(t.charAt(da - 1), 16) >= 0) da--;
        while (a < t.length() && Character.digit(t.charAt(a), 16) >= 0) a++;
        if (a - da != 16) return false;
        if (da >= 3 && t.startsWith("pc ", da - 3)) return true;
        int f = t.indexOf("F/DEBUG", t.lastIndexOf('\n', da) + 1);
        return f >= 0 && f < da;
    }
}
