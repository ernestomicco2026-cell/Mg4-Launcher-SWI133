// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/** 1.0.2 (allineamento): la chiave della memoria dei tasti separa i servizi anche con lo stesso codice. */
public class HoldKeyCheck {
    static int fail;

    static void check(String name, boolean ok) {
        System.out.println((ok ? "OK  " : "NO  ") + name);
        if (!ok) fail++;
    }

    public static void main(String[] a) {
        java.util.Map<Long, Integer> mem = new java.util.HashMap<>();
        mem.put(HoldKey.of(1, 77), 2);   // clima: sedile del guidatore 77 a livello 2
        check("cartelli (impostazioni 77) non vede il sedile (clima 77)", mem.get(HoldKey.of(3, 77)) == null);
        mem.put(HoldKey.of(3, 77), 1);
        check("il sedile resta 2 dopo i cartelli", mem.get(HoldKey.of(1, 77)) == 2);
        check("53: abbaglianti e accensione del clima separati", HoldKey.of(3, 53) != HoldKey.of(1, 53));
        check("ricarica e clima separati", HoldKey.of(2, 7) != HoldKey.of(1, 7));
        check("stesso servizio e codice = stessa chiave", HoldKey.of(1, 77) == HoldKey.of(1, 77));
        check("codici negativi non si scontrano", HoldKey.of(1, -1) != HoldKey.of(2, -1) && HoldKey.of(0, -1) != HoldKey.of(1, 0));
        System.out.println(fail == 0 ? "TUTTE OK" : fail + " PROVE FALLITE");
    }
}
