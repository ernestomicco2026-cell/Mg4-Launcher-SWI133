// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/** 1.0.3 (aggiunta finale, punti 4 e 5): valori degli studi in sola lettura. */
public final class StudyTrackCheck {
    public static void main(String[] a) {
        int fails = 0;
        StudyTrack t = new StudyTrack("porta conducente", "DOOR_POS area sinistra");
        t.read(StudyTrack.NONE);
        if (t.readable()) fails++;
        if (!t.line().equals("porta conducente (DOOR_POS area sinistra): non leggibile (1 letture)")) fails++;
        t.read(0);
        t.read(0);
        t.read(100);
        t.read(StudyTrack.NONE);
        t.read(0);
        if (t.changes() != 2) fails++;
        String l = t.line();
        System.out.println(l);
        if (!l.equals("porta conducente (DOOR_POS area sinistra): primo 0 · ora 0 · cambi 2 · valori [0, 100] · letture non riuscite 2")) fails++;
        System.out.println(fails == 0 ? "TUTTE OK" : fails + " PROVE NON RIUSCITE");
        System.exit(fails == 0 ? 0 : 1);
    }
}
