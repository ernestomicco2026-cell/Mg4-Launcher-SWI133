// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.Locale;
import java.util.TreeSet;

/**
 * 1.0.3 (aggiunta finale, punti 4 e 5): un valore letto più volte per gli studi in sola lettura. Ricorda il primo
 * valore, l'ultimo, quante volte è cambiato e quali valori ha visto (al massimo 12). Integer.MIN_VALUE = non leggibile.
 * Senza Android, provata a parte.
 */
public final class StudyTrack {
    public static final int NONE = Integer.MIN_VALUE;
    private final String name, source;
    private int first = NONE, last = NONE, changes, reads, unreadable;
    private final TreeSet<Integer> seen = new TreeSet<>();

    public StudyTrack(String name, String source) {
        this.name = name;
        this.source = source;
    }

    public synchronized void read(int v) {
        reads++;
        if (v == NONE) {
            unreadable++;
            return;
        }
        if (first == NONE) first = v;
        else if (v != last && last != NONE) changes++;
        last = v;
        if (seen.size() < 12) seen.add(v);
    }

    public synchronized boolean readable() {
        return first != NONE;
    }

    public synchronized int changes() {
        return changes;
    }

    /** «nome (fonte): primo 1 · ora 3 · cambi 2 · valori [1, 3]» oppure «nome (fonte): non leggibile (n letture)». */
    public synchronized String line() {
        if (first == NONE) return String.format(Locale.US, "%s (%s): non leggibile (%d letture)", name, source, reads);
        return String.format(Locale.US, "%s (%s): primo %d · ora %s · cambi %d · valori %s%s", name, source, first,
                last == NONE ? "non leggibile" : String.valueOf(last), changes, seen, unreadable > 0 ? " · letture non riuscite " + unreadable : "");
    }
}
