// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.Map;

/**
 * 1.0.2 (issue SWI69 #18): abbinamento di un nome di stazione a un logo di un pacchetto, senza Android (provabile a
 * parte). Solo regole sicure: nome esatto normalizzato (con o senza «radio» davanti), alias scritti a mano nel file
 * alias.txt del pacchetto, e corrispondenza per inizio di parola (aggiunta J, issue SWI68 #81): il nome trasmesso
 * comincia con il nome di un logo di almeno 4 caratteri che finisce dove finisce una parola del nome, e c'è UN SOLO
 * logo così; con due o più candidati nessun logo. Nessuna corrispondenza «furba» (sigle senza vocali, somiglianze):
 * quelle si scrivono negli alias.
 */
public final class LogoMatch {
    private LogoMatch() {}

    /** Nome esatto o alias: la chiave del logo, o null. */
    public static String exact(Map<String, ?> files, Map<String, String> alias, String norm) {
        if (norm == null || norm.isEmpty()) return null;
        if (files.containsKey(norm)) return norm;
        String a = alias.get(norm);
        if (a != null && files.containsKey(a)) return a;
        if (norm.startsWith("radio") && files.containsKey(norm.substring(5))) return norm.substring(5);
        if (files.containsKey("radio" + norm)) return "radio" + norm;
        return null;
    }

    /**
     * Corrispondenza per inizio di parola: l'unico logo (almeno 4 caratteri) con cui comincia il nome e che finisce su un
     * confine di parola del nome trasmesso (raw); null se nessuno o se i candidati sono più di uno.
     */
    public static String prefix(Map<String, ?> files, String norm, String raw) {
        if (norm == null || norm.isEmpty()) return null;
        java.util.Set<Integer> ends = wordEnds(raw);
        String found = null;
        int n = 0;
        for (String k : files.keySet()) {
            if (k.length() < 4 || k.length() >= norm.length() || !norm.startsWith(k) || !ends.contains(k.length())) continue;
            found = k;
            n++;
        }
        return n == 1 ? found : null;
    }

    /** Lunghezze normalizzate (minuscole, solo lettere e cifre) alla fine di ogni parola del nome. */
    static java.util.Set<Integer> wordEnds(String raw) {
        java.util.Set<Integer> out = new java.util.HashSet<>();
        if (raw == null) return out;
        String s = java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(java.util.Locale.ROOT);
        int len = 0;
        boolean inWord = false;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            boolean al = (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9');
            if (al) {
                len++;
                inWord = true;
            } else if (inWord && ch != '.' && ch != ',' && ch != '\'') {   // «102.5» e «Rock'n» restano una parola
                out.add(len);
                inWord = false;
            }
        }
        if (inWord) out.add(len);
        return out;
    }
}
