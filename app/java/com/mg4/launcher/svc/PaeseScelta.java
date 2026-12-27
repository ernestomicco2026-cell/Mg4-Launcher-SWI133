// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.2: scelta del paese senza Android (provabile a parte), usata dai loghi radio e dal tema «Festa del Paese».
 * <ul>
 *   <li>{@link #pick}: paese scelto a mano nei loghi (il primo) oppure quello automatico;</li>
 *   <li>{@link #order}: paese automatico senza dati RDS. Ordine: lingua e regione d'accordo → fuso → regione da sola →
 *   lingua → IT. Così un'auto italiana con regione di sistema «it-CH» (impostata dal firmware MG) e fuso Europe/Rome
 *   resta in Italia e non diventa Svizzera.</li>
 * </ul>
 */
public final class PaeseScelta {
    public static final String AUTO = "auto";

    private PaeseScelta() {}

    /** choice = "auto" oppure codici separati da virgola ("FR,IT"): il primo scelto a mano, altrimenti auto. */
    public static String pick(String choice, String auto) {
        if (choice != null && !choice.trim().isEmpty() && !AUTO.equals(choice.trim())) {
            for (String s : choice.split(",")) {
                String c = s.trim().toUpperCase(java.util.Locale.ROOT);
                if (c.length() == 2) return c;
            }
        }
        return auto == null ? "" : auto;
    }

    /** true se la scelta è fatta a mano (non «auto»). */
    public static boolean manual(String choice) {
        return !pick(choice, null).isEmpty();
    }

    /**
     * Paese automatico senza RDS: {paese, motivo}. I paesi che non hanno un pacchetto vanno passati come null.
     * L'inglese non conta come accordo tra lingua e regione (è la lingua di partenza del firmware anche fuori dal Regno Unito).
     */
    public static String[] order(String lang, String langCountry, String regionCountry, String tzCountry) {
        String agree = langCountry != null && langCountry.equals(regionCountry) && !"en".equals(lang) ? langCountry : null;
        if (agree != null) return new String[]{agree, "lingua e regione"};
        if (tzCountry != null) return new String[]{tzCountry, "fuso"};
        if (regionCountry != null) return new String[]{regionCountry, "regione"};
        if (langCountry != null) return new String[]{langCountry, "lingua"};
        return new String[]{"IT", "predefinito"};
    }
}
