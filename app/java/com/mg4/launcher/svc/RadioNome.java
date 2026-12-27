// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.2 (issue SWI69 #20): nome mostrato per la sorgente in onda, uguale nel riquadro grande e nella barra media in basso,
 * senza Android (provato a parte). Radio: nome della stazione (RDS in FM/AM, servizio in DAB) se c'è, altrimenti la
 * frequenza con l'unità (FM/AM) o il nome della sorgente. Altre sorgenti: il titolo, altrimenti il nome della sorgente.
 */
public final class RadioNome {
    private RadioNome() {}

    /** {testo, origine} con origine «RDS», «DAB», «frequenza», «sorgente» o «media». */
    public static String[] of(boolean radio, boolean dab, String title, String freq, String unit, String sourceLabel) {
        String t = title == null ? "" : title.trim();
        if (!radio) return t.isEmpty() ? new String[]{nz(sourceLabel), "sorgente"} : new String[]{t, "media"};
        if (!t.isEmpty()) return new String[]{t, dab ? "DAB" : "RDS"};
        String f = freq == null ? "" : freq.trim();
        if (!dab && !f.isEmpty()) {
            String u = unit == null ? "" : unit.trim();
            return new String[]{u.isEmpty() ? f : f + " " + u, "frequenza"};
        }
        return new String[]{nz(sourceLabel), "sorgente"};
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
