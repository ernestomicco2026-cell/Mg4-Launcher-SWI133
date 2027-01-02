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
        int nAfter = 0, nBefore = 0, nUnknown = 0, ours = 0, oursBefore = 0;
        java.util.Map<String, Integer> others = new java.util.TreeMap<>();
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
            if (start) {
                String p = pkgOf(texts, i);
                if (!p.equals(pkg)) others.merge(p, 1, Integer::sum);
                else if (group == before) oursBefore++;
                else ours++;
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
        String v = (ours > 0 ? "✗ " : "· ") + othersText(others) + " · launcher " + ours
                + (oursBefore > 0 ? " (prima dell'aggiornamento " + oursBefore + ")" : "")
                + String.format(Locale.US, " · dopo l'aggiornamento a %s (%s): %d · prima dell'aggiornamento: %d · ora non affidabile: %d",
                version, when, nAfter, nBefore, nUnknown);
        return new CrashAge(sb.toString(), v);
    }

    /** Riga verifica.crashRecenti senza nessun arresto. */
    public static final String NONE = "✓ nessun arresto da 10 minuti prima dell'avvio di Android";

    /** «4 arresti di altre app: a ×3, b ×1», dal più frequente. */
    private static String othersText(java.util.Map<String, Integer> others) {
        List<java.util.Map.Entry<String, Integer>> l = new ArrayList<>(others.entrySet());
        l.sort((a, b) -> b.getValue() - a.getValue());
        int n = 0;
        StringBuilder sb = new StringBuilder();
        for (java.util.Map.Entry<String, Integer> e : l) {
            n += e.getValue();
            sb.append(sb.length() == 0 ? ": " : ", ").append(e.getKey()).append(" ×").append(e.getValue());
        }
        return n + (n == 1 ? " arresto" : " arresti") + " di altre app" + sb;
    }

    /** 1.0.5 (punto 5): app dell'arresto che comincia alla riga i («Process: pkg, PID» o, per i nativi, «>>> pkg <<<»). */
    static String pkgOf(List<String> texts, int i) {
        if (texts.get(i).contains("IN SYSTEM PROCESS")) return "system_server";
        for (int k = i + 1; k < Math.min(texts.size(), i + 12) && !starts(texts.get(k)); k++) {
            String l = texts.get(k);
            int a = l.indexOf("Process: "), from = a + 9, to = a < 0 ? -1 : l.indexOf(',', from);
            if (a >= 0 && to < 0) to = l.length();
            if (a < 0 && (a = l.indexOf(">>> ")) >= 0) {
                from = a + 4;
                to = l.indexOf(" <<<", from);
            }
            if (to <= from) continue;
            String p = l.substring(from, to).trim();
            int sub = p.indexOf(':');   // processo secondario della stessa app
            return sub > 0 ? p.substring(0, sub) : p;
        }
        return "app non indicata";
    }
}
