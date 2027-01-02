// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.Arrays;
import java.util.List;

/** 1.0.3 (aggiunta, punto 4): crash recenti divisi tra prima e dopo l'ultimo aggiornamento del launcher. */
public final class CrashAgeCheck {
    public static void main(String[] a) {
        int fails = 0;
        long upd = 1_800_000_000_000L;
        List<String> t = Arrays.asList(
                "12-30 08:00:00.000 E/AndroidRuntime( 100): FATAL EXCEPTION: main",
                "12-30 08:00:00.000 E/AndroidRuntime( 100): Process: com.mg4.launcher, PID: 100",
                "12-30 08:00:00.000 E/AndroidRuntime( 100): java.lang.IllegalStateException: SharedPreferences in credential encrypted storage",
                "01-01 00:00:05.000 E/AndroidRuntime( 200): FATAL EXCEPTION: main",
                "01-01 00:00:05.000 E/AndroidRuntime( 200): Process: com.saicmotor.service.radio, PID: 200",
                "12-30 10:00:00.000 E/AndroidRuntime( 300): FATAL EXCEPTION: main",
                "12-30 10:00:00.000 E/AndroidRuntime( 300): Process: com.mg4.launcher, PID: 300");
        long[] at = {upd - 3600_000, upd - 3600_000, upd - 3600_000, -1, -1, upd + 3600_000, upd + 3600_000};
        CrashAge c = CrashAge.of(t, at, upd, "1.0.3", "com.mg4.launcher");
        String[] lines = c.text.split("\n");
        if (!lines[0].contains("PID: 300") && !lines[0].contains("( 300)")) fails++;   // prima quelli dopo l'aggiornamento
        if (!c.text.contains("----- prima dell'aggiornamento a 1.0.3")) fails++;
        if (c.text.indexOf("prima dell'aggiornamento") < c.text.indexOf("ora non affidabile")) fails++;   // prima in fondo
        if (!c.text.contains("1 arresti, 3 righe")) fails++;
        // 1.0.5 (punto 5): la riga comincia con le app e quante volte; i conti per data restano in fondo
        if (!c.verifica.startsWith("✗ 1 arresto di altre app: com.saicmotor.service.radio ×1 · launcher 1 (prima dell'aggiornamento 1)")) fails++;
        if (!c.verifica.contains("dopo l'aggiornamento a 1.0.3 (")) fails++;
        if (!c.verifica.endsWith(": 1 · prima dell'aggiornamento: 1 · ora non affidabile: 1")) fails++;
        CrashAge n = CrashAge.of(t, at, 0, "1.0.3", "com.mg4.launcher");
        if (!n.verifica.contains("ora dell'aggiornamento non nota") || !n.verifica.contains("ora non affidabile: 3")) fails++;
        System.out.println(c.verifica);
        System.out.println(fails == 0 ? "TUTTE OK" : fails + " PROVE NON RIUSCITE");
        System.exit(fails == 0 ? 0 : 1);
    }
}
