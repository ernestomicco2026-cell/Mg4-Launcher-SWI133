// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import java.util.List;

/**
 * 1.0.3 (punto 1, regola comune dei 4 launcher): levetta destra del volante. Senza Android, provata a parte.
 *
 * Quando arriva un tasto della levetta si ricorda sorgente e stato, si aspettano fino a 500 ms: se l'auto ha già
 * cambiato stazione/brano o stato da sola il launcher non fa niente, altrimenti esegue il comando sulla sorgente in onda.
 * Mai durante una chiamata, mai in retromarcia, mai su Android Auto / CarPlay (li gestisce il telefono).
 *
 * Sulla SWI133 vale come sulla SWI132 (scelta di Ernesto del 28/12).
 *
 * 1.0.4 (punto 1, issue SWI132 #6): tabella giusta dei codici, uguale nei 4 launcher.
 *   avviso SAIC (hardkey.report)   SystemUI (KEY_CODE)   significato
 *   297                            1                     volume +        mai della levetta
 *   298                            2                     volume −        mai della levetta
 *   299                            4                     indietro
 *   300                            5                     avanti
 *   301                            3                     pressione (play/pausa)
 * Nella 1.0.3 il 297 e il 298 erano presi per avanti e indietro (lettura sbagliata dei log SWI132): la rotella del volume
 * cambiava stazione e le frecce non facevano niente.
 */
public final class LeverRoute {
    public static final int NONE = 0, NEXT = 1, PREV = 2, PRESS = 3;
    public static final long WAIT_MS = 500;

    /** Esecutore scelto. */
    public static final int R_NONE = 0, R_CAR = 1, R_RADIO_FAV = 2, R_RADIO_LIST = 3, R_MG4RADIO = 4, R_SOURCE = 5;

    private LeverRoute() {}

    /** 1.0.4: codici dell'avviso SAIC (hardkey.report). */
    public static final int SAIC_VOL_UP = 297, SAIC_VOL_DOWN = 298, SAIC_PREV = 299, SAIC_NEXT = 300, SAIC_PRESS = 301;
    /** 1.0.4: codici di SystemUI (KEY_CODE) dello stesso gesto. */
    public static final int SYS_PREV = 4, SYS_NEXT = 5;

    /**
     * Azione del tasto. fromReport = avviso SAIC com.saic.keyevent.hardkey.report (300 avanti, 299 indietro,
     * 301 pressione, e i tasti multimediali di Android 87/88/85/79/126/127; 297 e 298 sono il volume: nessuna azione).
     * Dal broadcast di SystemUI nessuna azione: sulla SWI133 lo stesso tasto arriva anche da lì con un altro codice (un
     * comando contato due volte).
     */
    public static int action(boolean fromReport, int code) {
        if (!fromReport) return NONE;
        switch (code) {
            case SAIC_NEXT:
            case 87:   // KEYCODE_MEDIA_NEXT
                return NEXT;
            case SAIC_PREV:
            case 88:   // KEYCODE_MEDIA_PREVIOUS
                return PREV;
            case SAIC_PRESS:
            case 85:   // KEYCODE_MEDIA_PLAY_PAUSE
            case 79:   // KEYCODE_HEADSETHOOK
            case 126:  // KEYCODE_MEDIA_PLAY
            case 127:  // KEYCODE_MEDIA_PAUSE
                return PRESS;
            default:
                return NONE;
        }
    }

    /** 1.0.4: rotella del volume (297/298 dall'avviso SAIC): mai un comando della levetta. */
    public static boolean volume(boolean fromReport, int code) {
        return fromReport && (code == SAIC_VOL_UP || code == SAIC_VOL_DOWN);
    }

    /**
     * 1.0.4 (punto 1d, SWI133): per avanti/indietro SystemUI manda di solito 5/4 per lo stesso gesto; a volte manda
     * altri codici (visti 9, 10, 13, 14), quando la levetta probabilmente comanda altro. true = SystemUI ha mandato per
     * questo gesto un codice diverso da quello atteso: il launcher non fa niente. sysCode &lt; 0 = SystemUI non ha
     * mandato niente (vale la regola normale). Il gesto va dalla pressione (downAt, meno 500 ms di margine) al controllo.
     */
    public static boolean sysConflict(int action, int sysCode, long sysAt, long downAt, long checkAt) {
        if (action != NEXT && action != PREV) return false;
        if (sysCode < 0 || sysAt < downAt - WAIT_MS || sysAt > checkAt) return false;
        return sysCode != (action == NEXT ? SYS_NEXT : SYS_PREV);
    }

    public static String actionName(int a) {
        return a == NEXT ? "avanti" : a == PREV ? "indietro" : a == PRESS ? "pressione" : "nessuna";
    }

    /** Firma dello stato media: se cambia tra il tasto e il controllo, ha agito l'auto. */
    public static String signature(int source, String station, String track, boolean playing) {
        return source + "|" + (station == null ? "" : station) + "|" + (track == null ? "" : track) + "|" + (playing ? 1 : 0);
    }

    /**
     * Motivo per non fare niente (chiamata, R, AA/CarPlay), oppure null. projection = la sorgente in onda è Android
     * Auto o CarPlay.
     */
    public static String ignored(boolean call, boolean reverse, boolean projection) {
        if (call) return "chiamata";
        if (reverse) return "R";
        if (projection) return "AA-CarPlay";
        return null;
    }

    /**
     * Chi esegue. before/after = firme prima e dopo l'attesa; radio = sorgente in onda è la radio; mg4Radio =
     * collegamento con MG4 Radio attivo; favorites = numero di preferite.
     */
    public static int route(int action, String before, String after, boolean radio, boolean mg4Radio, int favorites) {
        if (action == NONE) return R_NONE;
        if (before != null && after != null && !before.equals(after)) return R_CAR;
        if (!radio) return R_SOURCE;
        if (mg4Radio) return R_MG4RADIO;
        if (action == PRESS) return R_SOURCE;
        return favorites > 0 ? R_RADIO_FAV : R_RADIO_LIST;
    }

    /**
     * Preferita successiva/precedente, in cerchio, nell'ordine della lista. Se la stazione in onda non è tra le
     * preferite si va alla prima. -1 se non ci sono preferite.
     */
    public static int nextFavorite(List<String> keys, String current, boolean forward) {
        if (keys == null || keys.isEmpty()) return -1;
        int i = current == null ? -1 : keys.indexOf(current);
        if (i < 0) return 0;
        int n = keys.size();
        return forward ? (i + 1) % n : (i - 1 + n) % n;
    }

    /** 1.0.5 (punto 1c): stazione riconosciuta da sid (DAB) o frequenza (FM/AM), mai dal nome RDS che cambia; null = non sintonizzabile. */
    public static String stationId(boolean dab, int khz, long sid) {
        if (dab) return sid > 0 ? "dab:" + sid : null;
        return khz > 0 ? "fm:" + khz : null;
    }

    /**
     * 1.0.5 (punto 1c): preferita a cui passare davvero, con le regole di {@link #nextFavorite}. -1 = nessuna (l'unica
     * preferita è già in onda, o nessuna è sintonizzabile): la freccia scorre l'elenco delle stazioni.
     */
    public static int favoriteToTune(List<String> ids, String current, boolean forward) {
        int i = nextFavorite(ids, current, forward);
        for (int k = 0; i >= 0 && k < ids.size(); k++) {
            String id = ids.get(i);
            if (id != null && !id.equals(current)) return i;
            i = forward ? (i + 1) % ids.size() : (i - 1 + ids.size()) % ids.size();
        }
        return -1;
    }

    /** 1.0.5: «2 → 3 di 5» per il log, senza nomi. */
    public static String favoriteText(int from, int to, int n) {
        return (from < 0 ? "non preferita" : String.valueOf(from + 1)) + " → " + (to + 1) + " di " + n;
    }

    /** 1.0.5: attesa prima di scrivere ✗: 4 s con la radio (il DAB può essere lento), 1,5 s con le altre sorgenti. */
    public static long checkMs(boolean radio) {
        return radio ? 4000 : 1500;
    }

    /** Testo dell'instradamento per media.tastiVolante (mai «—»). */
    public static String routeText(int r, long carMs, String what) {
        switch (r) {
            case R_CAR: return "auto (da sola in " + carMs + " ms)";
            case R_RADIO_FAV: return "launcher → radio (preferite)" + (what == null || what.isEmpty() ? "" : " " + what);
            case R_RADIO_LIST: return "launcher → radio (elenco stazioni)";
            case R_MG4RADIO: return "launcher → MG4 Radio" + (what == null || what.isEmpty() ? "" : " (" + what + ")");
            case R_SOURCE: return "launcher → " + (what == null || what.isEmpty() ? "sorgente in onda" : what);
            default: return "nessuno";
        }
    }
}
