// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.4 (punto 3, issue SWI68 #89): titoli della musica USB scritti nei file con la codifica turca (Windows-1254) ma
 * letti come occidentale (Latin-1): «Çakýl Taþlarý» al posto di «Çakıl Taşları». Le due codifiche differiscono solo in
 * sei lettere, che qui si rimettono a posto. Solo con la lingua turca: in islandese quelle lettere sono giuste, e la ý
 * anche in ceco e slovacco. Senza Android, provata a parte.
 */
public final class TurkishTitles {
    private TurkishTitles() {}

    /** La correzione vale solo se la lingua in uso (del launcher, o di Android con il launcher su automatico) è il turco. */
    public static boolean active(String language) {
        return "tr".equals(language);
    }

    /** ý → ı, þ → ş, ð → ğ, Ý → İ, Þ → Ş, Ð → Ğ. null resta null, un testo già giusto resta uguale. */
    public static String fix(String s) {
        if (s == null || s.isEmpty()) return s;
        char[] c = null;
        for (int i = 0; i < s.length(); i++) {
            char r;
            switch (s.charAt(i)) {
                case 'ý': r = 'ı'; break;
                case 'þ': r = 'ş'; break;
                case 'ð': r = 'ğ'; break;
                case 'Ý': r = 'İ'; break;
                case 'Þ': r = 'Ş'; break;
                case 'Ð': r = 'Ğ'; break;
                default: continue;
            }
            if (c == null) c = s.toCharArray();
            c[i] = r;
        }
        return c == null ? s : new String(c);
    }
}
