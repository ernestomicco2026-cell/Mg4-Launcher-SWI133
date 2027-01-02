// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.ui;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 1.0.1 (issue SWI68 #76): scelta dei tasti del menu Guida, senza Android (provabile a parte). In Impostazioni → Guida
 * l'utente accende o spegne i tasti (LKA, One Pedal, ACC, Riscaldamento batteria…) e ne sceglie l'ordine; di serie
 * tutti, nell'ordine di prima. I tasti che l'auto non ha non compaiono comunque. Le righe Profilo, Modalità di guida e
 * Recupero restano come prima (stesso elenco, stesse regole).
 */
public final class GuidaChoice {
    /** Identificativi salvati nelle preferenze (Prefs.GD_* li riprende da qui). */
    public static final String LKA = "lka", OPD = "opd", ACC = "acc", HEAT = "riscaldamento";
    /** 1.0.2: abbaglianti automatici e riconoscimento dei cartelli, dopo LKA, ACC e riscaldamento della batteria. */
    public static final String BEAM = "abbaglianti", SIGNS = "cartelli";
    /** Tasti del menu Guida (caselle), nell'ordine di serie. */
    public static final String[] TILES = {LKA, OPD, ACC, HEAT, BEAM, SIGNS};

    /**
     * 1.0.2: un elenco salvato prima della 1.0.2 non conosce i tasti nuovi: si aggiungono una volta, accesi, subito dopo
     * l'ultimo tasto (casella) salvato; le righe (profili, modalità…) restano dove erano.
     */
    public static List<String> addNew(List<String> saved) {
        List<String> out = new ArrayList<>(saved);
        int at = 0;
        for (int i = 0; i < out.size(); i++) if (isTile(out.get(i))) at = i + 1;
        for (String id : new String[]{BEAM, SIGNS}) {
            if (out.contains(id)) continue;
            out.add(at++, id);
        }
        return out;
    }

    private GuidaChoice() {}

    public static boolean isTile(String id) {
        for (String t : TILES) if (t.equals(id)) return true;
        return false;
    }

    /**
     * Ordine per le impostazioni: prima le voci salvate che l'auto ha (nell'ordine salvato), poi quelle che l'auto ha ma
     * non erano salvate (spente), nell'ordine di serie.
     */
    public static List<String> order(List<String> saved, List<String> available) {
        List<String> out = new ArrayList<>();
        for (String id : saved) if (available.contains(id) && !out.contains(id)) out.add(id);
        for (String id : available) if (!out.contains(id)) out.add(id);
        return out;
    }

    /** Tasti da mostrare nel menu Guida, nell'ordine scelto: salvati, presenti sull'auto, riscaldamento solo se acceso. */
    public static List<String> visibleTiles(List<String> saved, Collection<String> supported, boolean heatButton) {
        List<String> out = new ArrayList<>();
        for (String id : saved) {
            if (!isTile(id) || !supported.contains(id) || out.contains(id)) continue;
            if (HEAT.equals(id) && !heatButton) continue;
            out.add(id);
        }
        return out;
    }

    /** 1.0.5 (punto 3): il riscaldamento si aggiorna solo se la sua voce era nell'elenco mostrato, altrimenti resta com'era. */
    public static boolean heatAfter(List<String> chosen, List<String> available, boolean before) {
        return available.contains(HEAT) ? chosen.contains(HEAT) : before;
    }

    /** 1.0.5: ultima modifica fatta con lo stato del riscaldamento non leggibile e il tasto acceso (per verifica.guida). */
    public static volatile boolean heatKept;
    public static final String HEAT_KEPT = "riscaldamento: scelta conservata (stato non leggibile)";

    /**
     * Da salvare dopo la scelta: le voci accese nell'ordine scelto, più quelle salvate che l'auto adesso non riporta
     * (es. profili non ancora creati), che restano come erano.
     */
    public static List<String> toSave(List<String> chosen, List<String> saved, List<String> available) {
        List<String> keep = new ArrayList<>(chosen);
        for (String id : saved) if (!HEAT.equals(id) && !available.contains(id) && !keep.contains(id)) keep.add(id);
        // 1.0.5 (punto 3): il riscaldamento non leggibile torna al posto che aveva
        int heat = saved.indexOf(HEAT);
        if (heat >= 0 && !available.contains(HEAT) && !keep.contains(HEAT)) keep.add(Math.min(heat, keep.size()), HEAT);
        return keep;
    }
}
