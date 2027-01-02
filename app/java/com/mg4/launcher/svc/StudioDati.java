// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Binder;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.SystemClock;
import android.os.UserManager;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 1.0.5: studio dei dati 4G, SOLO LETTURA e solo nei log. Chi usa il launcher non vede niente.
 * <ol>
 * <li>studio.dati4g.traffico: GB totali, usati e rimasti, chiesti al servizio dell'auto com.saicvehicleservice (expand 2),
 * una volta al giorno al massimo, in P. Ci si collega solo se il servizio è già in funzione: il launcher non lo avvia.</li>
 * <li>studio.dati4g: dati accesi, segnale e rete dalla T-Box (IVehicleTboxService), ogni 5 minuti con la home davanti.</li>
 * <li>studio.dati4g.operatore: paese e rete dell'antenna. È la rete a cui è agganciata la T-Box: con una SIM estera può
 * essere diversa dal gestore della SIM. I campi che dicono dove si trova l'auto si scorrono e si buttano.</li>
 * <li>studio.dati4g.schermo: MB passati dallo schermo per interfaccia. iSmart e le chiamate di emergenza passano dalla
 * T-Box e da qui non si vedono; sull'interfaccia della T-Box può passare anche traffico interno che non consuma la SIM.</li>
 * </ol>
 * Ogni chiamata ai servizi passa da {@link #chiama}, che lascia passare solo le letture di {@link DatiLogic#permesso}.
 * Parte solo con l'utente sbloccato, da Studies103.
 */
final class StudioDati {
    static final long GIRO_MS = 5 * 60_000L, PRIMO_MS = 3 * 60_000L + 10_000, RISPOSTA_MS = 30_000;
    private static final String PREFS = "mg4studiodati";
    private static final String TBOX_PKG = "com.saicmotor.service.vehicle", TBOX_ACTION = "com.saicmotor.service.vehicle.TboxService";
    private static final String VEI_PKG = "com.saicvehicleservice", VEI_CLS = "com.saicvehicleservice.service.VehicleService",
            VEI_ACTION = "com.saic.vehicle.VehicleService";

    private static volatile int vietati;

    private final Context c;
    private final Handler h;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final SharedPreferences sp;
    private final long partito = SystemClock.elapsedRealtime();
    private ContatoriRete rete;
    private int tboxFalliti;
    private boolean tboxLetta, operatoreLetto;
    private String tboxUltima = "", trafficoUltimo = "";

    private StudioDati(Context c, Handler h) {
        this.c = c;
        this.h = h;
        sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static StudioDati start(Context app) {
        UserManager um = (UserManager) app.getSystemService(Context.USER_SERVICE);
        if (um != null && !um.isUserUnlocked()) return null;
        HandlerThread t = new HandlerThread("mg4-studio-dati");
        t.start();
        StudioDati s = new StudioDati(app, new Handler(t.getLooper()));
        s.h.post(s::verifica);
        s.main.postDelayed(s.giro, PRIMO_MS);
        // schermo spento = di solito fine del viaggio: ultima lettura dei contatori
        app.registerReceiver(new BroadcastReceiver() {
            @Override
            public void onReceive(Context x, Intent i) {
                s.h.post(s::schermo);
            }
        }, new IntentFilter(Intent.ACTION_SCREEN_OFF));
        return s;
    }

    /** Un giro ogni 5 minuti: le condizioni si guardano sul thread principale, le letture sul thread dello studio. */
    private final Runnable giro = new Runnable() {
        @Override
        public void run() {
            boolean home = com.mg4.launcher.MainActivity.launcherInFront();
            h.post(() -> {
                passo(StudioDati.this::schermo);
                if (home) passo(StudioDati.this::tbox);
                passo(StudioDati.this::traffico);
                verifica();
            });
            main.postDelayed(this, GIRO_MS);
        }
    };

    private static void passo(Runnable r) {
        try {
            r.run();
        } catch (Throwable e) {
            Diag.put("studio.dati4g.errore", e.getClass().getSimpleName());   // mai il messaggio: può contenere dati del servizio
        }
    }

    private void verifica() {
        Diag.put("verifica.studioDati", DatiLogic.verifica(tentativiDiOggi(), Riservato.ultimi(), vietati));
    }

    // ---- chiamate -------------------------------------------------------------------------------------------------

    /** Unica porta verso i servizi: solo letture permesse, solo se il descrittore del binder è quello giusto. */
    static <T> T chiama(IBinder b, String servizio, int codice, Rpc.Args args, Rpc.Reader<T> lettore) throws Exception {
        if (!DatiLogic.permesso(servizio, codice)) {
            vietati++;
            throw new SecurityException("lettura non permessa");
        }
        if (!servizio.equals(b.getInterfaceDescriptor())) throw new IllegalStateException("descrittore diverso");
        return Rpc.call(b, servizio, codice, args, lettore);
    }

    /** Collegamento a un servizio dell'auto: binder, oppure a che passo si è fermato. */
    private static final class Filo implements ServiceConnection {
        final CountDownLatch pronto = new CountDownLatch(1);
        volatile IBinder b;
        String fermo = "";

        @Override
        public void onServiceConnected(ComponentName n, IBinder x) {
            b = x;
            pronto.countDown();
        }

        @Override
        public void onServiceDisconnected(ComponentName n) {
            b = null;
        }

        @Override
        public void onNullBinding(ComponentName n) {
            fermo = "binder nullo";
            pronto.countDown();
        }
    }

    private Filo collega(Intent i, int flag, long attesa) {
        Filo f = new Filo();
        try {
            if (!c.bindService(i, f, flag)) f.fermo = "servizio assente";
            else if (!f.pronto.await(attesa, TimeUnit.MILLISECONDS)) f.fermo = "servizio trovato, nessun collegamento";
        } catch (SecurityException e) {
            f.fermo = "collegamento non permesso";
        } catch (InterruptedException e) {
            f.fermo = "interrotto";
        }
        return f;
    }

    private void lascia(Filo f) {
        try {
            c.unbindService(f);
        } catch (Exception ignored) {
            // mai collegato
        }
    }

    // ---- 1. GB dal server, chiesti al servizio dell'auto -----------------------------------------------------------

    private static String oggi() {
        long t = System.currentTimeMillis();
        return t < 1798761600000L ? null : new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(t));   // prima del 2027: orologio non a posto
    }

    private int tentativiDiOggi() {
        String g = oggi();
        return g != null && g.equals(sp.getString("tentativiGiorno", "")) ? sp.getInt("tentativi", 0) : 0;
    }

    private void esito(String s) {
        if (!s.equals(trafficoUltimo)) Diag.put("studio.dati4g.traffico", trafficoUltimo = s);
    }

    private boolean fermaInP() {
        return SafetyPause.parked() == 1 && !SafetyPause.reverse() && !AaConnect.inCall(c) && !RetroNet.cameraVisibleNow();
    }

    void traffico() {
        String g = oggi();
        if (g == null || SystemClock.elapsedRealtime() < 3 * 60_000L || SystemClock.elapsedRealtime() - partito < 3 * 60_000L) return;
        DatiLogic.Giorni giorni = new DatiLogic.Giorni(sp.getString("giorni", ""));
        boolean libero = giorni.libero(g);
        if (!libero) {
            if (!giorni.salva().equals(sp.getString("giorni", ""))) sp.edit().putString("giorni", giorni.salva()).apply();
            return;
        }
        if (!fermaInP()) return;
        if (!internet()) {
            esito("rete assente: nessuna richiesta");
            return;
        }
        // senza BIND_AUTO_CREATE: se il servizio non è già in funzione non lo si fa partire
        Filo f = collega(new Intent(VEI_ACTION).setComponent(new ComponentName(VEI_PKG, VEI_CLS)), 0, 3000);
        try {
            IBinder b = f.b;
            if (b == null) {
                esito("nessuna richiesta: " + ("servizio trovato, nessun collegamento".equals(f.fermo) ? "servizio non in funzione" : f.fermo));
                return;
            }
            if (!DatiLogic.VEICOLO.equals(b.getInterfaceDescriptor())) {
                esito("nessuna richiesta: descrittore diverso");
                return;
            }
            if (!fermaInP()) return;   // ripartita mentre ci si collegava
            // il giorno si salva PRIMA di chiamare: se il launcher riparte a metà non si richiede
            giorni.usa(g);
            if (!sp.edit().putString("giorni", giorni.salva()).commit()) return;
            Integer att = chiama(b, DatiLogic.VEICOLO, DatiLogic.V_ATTIVATA, Rpc.NONE, Parcel::readInt);
            if (att == null || att == 0) {
                esito("auto non attivata presso MG: si riprova domani");
                return;
            }
            sp.edit().putString("tentativiGiorno", g).putInt("tentativi", tentativiDiOggi() + 1).commit();
            chiedi(b, g);
        } catch (Exception e) {
            esito("non riuscita: " + e.getClass().getSimpleName());
        } finally {
            lascia(f);
        }
    }

    private void chiedi(IBinder b, String g) {
        Risposta r = new Risposta();
        Thread t = new Thread(() -> {
            try {
                chiama(b, DatiLogic.VEICOLO, DatiLogic.V_EXPAND, p -> {
                    p.writeInt(DatiLogic.EXPAND_TRAFFICO);
                    p.writeStrongBinder(r);
                }, null);
            } catch (Throwable e) {
                r.chiudi("non riuscita: " + e.getClass().getSimpleName());
            }
        }, "mg4-studio-traffico");
        t.setDaemon(true);
        t.start();
        try {
            r.arrivata.await(RISPOSTA_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException ignored) {
            // vale come nessuna risposta
        }
        r.chiudi("nessuna risposta in 30 secondi");
        if (r.tre == null) {
            esito(r.motivo + (r.errore ? " · " + DatiLogic.categoria(r.codice, internet()) : ""));
            return;
        }
        ContatoriRete k = contatori();
        String prima = sp.getString("usatoGiorno", "");
        esito(DatiLogic.traffico(r.codice, r.tre, r.avviso, prima.isEmpty() ? -1 : sp.getLong("usato", -1), giorniTra(prima, g),
                k.daAllora(sp.getString("schermoAllora", ""))));
        if (r.tre[1] >= 0) sp.edit().putString("usatoGiorno", g).putLong("usato", r.tre[1]).putString("schermoAllora", k.totali()).apply();
    }

    private static int giorniTra(String da, String a) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            return (int) Math.round((f.parse(a).getTime() - f.parse(da).getTime()) / 86_400_000.0);
        } catch (Exception e) {
            return 0;
        }
    }

    /** Riceve la risposta. Il testo resta solo il tempo di leggerne i numeri: non si salva e non si scrive. */
    static final class Risposta extends Binder {
        final CountDownLatch arrivata = new CountDownLatch(1);
        private boolean chiusa;
        String motivo = "";
        boolean errore;
        int codice, avviso;
        long[] tre;

        Risposta() {
            attachInterface(null, DatiLogic.RISPOSTA);
        }

        synchronized void chiudi(String perche) {
            if (chiusa) return;
            chiusa = true;
            motivo = perche;
            arrivata.countDown();
        }

        @Override
        protected boolean onTransact(int code, Parcel d, Parcel r, int flags) throws android.os.RemoteException {
            if (code < 1 || code > 3) return super.onTransact(code, d, r, flags);
            d.enforceInterface(DatiLogic.RISPOSTA);
            synchronized (this) {
                if (!chiusa) {   // in ritardo: si ignora
                    if (code == 1) leggi(d.readString());
                    else {
                        errore = true;
                        codice = code == 2 ? d.readInt() : 0;
                        // il messaggio originale non si legge nemmeno
                        chiudi(code == 2 ? "richiesta fallita, codice " + codice : "errore del servizio senza codice");
                    }
                }
            }
            if (r != null) r.writeNoException();
            return true;
        }

        private void leggi(String testo) {
            long[] n = {-1, -1, -1};
            try {
                if (testo == null || testo.isEmpty() || testo.length() > 20_000) {
                    chiudi(testo == null || testo.isEmpty() ? "risposta vuota" : "risposta troppo lunga, non letta");
                    return;
                }
                JSONObject o = new JSONObject(testo);
                codice = (int) DatiLogic.numero(o.opt("code"));
                JSONObject data = o.optJSONObject("data");
                if (data == null) {
                    chiudi("risposta senza dati, codice " + codice);
                    return;
                }
                n[0] = DatiLogic.numero(data.opt("totalTraffic"));
                n[1] = DatiLogic.numero(data.opt("usedTraffic"));
                n[2] = DatiLogic.numero(data.opt("remainingTraffic"));
                Object avv = data.opt("reminderMsg");
                avviso = avv instanceof String ? ((String) avv).length() : 0;
                tre = n;
                chiudi("");
            } catch (Throwable e) {
                chiudi("risposta non leggibile");
            }
        }
    }

    private boolean internet() {
        try {
            ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
            return nc != null && nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) && nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        } catch (Throwable e) {
            return false;
        }
    }

    // ---- 2. dati accesi, segnale, rete; 3. operatore ---------------------------------------------------------------

    void tbox() {
        if (!tboxLetta && tboxFalliti >= 2) return;   // un solo nuovo tentativo, 5 minuti dopo
        Filo f = collega(new Intent(TBOX_ACTION).setPackage(TBOX_PKG), Context.BIND_AUTO_CREATE, 8000);
        try {
            String fermo = f.fermo;
            IBinder tb = null;
            if (f.b != null) {
                if (!DatiLogic.HUB.equals(f.b.getInterfaceDescriptor())) fermo = "hub, descrittore diverso";
                else {
                    tb = chiama(f.b, DatiLogic.HUB, DatiLogic.HUB_SERVIZIO, p -> p.writeString("vehicleTbox"), Parcel::readStrongBinder);
                    if (tb == null) fermo = "hub collegato, binder nullo";
                    else if (!DatiLogic.TBOX.equals(tb.getInterfaceDescriptor())) {
                        fermo = "T-Box, descrittore diverso";
                        tb = null;
                    }
                }
            }
            if (tb == null) {
                tboxFalliti++;
                tboxRiga("fermo a: " + fermo + " · versione del servizio " + versione() + (tboxFalliti == 1 ? " · nuovo tentativo tra 5 minuti" : " · basta per questo avvio"), -1);
                return;
            }
            tboxLetta = true;
            int conn = intero(tb, DatiLogic.T_CONNESSA), csq = intero(tb, DatiLogic.T_SEGNALE), wan = intero(tb, DatiLogic.T_RETE), apn = intero(tb, DatiLogic.T_DATI);
            tboxRiga("T-Box " + (conn == 1 ? "collegata" : conn == 0 ? "non collegata" : "non leggibile")
                    + " · dati " + (apn == 1 ? "accesi" : apn == -1 ? "non disponibile" : apn == ILLEGGIBILE ? "non leggibile" : "spenti")
                    + " · segnale " + (csq == ILLEGGIBILE ? "non leggibile" : DatiLogic.segnale(csq))
                    + " · tipo di rete " + (wan == ILLEGGIBILE ? "non leggibile" : String.valueOf(wan)), csq);
            if (!operatoreLetto && SafetyPause.parked() == 1 && SystemClock.elapsedRealtime() - partito >= GIRO_MS) {
                operatoreLetto = true;
                Diag.put("studio.dati4g.operatore", operatore(tb));
            }
        } catch (Exception e) {
            tboxFalliti++;
            tboxRiga("lettura non riuscita: " + e.getClass().getSimpleName(), -1);
        } finally {
            lascia(f);
        }
    }

    private static final int ILLEGGIBILE = Integer.MIN_VALUE;

    private static int intero(IBinder b, int codice) {
        try {
            Integer v = chiama(b, DatiLogic.TBOX, codice, Rpc.NONE, Parcel::readInt);
            return v == null ? ILLEGGIBILE : v;
        } catch (Exception e) {
            return ILLEGGIBILE;
        }
    }

    /** Una riga solo quando cambia; il segnale grezzo solo alla prima lettura della giornata. */
    private void tboxRiga(String s, int csq) {
        if (s.equals(tboxUltima)) return;
        tboxUltima = s;
        String g = oggi();
        if (csq >= 0 && g != null && !g.equals(sp.getString("grezzoGiorno", ""))) {
            sp.edit().putString("grezzoGiorno", g).apply();
            s += " · segnale grezzo " + csq;
        }
        Diag.put("studio.dati4g", s);
    }

    private String versione() {
        try {
            return c.getPackageManager().getPackageInfo(TBOX_PKG, 0).versionName;
        } catch (Exception e) {
            return "non trovata";
        }
    }

    private static String operatore(IBinder tb) {
        try {
            int[][] voci = chiama(tb, DatiLogic.TBOX, DatiLogic.T_ANTENNE, Rpc.NONE, StudioDati::antenne);
            return voci == null ? "formato diverso" : DatiLogic.operatore(voci);
        } catch (Exception e) {
            return "non leggibile: " + e.getClass().getSimpleName();
        }
    }

    /** Solo paese e rete di ogni antenna; null = Parcel non come previsto. */
    static int[][] antenne(Parcel p) {
        int n = p.readInt();
        if (n == -1) return new int[0][];
        if (n < 0 || n > 64) return null;
        int[][] out = new int[n][2];
        for (int i = 0; i < n; i++) {
            if (p.dataAvail() < 4 || p.readInt() == 0) {
                out[i][0] = -1;
                continue;
            }
            if (p.dataAvail() < 7 * 4) return null;
            p.readInt();                  // categoria di rete
            p.readInt();                  // posizione: si butta
            p.readInt();                  // tipo
            out[i][0] = p.readInt();      // paese
            out[i][1] = p.readInt();      // rete
            p.readInt();                  // zona: si butta
            p.readInt();                  // potenza
        }
        return p.dataAvail() == 0 ? out : null;
    }

    // ---- 4. MB passati dallo schermo --------------------------------------------------------------------------------

    private ContatoriRete contatori() {
        if (rete == null) rete = ContatoriRete.carica(sp.getString("contatori", ""));
        return rete;
    }

    void schermo() {
        Map<String, Long> ora = byteReti(new File("/sys/class/net"));
        int avvio = android.provider.Settings.Global.getInt(c.getContentResolver(), android.provider.Settings.Global.BOOT_COUNT, 0);
        if (contatori().leggi(String.valueOf(avvio), oggi(), ora)) sp.edit().putString("contatori", rete.salva()).apply();
        StringBuilder sb = new StringBuilder("rete predefinita ").append(predefinita()).append(" · in questo avvio");
        int mostrate = 0;
        for (Map.Entry<String, Long> e : ora.entrySet()) {
            if (e.getValue() < 1_000_000) continue;
            sb.append(mostrate++ == 0 ? ": " : ", ").append(e.getKey()).append(' ').append(e.getValue() / 1_000_000).append(" MB");
        }
        Diag.put("studio.dati4g.schermo", sb.append(ora.isEmpty() ? ": contatori non leggibili" : mostrate == 0 ? ": meno di 1 MB" : "").toString());
    }

    /** Nome e tipo della rete predefinita di Android: mai indirizzi né nomi di reti Wi-Fi. */
    private String predefinita() {
        try {
            ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
            Network n = cm.getActiveNetwork();
            LinkProperties lp = n == null ? null : cm.getLinkProperties(n);
            NetworkCapabilities nc = n == null ? null : cm.getNetworkCapabilities(n);
            if (lp == null || nc == null) return "nessuna";
            String tipo = nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ? "Wi-Fi" : nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ? "ethernet"
                    : nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ? "cellulare" : "altro";
            return lp.getInterfaceName() + " (" + tipo + ")";
        } catch (Throwable e) {
            return "non leggibile";
        }
    }

    /** Byte ricevuti e mandati dall'avvio per interfaccia (senza «lo»). */
    static Map<String, Long> byteReti(File base) {
        Map<String, Long> out = new TreeMap<>();
        String[] nomi = base.list();
        if (nomi == null) nomi = nomiReti();
        for (String n : nomi) {
            if ("lo".equals(n)) continue;
            long rx = numero(new File(base, n + "/statistics/rx_bytes")), tx = numero(new File(base, n + "/statistics/tx_bytes"));
            if (rx < 0 || tx < 0) {
                rx = trafficStats("getRxBytes", n);
                tx = trafficStats("getTxBytes", n);
            }
            if (rx >= 0 && tx >= 0) out.put(n, rx + tx);
        }
        return out;
    }

    private static String[] nomiReti() {
        java.util.List<String> l = new java.util.ArrayList<>();
        try {
            for (java.net.NetworkInterface i : java.util.Collections.list(java.net.NetworkInterface.getNetworkInterfaces())) l.add(i.getName());
        } catch (Exception ignored) {
            // nessun elenco
        }
        return l.toArray(new String[0]);
    }

    private static long trafficStats(String metodo, String rete) {
        try {
            return (Long) android.net.TrafficStats.class.getMethod(metodo, String.class).invoke(null, rete);
        } catch (Throwable e) {
            return -1;
        }
    }

    private static long numero(File f) {
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            return Long.parseLong(r.readLine().trim());
        } catch (Exception e) {
            return -1;
        }
    }
}
