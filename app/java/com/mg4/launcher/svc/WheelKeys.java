// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

/**
 * 1.0.3: tasti al volante. Sulla SWI68 SystemUI li manda come broadcast com.android.systemui.ACTION_HARD_KEY_EVENT con
 * gli extra KEY_CODE (1 volume +, 2 volume −, 3 muto, 4 indietro, 5 avanti: codici SAIC, non KeyEvent), DOWN e
 * LONG_PRESS.
 *
 * 1.0.3 (punto 1), 1.0.4: la levetta destra (avviso SAIC 300 avanti, 299 indietro, 301 pressione, o tasti
 * multimediali; 297 e 298 sono volume + e volume −, mai della levetta: vedi la tabella in LeverRoute) va a
 * MediaClient con la regola di LeverRoute: se entro 500 ms l'auto non ha cambiato niente da sola, il comando lo esegue
 * il launcher. Un solo comando per pressione, al rilascio (pressione lunga = un solo salto). I tasti di SystemUI non
 * comandano niente: sulla SWI133 lo stesso tasto arriva anche da lì, con un altro codice.
 */
public final class WheelKeys {
    public static final String ACTION = "com.android.systemui.ACTION_HARD_KEY_EVENT";
    /**
     * SWI133: il servizio media (mediaservice_my24_P, HardKeyManager) riceve i tasti come broadcast
     * com.saic.keyevent.hardkey.report con extra android.intent.extra.hardkey.keycode / .down / .longpress
     * (stessi codici 1..5). Si ascoltano entrambi.
     */
    public static final String ACTION_SWI133 = "com.saic.keyevent.hardkey.report";

    /**
     * 0.5.6 (come SWI69 0.6.6): codici che non possono mai essere AVANTI o INDIETRO. Sono tasti di sistema e di
     * navigazione, o codici che Android usa già per altro. Valgono per com.saic.keyevent.hardkey.report, che porta i
     * codici di Android: nei log SWI133 (11-12/2026) il 3 arriva subito prima del ritorno nella home il 20% delle volte,
     * gli altri codici quasi mai, quindi qui il 3 è Home (fino alla 0.5.5 il log lo chiamava «muto», codice SAIC). Il
     * launcher SWI133 non fa niente con nessun tasto; questo filtro tiene fuori i tasti di sistema anche dalla prova
     * del Controllo funzioni.
     */
    private static final android.util.SparseArray<String> EXCLUDED = new android.util.SparseArray<>();

    static {
        EXCLUDED.put(3, "Home");                 // KEYCODE_HOME
        EXCLUDED.put(4, "Indietro");             // KEYCODE_BACK
        EXCLUDED.put(5, "Chiamata");             // KEYCODE_CALL
        EXCLUDED.put(6, "Riaggancia");           // KEYCODE_ENDCALL
        EXCLUDED.put(24, "Volume +");            // KEYCODE_VOLUME_UP
        EXCLUDED.put(25, "Volume −");            // KEYCODE_VOLUME_DOWN
        EXCLUDED.put(26, "Accensione");          // KEYCODE_POWER
        EXCLUDED.put(82, "Menu");                // KEYCODE_MENU
        EXCLUDED.put(84, "Cerca");               // KEYCODE_SEARCH
        EXCLUDED.put(85, "Play/pausa");          // KEYCODE_MEDIA_PLAY_PAUSE
        EXCLUDED.put(86, "Stop");                // KEYCODE_MEDIA_STOP
        EXCLUDED.put(91, "Microfono muto");      // KEYCODE_MUTE
        EXCLUDED.put(126, "Play");               // KEYCODE_MEDIA_PLAY
        EXCLUDED.put(127, "Pausa");              // KEYCODE_MEDIA_PAUSE
        EXCLUDED.put(164, "Muto");               // KEYCODE_VOLUME_MUTE
        EXCLUDED.put(187, "App recenti");        // KEYCODE_APP_SWITCH
        EXCLUDED.put(219, "Assistente");         // KEYCODE_ASSIST
        EXCLUDED.put(220, "Luminosità −");       // KEYCODE_BRIGHTNESS_DOWN
        EXCLUDED.put(221, "Luminosità +");       // KEYCODE_BRIGHTNESS_UP
        EXCLUDED.put(223, "Spegni schermo");     // KEYCODE_SLEEP
        EXCLUDED.put(224, "Accendi schermo");    // KEYCODE_WAKEUP
        // 1.0.4 (punto 1b): la rotella del volume dall'avviso SAIC non si può mai prendere per avanti/indietro
        EXCLUDED.put(LeverRoute.SAIC_VOL_UP, "Volume + (rotella)");
        EXCLUDED.put(LeverRoute.SAIC_VOL_DOWN, "Volume − (rotella)");
        EXCLUDED.put(231, "Assistente vocale");  // KEYCODE_VOICE_ASSIST
    }

    /** 0.5.6: nome del tasto escluso (Home, Indietro, …) oppure null se il codice può essere avanti/indietro. */
    public static String excluded(int code) {
        return code < 0 ? null : EXCLUDED.get(code);
    }

    /**
     * 0.5.6: true se il tasto può arrivare alla prova come avanti/indietro. Da hardkey.report (codici di Android) i
     * tasti di sistema mai; dal broadcast di SystemUI (codici SAIC 1..5, dove 4/5 sono indietro/avanti) come prima.
     */
    static boolean mayBeSkip(boolean fromReport, int code) {
        return code >= 0 && !(fromReport && excluded(code) != null);
    }

    public interface Listener {
        void onKey(int code, boolean down, boolean longPress);
    }

    /** 1.0.3: chi esegue la levetta (MediaClient). */
    public interface Lever {
        void onLever(int action, int code, boolean longPress);
    }

    private static volatile Lever lever;
    /** Tasto premuto (DOWN) in attesa del rilascio, e se nel frattempo è arrivata una pressione lunga. */
    private static int pressedCode = -1;
    private static boolean pressedLong;

    public static void setLever(Lever l) {
        lever = l;
    }

    /**
     * Senza Android: azione da eseguire per questo evento, una sola per pressione. Il comando parte al rilascio; una
     * pressione lunga (anche ripetuta) dà comunque un solo comando. state = {codice premuto, lunga 0/1}.
     */
    static int onEvent(int[] state, boolean fromReport, int code, boolean down, boolean lp) {
        int a = LeverRoute.action(fromReport, code);
        if (a == LeverRoute.NONE) return LeverRoute.NONE;
        if (LeverRoute.volume(fromReport, code)) return LeverRoute.NONE;   // 1.0.4: mai, anche se la tabella cambiasse
        if (down) {
            if (state[0] != code) {
                state[0] = code;
                state[1] = lp ? 1 : 0;
            } else if (lp) state[1] = 1;
            return LeverRoute.NONE;
        }
        // rilascio: comando anche se il DOWN non si è visto (alcuni firmware mandano solo il rilascio)
        state[0] = -1;
        return a;
    }

    private static final int[] PRESS = {-1, 0};
    /** 1.0.4: ultimo codice di SystemUI e quando; inizio della pressione della levetta; rotella del volume ignorata. */
    private static volatile int lastSysCode = -1;
    private static volatile long lastSysAt, downAt;
    private static volatile int volumeIgnored, volumeCommands;

    /** 1.0.4 (punto 1d): SystemUI ha mandato per questo gesto un codice diverso da 4/5? (-1 = nessun codice). */
    public static int sysCodeFor(int action, long checkAt) {
        long d = downAt;
        int c = lastSysCode;
        return LeverRoute.sysConflict(action, c, lastSysAt, d == 0 ? checkAt - 2 * LeverRoute.WAIT_MS : d, checkAt) ? c : -1;
    }

    public static int volumeIgnored() {
        return volumeIgnored;
    }

    /** Comandi della levetta partiti da un 297/298: deve restare sempre 0 (✗ in verifica.levetta). */
    public static int volumeCommands() {
        return volumeCommands;
    }

    private static boolean registered;
    private static volatile Listener probe;
    private static int count;
    private static final java.util.TreeMap<Integer, Integer> perCode = new java.util.TreeMap<>();

    private WheelKeys() {}

    public static synchronized void start(Context c) {
        if (registered) return;
        // 1.0.3 (punto 1): la levetta la esegue il launcher quando l'auto non risponde da sola; con la radio passa già tra le
        // preferite se ci sono (altrimenti l'elenco stazioni): l'opzione «solo preferite» non serve
        Diag.put("verifica.levettaPreferite", "nessuna opzione: con la radio la levetta passa tra le preferite se ci sono, altrimenti l'elenco stazioni (regola della 1.0.3)");
        // 1.0.4 (punto 1b): la SWI133 non salva codici imparati (la prova del Controllo funzioni li guarda soltanto)
        Diag.put("verifica.levetta", "· nessun tasto della levetta finora · volume ignorati 0 · codici in uso: avanti 300, indietro 299, pressione 301"
                + " · codici imparati: nessuno salvato su questa variante");
        try {
            c.getApplicationContext().registerReceiver(new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent i) {
                    boolean saic = ACTION_SWI133.equals(i.getAction());
                    int code = saic ? i.getIntExtra("android.intent.extra.hardkey.keycode", -1) : i.getIntExtra("KEY_CODE", -1);
                    boolean down = saic ? i.getBooleanExtra("android.intent.extra.hardkey.down", false) : i.getBooleanExtra("DOWN", false);
                    boolean lp = saic ? i.getBooleanExtra("android.intent.extra.hardkey.longpress", false) : i.getBooleanExtra("LONG_PRESS", false);
                    note(code, down, lp, saic);
                    long now = android.os.SystemClock.uptimeMillis();
                    if (!saic && code >= 0) {
                        lastSysCode = code;   // 1.0.4 (punto 1d): codice di SystemUI dello stesso gesto
                        lastSysAt = now;
                    }
                    if (LeverRoute.volume(saic, code) && !down) volumeIgnored++;
                    int act;
                    synchronized (PRESS) {
                        if (saic && down && PRESS[0] != code) downAt = now;
                        act = onEvent(PRESS, saic, code, down, lp);
                        if (act != LeverRoute.NONE) {
                            pressedLong = lp || PRESS[1] == 1;
                            PRESS[1] = 0;
                        }
                    }
                    Lever lv = lever;
                    if (act != LeverRoute.NONE && LeverRoute.volume(saic, code)) volumeCommands++;
                    if (act != LeverRoute.NONE && lv != null) lv.onLever(act, code, pressedLong);
                    Listener l = probe;
                    if (l == null) return;
                    // 0.5.6: filtro all'ingresso: un tasto di sistema (Home, Indietro, Menu, volume, chiamata…) non arriva
                    // mai alla prova come avanti/indietro
                    if (!mayBeSkip(saic, code)) {
                        if (!down) Diag.put("tasti.volante", "prova dei tasti: rifiutato " + code + " (" + excluded(code)
                                + "): tasto di sistema, si aspetta AVANTI o INDIETRO");
                        return;
                    }
                    l.onKey(code, down, lp);
                }
            }, filter());
            registered = true;
            Diag.put("media.tastiVolante", "in ascolto (" + ACTION_SWI133 + ", " + ACTION + ") · nessun tasto visto finora");
        } catch (Throwable e) {
            Diag.error("media.tastiVolante", e.toString());
        }
    }

    private static IntentFilter filter() {
        IntentFilter f = new IntentFilter(ACTION_SWI133);
        f.addAction(ACTION);
        return f;
    }

    /** Prova del Controllo funzioni: riceve i tasti finché non si rimette null. */
    public static void setProbe(Listener l) {
        probe = l;
    }

    public static String name(int code) {
        switch (code) {
            case 1: return "volume +";
            case 2: return "volume −";
            case 3: return "muto";
            case 4: return "indietro";
            case 5: return "avanti";
            case LeverRoute.SAIC_VOL_UP: return "volume +";
            case LeverRoute.SAIC_VOL_DOWN: return "volume −";
            case LeverRoute.SAIC_PREV: return "levetta indietro";
            case LeverRoute.SAIC_NEXT: return "levetta avanti";
            case LeverRoute.SAIC_PRESS: return "levetta pressione";
            default: return "codice " + code;
        }
    }

    /** 0.5.6: nome giusto per la fonte: da hardkey.report i codici di Android (3 = Home), da SystemUI quelli SAIC. */
    static String name(int code, boolean fromReport) {
        String sys = fromReport ? excluded(code) : null;
        return sys != null ? sys + " (tasto di sistema)" : name(code);
    }

    /** 1.0.2 (aggiunta E): codici già scritti in tasti.volante oggi (una riga per codice al giorno). */
    private static final java.util.HashMap<Integer, Long> loggedDay = new java.util.HashMap<>();

    /** Senza Android: va scritta la riga di oggi per questo codice? day = giorni dall'epoca. */
    static boolean logToday(java.util.Map<Integer, Long> seen, int key, long day) {
        Long d = seen.get(key);
        if (d != null && d == day) return false;
        seen.put(key, day);
        return true;
    }

    private static synchronized void note(int code, boolean down, boolean lp, boolean fromReport) {
        Studio.key(code);   // 0.5.7 (SWI68 1.3.7)
        int k0 = fromReport ? code : -code - 1000;
        if (down && LeverRoute.action(fromReport, code) == LeverRoute.NONE && logToday(loggedDay, k0, System.currentTimeMillis() / 86_400_000L)) {
            // tasti che il launcher non usa (volume, Home, SystemUI…): una riga per codice al giorno, lasciati all'auto
            Diag.put("tasti.volante", "codice " + code + " (" + name(code, fromReport) + ", da " + (fromReport ? "hardkey.report" : "SystemUI")
                    + ") non gestito dal launcher · lasciato all'auto · sorgente " + MediaClient.currentSourceName());
        }
        HvacAutoClose.userOpened("tasto al volante " + code);   // 0.5.8 (SWI68 1.3.8): un tasto subito prima = apertura voluta
        count++;
        // 0.5.6: codici di hardkey.report con la chiave positiva, quelli di SystemUI negativa (stesso numero, altro significato)
        int key = fromReport ? code : -code - 1000;
        Integer n = perCode.get(key);
        perCode.put(key, n == null ? 1 : n + 1);
        StringBuilder sb = new StringBuilder();
        for (java.util.Map.Entry<Integer, Integer> e : perCode.entrySet()) {
            int k = e.getKey();
            boolean rep = k > -1000;
            int c = rep ? k : -k - 1000;
            sb.append(sb.length() == 0 ? "" : ", ").append(c).append(" ").append(name(c, rep)).append(rep ? "" : " [SystemUI]").append(" ×").append(e.getValue());
        }
        Diag.put("media.tastiVolante", "ultimo KEY_CODE " + code + " (" + name(code, fromReport) + ", da " + (fromReport ? "hardkey.report" : "SystemUI")
                + ") DOWN " + down + " LONG_PRESS " + lp
                + " · sorgente " + MediaClient.currentSourceName() + " · visti " + count + " eventi: " + sb
                + " · instradamento " + (lastRoute.isEmpty() ? "nessun tasto della levetta finora" : lastRoute));
    }

    private static volatile String lastRoute = "";

    /** 1.0.3: instradamento dell'ultimo tasto della levetta (scritto da MediaClient dopo l'attesa), mai «—». */
    public static synchronized void noteRoute(int code, String action, String route, String source) {
        lastRoute = action + " → " + route;
        Diag.put("media.tastiVolante", "ultimo tasto " + code + " (" + name(code) + ", avviso SAIC) · " + action + " · sorgente " + source
                + " · instradamento " + route);
    }
}
