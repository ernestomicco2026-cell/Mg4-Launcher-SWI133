// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.Map;
import java.util.TreeMap;

/**
 * 1.0.5 (studio dei dati 4G, punto 4): byte passati per ogni interfaccia di rete dello schermo, per giorno. I contatori
 * del sistema ripartono da zero a ogni avvio di Android, o se l'interfaccia sparisce e torna: se il valore è più basso
 * (o l'avvio è un altro) si riparte da lì senza sottrarre. Gli ultimi 40 giorni. Senza Android, provata a parte.
 */
public final class ContatoriRete {
    static final int GIORNI = 40;
    private String avvio = "";
    private final TreeMap<String, Long> prima = new TreeMap<>();
    private final TreeMap<String, Long> totale = new TreeMap<>();
    private final TreeMap<String, TreeMap<String, Long>> giorni = new TreeMap<>();

    /** giorno null = orologio dell'auto non a posto: non si conta, al prossimo giro si recupera. true = è cambiato qualcosa. */
    public boolean leggi(String avvioOra, String giorno, Map<String, Long> ora) {
        if (giorno == null) return false;
        if (!avvioOra.equals(avvio)) {
            prima.clear();
            avvio = avvioOra;
        }
        boolean cambiato = false;
        for (Map.Entry<String, Long> e : ora.entrySet()) {
            long v = e.getValue();
            Long p = prima.get(e.getKey());
            long in = p == null || v < p ? v : v - p;
            prima.put(e.getKey(), v);
            if (in <= 0) continue;
            cambiato = true;
            totale.merge(e.getKey(), in, Long::sum);
            giorni.computeIfAbsent(giorno, k -> new TreeMap<>()).merge(e.getKey(), in, Long::sum);
        }
        while (giorni.size() > GIORNI) giorni.pollFirstEntry();
        return cambiato;
    }

    public long delGiorno(String giorno, String rete) {
        TreeMap<String, Long> g = giorni.get(giorno);
        return g == null || !g.containsKey(rete) ? 0 : g.get(rete);
    }

    public int quantiGiorni() {
        return giorni.size();
    }

    /** Totale da sempre per interfaccia, da confrontare tra due letture del traffico. */
    public String totali() {
        return scrivi(totale);
    }

    /** «eth0 120 MB, wlan0 3 MB» tra un {@link #totali} di prima e adesso. */
    public String daAllora(String allora) {
        Map<String, Long> a = leggi(allora);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Long> e : totale.entrySet()) {
            long d = e.getValue() - (a.containsKey(e.getKey()) ? a.get(e.getKey()) : 0);
            if (d >= 1_000_000) sb.append(sb.length() == 0 ? "" : ", ").append(e.getKey()).append(' ').append(d / 1_000_000).append(" MB");
        }
        return sb.length() == 0 ? "0 MB" : sb.toString();
    }

    public String salva() {
        StringBuilder sb = new StringBuilder(avvio).append('\n').append(scrivi(prima)).append('\n').append(scrivi(totale));
        for (Map.Entry<String, TreeMap<String, Long>> g : giorni.entrySet()) sb.append('\n').append(g.getKey()).append(' ').append(scrivi(g.getValue()));
        return sb.toString();
    }

    public static ContatoriRete carica(String s) {
        ContatoriRete c = new ContatoriRete();
        String[] r = s == null ? new String[0] : s.split("\n", -1);
        if (r.length < 3) return c;
        c.avvio = r[0];
        c.prima.putAll(leggi(r[1]));
        c.totale.putAll(leggi(r[2]));
        for (int i = 3; i < r.length; i++) {
            int k = r[i].indexOf(' ');
            if (k > 0) c.giorni.put(r[i].substring(0, k), leggi(r[i].substring(k + 1)));
        }
        return c;
    }

    private static String scrivi(Map<String, Long> m) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Long> e : m.entrySet()) sb.append(sb.length() == 0 ? "" : ";").append(e.getKey()).append('=').append(e.getValue());
        return sb.toString();
    }

    private static TreeMap<String, Long> leggi(String s) {
        TreeMap<String, Long> m = new TreeMap<>();
        for (String p : s == null ? new String[0] : s.split(";")) {
            int k = p.lastIndexOf('=');
            if (k <= 0) continue;
            try {
                m.put(p.substring(0, k), Long.parseLong(p.substring(k + 1)));
            } catch (NumberFormatException ignored) {
                // riga rovinata: si salta
            }
        }
        return m;
    }
}
