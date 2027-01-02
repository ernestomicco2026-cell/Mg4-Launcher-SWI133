// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

/**
 * 1.0.5 (studio dei dati 4G): regole senza Android, provate a parte. Le letture permesse (tutto il resto è vietato), una
 * richiesta al giorno al massimo, le fasce del segnale, le categorie degli errori e le righe del log.
 */
public final class DatiLogic {
    public static final String TBOX = "com.saicmotor.sdk.vehiclesettings.IVehicleTboxService";
    public static final String HUB = "com.saicmotor.sdk.vehiclesettings.IHubService";
    public static final String VEICOLO = "com.saicvehicleservice.IVehicleAidlInterface";
    public static final String RISPOSTA = "com.saicvehicleservice.inteface.IExpandCallback";   // «inteface» è scritto così nell'originale

    // codici ricontrollati nel firmware SWI133 R36
    public static final int HUB_SERVIZIO = 1;
    public static final int T_CONNESSA = 42, T_SEGNALE = 45, T_RETE = 48, T_ANTENNE = 53, T_DATI = 55;
    public static final int V_ATTIVATA = 3, V_EXPAND = 27, EXPAND_TRAFFICO = 2;

    private DatiLogic() {}

    /** Solo letture: qualsiasi altro codice di questi servizi è vietato. */
    public static boolean permesso(String servizio, int codice) {
        switch (servizio) {
            case TBOX: return codice == T_CONNESSA || codice == T_SEGNALE || codice == T_RETE || codice == T_ANTENNE || codice == T_DATI;
            case HUB: return codice == HUB_SERVIZIO;
            case VEICOLO: return codice == V_ATTIVATA || codice == V_EXPAND;
            default: return false;
        }
    }

    // ---- una richiesta al giorno --------------------------------------------------------------------------------

    /**
     * Giorni già usati («aaaa-mm-gg», separati da virgole) più quelli visti con l'orologio tornato indietro («<giorno»).
     * Con una data più vecchia dell'ultima richiesta non si chiede niente; se per 3 giorni diversi l'orologio resta
     * indietro, era sbagliato quello dell'ultima richiesta e dal giorno dopo si ricomincia.
     */
    public static final class Giorni {
        final TreeSet<String> usati = new TreeSet<>(), indietro = new TreeSet<>();

        public Giorni(String salvati) {
            for (String g : salvati == null ? new String[0] : salvati.split(",")) {
                if (g.startsWith("<")) indietro.add(g.substring(1));
                else if (!g.isEmpty()) usati.add(g);
            }
        }

        /** Oggi si può chiedere? Chi chiama salva {@link #salva} se {@link #cambiato} è vero. */
        public boolean libero(String oggi) {
            if (usati.isEmpty() || oggi.compareTo(usati.last()) > 0) return true;
            if (oggi.equals(usati.last())) return false;
            if (indietro.add(oggi) && indietro.size() >= 3) {
                usati.clear();
                usati.addAll(indietro);
                indietro.clear();
            }
            return false;
        }

        public void usa(String oggi) {
            usati.add(oggi);
            indietro.clear();
            while (usati.size() > 5) usati.pollFirst();
        }

        public String salva() {
            List<String> l = new ArrayList<>(usati);
            for (String g : indietro) l.add("<" + g);
            return String.join(",", l);
        }
    }

    // ---- testi --------------------------------------------------------------------------------------------------

    /** Segnale a fasce; valori da 0 a 31 come nei modem (99 = non noto). */
    public static String segnale(int csq) {
        if (csq <= 0 || csq > 31) return "assente";
        return csq < 10 ? "debole" : csq < 15 ? "medio" : "buono";
    }

    /** Categoria nostra di un errore del servizio, dal solo codice numerico. */
    public static String categoria(int codice, boolean rete) {
        if (!rete) return "rete assente";
        switch (codice) {
            case 10007: return "non attivata";            // il servizio lo usa quando manca l'attivazione o l'identificativo
            case 404: case 502: case 504: case 1008: case 10004: return "rete assente";
            case 10001: case 10002: case 10003: case 10005: case 10006: return "rifiutata dal server";
            default: return codice >= 90001 && codice <= 90008 ? "rifiutata dal server" : "altro";
        }
    }

    /** Prima antenna valida {paese, rete}; campi = solo paese e rete di ogni voce, già senza la posizione. */
    public static String operatore(int[][] voci) {
        for (int[] v : voci) if (v[0] >= 200 && v[0] <= 799 && v[1] >= 0 && v[1] <= 999) return "paese " + v[0] + ", rete " + v[1];
        return "nessuna antenna valida";
    }

    /** Numero letto dalla risposta: -1 = non valido. Il valore arrivato non si scrive mai. */
    public static long numero(Object o) {
        if (o instanceof Integer || o instanceof Long) return Math.max(-1, ((Number) o).longValue());
        if (o instanceof String && ((String) o).matches("[0-9]{1,14}")) return Long.parseLong((String) o);
        return -1;
    }

    /** tre = totale, usato, rimasto (-1 = non valido). usatoPrima -1 = prima lettura. */
    public static String traffico(int codice, long[] tre, int avviso, long usatoPrima, int giorniPrima, String schermo) {
        String[] nomi = {"totale ", "usato ", "rimasto "};
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) sb.append(i == 0 ? "" : " · ").append(nomi[i]).append(tre[i] < 0 ? "non valido" : String.valueOf(tre[i]));
        sb.append(" · avviso ").append(avviso > 0 ? "sì (" + avviso + " caratteri)" : "no");
        if (usatoPrima >= 0 && tre[1] >= 0 && giorniPrima > 0) {
            String da = giorniPrima == 1 ? "da ieri" : "da " + giorniPrima + " giorni";
            sb.append(" · usato ").append(da).append(' ').append(tre[1] >= usatoPrima ? "+" + (tre[1] - usatoPrima) : "ripartito")
                    .append(" · schermo ").append(da).append(' ').append(schermo);
        } else sb.append(" · prima lettura: confronto dalla prossima");
        return sb.append(" · codice ").append(codice).append(" · unità non nota").toString();
    }

    public static String verifica(int tentativi, int nascosti, int vietati) {
        boolean ok = tentativi <= 1 && vietati == 0;
        return (ok ? "✓ solo letture" : vietati > 0 ? "✗ comandi vietati richiesti e fermati " + vietati : "✗ troppi tentativi")
                + " · tentativi di oggi " + tentativi + " su 1 al massimo · valori nascosti " + nascosti;
    }

    static List<String> servizi() {
        return Arrays.asList(TBOX, HUB, VEICOLO);
    }
}
