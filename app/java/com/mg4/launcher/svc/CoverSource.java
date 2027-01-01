// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.4 (punto 7, issue SWI132 #7): copertina della musica USB dal campo «cover» del servizio SAIC (USB_CURRENT), senza
 * Android (provata a parte). Solo indirizzi locali (percorso, file://, content://, android.resource://), mai internet;
 * i file musicali non si aprono. L'immagine si riduce alla misura in cui si mostra.
 */
public final class CoverSource {
    public static final int EMPTY = 0, LOCAL = 1, INTERNET = 2, OTHER = 3;
    /** Misura massima letta (lato lungo, px): la copertina si mostra al massimo a ~208 dp. */
    public static final int TARGET_PX = 512;
    /** Oltre questa misura (px per lato) l'immagine si considera rotta o enorme: icona generica. */
    public static final int MAX_SIDE = 8192;

    private CoverSource() {}

    public static int kind(String cover) {
        if (cover == null || cover.trim().isEmpty()) return EMPTY;
        String c = cover.trim().toLowerCase(java.util.Locale.ROOT);
        if (c.startsWith("http://") || c.startsWith("https://") || c.startsWith("ftp://") || c.startsWith("//")) return INTERNET;
        if (c.startsWith("/") || c.startsWith("file://") || c.startsWith("content://") || c.startsWith("android.resource://")) return LOCAL;
        return OTHER;
    }

    public static String kindName(int k) {
        return k == EMPTY ? "vuoto" : k == LOCAL ? "locale" : k == INTERNET ? "internet (ignorato)" : "forma sconosciuta (ignorata)";
    }

    /** inSampleSize per ridurre un'immagine w×h a circa TARGET_PX; 0 = non valida o enorme (icona generica). */
    public static int sample(int w, int h) {
        if (w <= 0 || h <= 0 || w > MAX_SIDE || h > MAX_SIDE) return 0;
        int s = 1;
        while (Math.max(w, h) / (s * 2) >= TARGET_PX) s *= 2;
        return s;
    }
}
