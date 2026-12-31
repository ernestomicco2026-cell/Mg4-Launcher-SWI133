// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.ContentObserver;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 1.0.3 (punto 3): collegamento con MG4 Radio, contratto versione 1 (MG4 Radio 0.1.9). Quando MG4 Radio è installata
 * con il meta-data mg4.radio_collegamento ≥ 1 e il permesso c'è, il launcher prende da lei stazione, nome già pulito,
 * testo RDS/DLS, preferite e loghi, e le manda i comandi della radio. Senza MG4 Radio, o se il provider non risponde
 * entro 5 s, il launcher fa da solo come prima (e riprova al prossimo cambio di sorgente).
 *
 * Letture: ContentObserver su /stato e /preferite. Scelta di Ernesto (28/12): in più una rilettura ogni 30 s, ma solo
 * mentre la home o la barra mostrano la radio; con un'altra app davanti o la home non visibile, nessuna lettura.
 * Tutte le letture in un thread a parte, mai dal thread principale.
 */
public final class RadioLink {
    public static final String PKG = "com.mg4.radio";
    public static final String META = "mg4.radio_collegamento";
    public static final String PERM = "com.mg4.radio.permission.COLLEGAMENTO";
    public static final String AUTH = "com.mg4.radio.collegamento";
    public static final Uri STATO = Uri.parse("content://" + AUTH + "/stato");
    public static final Uri PREFERITE = Uri.parse("content://" + AUTH + "/preferite");
    public static final String ACTION_CMD = "com.mg4.radio.action.COMANDO";
    public static final String ACTION_ESITO = "com.mg4.radio.action.ESITO";
    public static final String RECEIVER = "com.mg4.radio.Comandi";
    public static final long TIMEOUT_MS = 5000, KEEPALIVE_MS = 30_000;

    /** Stato letto da /stato. */
    public static final class Snap {
        public String banda = "", nome = "", testo = "", logo = "", genere = "";
        public int frequenza, pty;
        public long sid;
        public int eid, indice, canale;
        public boolean playing, preferita, pronta;
        public long at;
        public Bitmap logoBmp;
    }

    /** Preferita letta da /preferite. */
    public static final class Fav {
        public int posizione, frequenza, eid, indice, canale;
        public long sid;
        public String nome = "", banda = "", logo = "";
        public Bitmap logoBmp;
    }

    private static Context app;
    private static Handler bg;
    private static final ExecutorService READER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "mg4-radiolink-lettura");
        t.setDaemon(true);
        return t;
    });
    private static volatile boolean present, permission, failed;
    private static volatile int version;
    private static volatile Snap snap;
    private static volatile List<Fav> favs = new ArrayList<>();
    private static volatile String failWhy = "";
    private static volatile boolean shown;
    private static volatile long firstReadAt, lastCmdAt;
    private static volatile String lastCmd = "", lastEsito = "";
    private static volatile Runnable onChange;
    private static final Map<String, Bitmap> LOGOS = new HashMap<>();
    private static boolean observing;
    private static final Runnable KEEPALIVE = new Runnable() {
        @Override
        public void run() {
            if (!shown || !active()) return;
            readAll("rilettura ogni 30 s (radio a schermo)");
            if (bg != null) bg.postDelayed(this, KEEPALIVE_MS);
        }
    };

    private RadioLink() {}

    /** Avvio (MediaClient): controlla se c'è MG4 Radio e, se sì, registra gli osservatori. */
    public static synchronized void start(Context c, Runnable changed) {
        app = c.getApplicationContext();
        onChange = changed;
        if (bg == null) {
            HandlerThread t = new HandlerThread("mg4-radiolink");
            t.start();
            bg = new Handler(t.getLooper());
        }
        bg.post(() -> check("avvio"));
    }

    /** Senza Android: versione del contratto dal meta-data (Android salva «1» come numero; si accetta anche il testo). */
    public static int versionOf(Object meta) {
        if (meta instanceof Integer) return (Integer) meta;
        if (meta instanceof Boolean) return ((Boolean) meta) ? 1 : 0;
        if (meta != null) {
            try {
                return Integer.parseInt(String.valueOf(meta).trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return 0;
    }

    private static void check(String why) {
        Context c = app;
        if (c == null) return;
        int v = 0;
        try {
            ApplicationInfo ai = c.getPackageManager().getApplicationInfo(PKG, PackageManager.GET_META_DATA);
            v = ai.metaData == null ? 0 : versionOf(ai.metaData.get(META));
        } catch (PackageManager.NameNotFoundException e) {
            v = -1;
        } catch (Throwable e) {
            v = 0;
        }
        version = Math.max(0, v);
        present = v >= 1;
        permission = c.checkSelfPermission(PERM) == PackageManager.PERMISSION_GRANTED;
        if (!present || !permission) {
            failed = false;
            String m = v < 0 ? "MG4 Radio non installata" : v == 0 ? "MG4 Radio senza collegamento (versione prima della 0.1.9)"
                    : "permesso del collegamento non concesso";
            Diag.put("radio.fonte", "launcher (" + m + ")");
            verifica();
            return;
        }
        observe(c);
        readAll(why);
    }

    private static void observe(Context c) {
        if (observing) return;
        try {
            ContentObserver o = new ContentObserver(bg) {
                @Override
                public void onChange(boolean self, Uri uri) {
                    readAll("avviso di MG4 Radio");
                }
            };
            c.getContentResolver().registerContentObserver(STATO, false, o);
            c.getContentResolver().registerContentObserver(PREFERITE, false, o);
            IntentFilter f = new IntentFilter(ACTION_ESITO);
            c.registerReceiver(new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent i) {
                    lastEsito = i.getStringExtra("cmd") + " → " + i.getStringExtra("esito")
                            + (i.getStringExtra("motivo") == null ? "" : " (" + i.getStringExtra("motivo") + ")");
                    Diag.put("collegamento.radio", "esito " + lastEsito);
                    verifica();
                }
            }, f, PERM, bg);
            observing = true;
        } catch (Throwable e) {
            Diag.error("collegamento.radio", "osservatore: " + e);
        }
    }

    /** Collegamento in uso (MG4 Radio presente, permesso, provider che risponde). */
    public static boolean active() {
        return present && permission && !failed;
    }

    /** Ultimo stato di MG4 Radio, se il collegamento è attivo e la radio risponde. */
    public static Snap snap() {
        Snap s = snap;
        return active() && s != null && s.pronta ? s : null;
    }

    public static List<Fav> favorites() {
        return active() ? favs : new ArrayList<>();
    }

    /** Cambio di sorgente (MediaClient): dopo un errore si riprova. */
    public static void sourceChanged() {
        if (bg == null || !failed) return;
        bg.post(() -> {
            failed = false;
            check("nuovo tentativo dopo un cambio di sorgente");
        });
    }

    /**
     * Home o barra mostrano la radio (true) oppure no: solo allora la rilettura ogni 30 s (scelta di Ernesto del 28/12).
     */
    /** Chiamato dalla schermata (thread principale): la lettura avviene sul thread di RadioLink, mai qui. */
    public static void setShown(boolean on) {
        Handler h = bg;
        if (shown == on || h == null) return;
        shown = on;
        h.removeCallbacks(KEEPALIVE);
        if (on) h.post(() -> {
            if (!shown || !active()) return;
            readAll("radio a schermo");
            h.postDelayed(KEEPALIVE, KEEPALIVE_MS);
        });
    }

    public static boolean shown() {
        return shown;
    }

    private static void readAll(String why) {
        Context c = app;
        if (c == null || !present || !permission) return;
        Future<Object[]> f = READER.submit(() -> new Object[]{readStato(c), readFavs(c)});
        Object[] r;
        try {
            r = f.get(TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (Throwable e) {
            f.cancel(true);
            failed = true;
            failWhy = e instanceof java.util.concurrent.TimeoutException ? "il provider non risponde da 5 s" : "errore " + e.getClass().getSimpleName();
            Diag.put("radio.fonte", "launcher (" + failWhy + "; riprovo al prossimo cambio di sorgente)");
            verifica();
            fire();
            return;
        }
        Snap s = (Snap) r[0];
        @SuppressWarnings("unchecked") List<Fav> fl = (List<Fav>) r[1];
        if (s == null) {
            failed = true;
            failWhy = "/stato vuoto";
            Diag.put("radio.fonte", "launcher (" + failWhy + ")");
            verifica();
            fire();
            return;
        }
        boolean first = firstReadAt == 0;
        if (first) firstReadAt = System.currentTimeMillis();
        snap = s;
        favs = fl;
        Diag.put("radio.fonte", "MG4 Radio (contratto " + version + ")");
        if (first) Diag.put("collegamento.radio", "prima lettura · " + why + " · " + (s.pronta ? "radio pronta" : "radio non pronta")
                + " · preferite " + fl.size());
        verifica();
        fire();
    }

    private static void fire() {
        Runnable r = onChange;
        if (r != null) r.run();
    }

    private static Snap readStato(Context c) {
        try (Cursor k = c.getContentResolver().query(STATO, null, null, null, null)) {
            if (k == null || !k.moveToFirst()) return null;
            Snap s = new Snap();
            s.banda = str(k, "banda");
            s.frequenza = num(k, "frequenza");
            s.sid = lng(k, "sid");
            s.eid = num(k, "eid");
            s.indice = num(k, "indice");
            s.canale = num(k, "canale");
            s.nome = str(k, "nome");
            s.testo = str(k, "testo");
            s.playing = num(k, "in_riproduzione") == 1;
            s.preferita = num(k, "preferita") == 1;
            s.logo = str(k, "logo");
            s.genere = str(k, "genere");
            s.pty = num(k, "pty");
            s.pronta = num(k, "pronta") == 1;
            s.at = SystemClock.elapsedRealtime();
            s.logoBmp = logo(c, s.logo);
            return s;
        }
    }

    private static List<Fav> readFavs(Context c) {
        List<Fav> out = new ArrayList<>();
        try (Cursor k = c.getContentResolver().query(PREFERITE, null, null, null, null)) {
            if (k == null) return out;
            while (k.moveToNext() && out.size() < 200) {
                Fav f = new Fav();
                f.posizione = num(k, "posizione");
                f.nome = str(k, "nome");
                f.banda = str(k, "banda");
                f.frequenza = num(k, "frequenza");
                f.sid = lng(k, "sid");
                f.eid = num(k, "eid");
                f.indice = num(k, "indice");
                f.canale = num(k, "canale");
                f.logo = str(k, "logo");
                f.logoBmp = logo(c, f.logo);
                out.add(f);
            }
        }
        return out;
    }

    /** Logo dal provider (uri della colonna logo). Prima dello sblocco il provider non li dà: nessun logo, mai un altro. */
    private static Bitmap logo(Context c, String uri) {
        if (uri == null || uri.isEmpty()) return null;
        synchronized (LOGOS) {
            if (LOGOS.containsKey(uri)) return LOGOS.get(uri);
        }
        Bitmap b = null;
        try (InputStream in = c.getContentResolver().openInputStream(Uri.parse(uri))) {
            if (in != null) b = BitmapFactory.decodeStream(in);
        } catch (Throwable ignored) {
        }
        if (b != null) synchronized (LOGOS) {
            if (LOGOS.size() > 120) LOGOS.clear();
            LOGOS.put(uri, b);
        }
        return b;
    }

    /** «Aggiorna» dei loghi: anche quelli presi da MG4 Radio si rileggono. */
    public static void clearLogos() {
        synchronized (LOGOS) {
            LOGOS.clear();
        }
    }

    /**
     * Manda un comando a MG4 Radio (broadcast esplicito, anche se l'app è ferma). true se inviato. Comandi del contratto:
     * play, pausa, avanti, indietro, cerca_su, cerca_giu, preferita_succ, preferita_prec, sintonizza.
     */
    public static boolean command(String cmd, String why) {
        return command(cmd, null, 0, 0, why);
    }

    public static boolean command(String cmd, String banda, int khz, long sid, String why) {
        Context c = app;
        if (c == null || !active()) return false;
        try {
            Intent i = new Intent(ACTION_CMD);
            i.setComponent(new ComponentName(PKG, RECEIVER));
            i.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
            i.putExtra("cmd", cmd);
            if (banda != null) i.putExtra("banda", banda);
            if (khz > 0) i.putExtra("frequenza", khz);
            if (sid > 0) i.putExtra("sid", sid);
            i.putExtra("rispondi_a", c.getPackageName());
            i.putExtra("id", why == null ? "" : why);
            c.sendBroadcast(i, PERM);
            lastCmd = cmd + " (" + why + ")";
            lastCmdAt = System.currentTimeMillis();
            Diag.put("collegamento.radio", "comando " + lastCmd);
            verifica();
            return true;
        } catch (Throwable e) {
            Diag.error("collegamento.radio", "comando " + cmd + ": " + e);
            return false;
        }
    }

    private static void verifica() {
        String v;
        if (version <= 0 && !present) v = "· MG4 Radio assente o senza collegamento: il launcher fa da solo";
        else if (!permission) v = "✗ MG4 Radio " + version + " presente ma il permesso del collegamento non è concesso";
        else if (failed) v = "✗ collegamento interrotto (" + failWhy + "): il launcher fa da solo";
        else {
            Snap s = snap;
            v = "✓ fonte MG4 Radio (contratto " + version + ") · " + (s == null ? "nessuna lettura" : (s.pronta ? "radio pronta" : "radio non pronta")
                    + " · " + (s.banda.isEmpty() ? "nessuna stazione" : s.banda + (s.nome.isEmpty() ? "" : " «" + s.nome + "»"))
                    + " · logo " + (s.logo.isEmpty() ? "no" : s.logoBmp != null ? "sì" : "non ancora")) + " · preferite " + favs.size()
                    + " · rilettura " + (shown ? "ogni 30 s (radio a schermo)" : "ferma (radio non a schermo)")
                    + (lastCmd.isEmpty() ? "" : " · ultimo comando " + lastCmd) + (lastEsito.isEmpty() ? "" : " · esito " + lastEsito);
        }
        Diag.put("verifica.collegamentoRadio", v);
    }

    private static int num(Cursor k, String col) {
        int i = k.getColumnIndex(col);
        return i < 0 || k.isNull(i) ? 0 : k.getInt(i);
    }

    private static long lng(Cursor k, String col) {
        int i = k.getColumnIndex(col);
        return i < 0 || k.isNull(i) ? 0 : k.getLong(i);
    }

    private static String str(Cursor k, String col) {
        int i = k.getColumnIndex(col);
        String s = i < 0 || k.isNull(i) ? null : k.getString(i);
        return s == null ? "" : s;
    }

    /** Solo per le prove. */
    static void testState(boolean pres, boolean perm, boolean fail) {
        present = pres;
        permission = perm;
        failed = fail;
    }

}
