// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 1.0.3 (aggiunta, punto 4, come la SWI68 2.0.3): nei «crash recenti» gli arresti di prima dell'ultimo aggiornamento
 * del launcher non si confondono con quelli nuovi. Ogni riga ha la sua ora; si confronta con PackageInfo.lastUpdateTime.
 * Le righe di prima vanno in fondo, con un conteggio; quelle con l'ora non affidabile (orologio non ancora impostato
 * all'accensione, data «01-01») hanno un gruppo a parte. Senza Android, provata a parte.
 */
public final class CrashAge {
    /** Inizio di un arresto nel buffer crash di logcat (Java o nativo). */
    static boolean starts(String l) {
        return l.contains("FATAL EXCEPTION") || l.contains("*** *** *** *** ***");
    }

    public final String text, verifica;

    private CrashAge(String text, String verifica) {
        this.text = text;
        this.verifica = verifica;
    }

    /**
     * texts/ats: righe del buffer e loro istante (ms; -1 = orologio non impostato; 0 = senza ora, vale la riga prima,
     * già risolta da CrashLog). updatedAt = lastUpdateTime (0 se ignoto). pkg = pacchetto del launcher.
     */
    public static CrashAge of(List<String> texts, long[] ats, long updatedAt, String version, String pkg) {
        List<String> after = new ArrayList<>(), before = new ArrayList<>(), unknown = new ArrayList<>();
        int nAfter = 0, nBefore = 0, nUnknown = 0, oursAfter = 0;
        // un arresto (le sue righe) sta nel gruppo della sua prima riga
        List<String> group = after;
        for (int i = 0; i < texts.size(); i++) {
            String l = texts.get(i);
            long at = ats[i];
            boolean start = starts(l);
            if (start || i == 0) {
                group = at == -1 || updatedAt <= 0 ? unknown : at < updatedAt ? before : after;
                if (start) {
                    if (group == after) nAfter++;
                    else if (group == before) nBefore++;
                    else nUnknown++;
                }
            }
            if (start && group == after) {   // del launcher: il pacchetto nelle prime righe dell'arresto
                for (int k = i; k < Math.min(texts.size(), i + 3); k++) if (texts.get(k).contains(pkg)) {
                    oursAfter++;
                    break;
                }
            }
            group.add(l);
        }
        String when = updatedAt <= 0 ? "ora dell'aggiornamento non nota" : new SimpleDateFormat("dd/MM HH:mm", Locale.US).format(new Date(updatedAt));
        StringBuilder sb = new StringBuilder();
        for (String l : after) sb.append(l).append('\n');
        if (!unknown.isEmpty()) {
            sb.append("----- ora non affidabile (orologio non ancora sincronizzato all'accensione, o aggiornamento senza ora): ")
                    .append(nUnknown).append(" arresti, ").append(unknown.size()).append(" righe -----\n");
            for (String l : unknown) sb.append(l).append('\n');
        }
        if (!before.isEmpty()) {
            sb.append("----- prima dell'aggiornamento a ").append(version).append(" (").append(when).append("): ")
                    .append(nBefore).append(" arresti, ").append(before.size()).append(" righe -----\n");
            for (String l : before) sb.append(l).append('\n');
        }
        String v = String.format(Locale.US, "dopo l'aggiornamento a %s (%s): %d arresti (del launcher %d) · prima dell'aggiornamento: %d · ora non affidabile: %d",
                version, when, nAfter, oursAfter, nBefore, nUnknown);
        return new CrashAge(sb.toString(), v);
    }
}
