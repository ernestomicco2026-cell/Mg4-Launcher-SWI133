// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;

/**
 * 1.0.3 (aggiunta finale, punti 4 e 5): due studi in SOLA LETTURA, nessun comando, nessuna voce nelle impostazioni.
 * <ul>
 * <li>studio.dati4g: come la tendina originale (SystemUI SAIC, ExpandPageView/SignalController) legge i dati della
 * T-Box. T-Box «normale»: servizio veicolo, hub → "vehicleTbox" (IVehicleTboxService), getAPN2Status (55: 1 acceso,
 * -1 non disponibile), getWANStatus (48); il tasto chiama switchAPN2 (54), che qui NON si chiama. T-Box ethernet (tipo
 * 8, proprietà 0x0101000a): IGdprService del servizio impostazioni, getApnAllowedState (13).</li>
 * <li>studio.fineViaggio: tergicristalli, interruttore delle luci, cintura e porta del conducente, marcia; letti ogni
 * 10 s per 10 minuti dall'avvio, con primo valore, ultimo, cambi e valori visti.</li>
 * </ul>
 * Parte da MainActivity (utente sbloccato), una volta per processo, sul suo thread. Log in italiano, Locale.US, senza
 * dati personali.
 */
public final class Studies103 {
    private static boolean started;
    private static Handler h;

    // servizio T-Box (SystemUI: BaseManager.bindTboxService)
    private static final String VEH_PKG = "com.saicmotor.service.vehicle", TBOX_ACTION = "com.saicmotor.service.vehicle.TboxService";
    private static final String HUB = "com.saicmotor.sdk.vehiclesettings.IHubService";
    private static final String TBOX = "com.saicmotor.sdk.vehiclesettings.IVehicleTboxService";
    private static final int HUB_GET = 1, TBOX_APN2 = 55, TBOX_WAN = 48;
    // servizio impostazioni SAIC, GDPR (T-Box ethernet)
    private static final String SET_PKG = "com.saicmotor.service.systemsettings", GDPR_ACTION = "com.saicmotor.service.systemsettings.IGdprService";
    private static final String GDPR = "com.saicmotor.sdk.systemsettings.IGdprService";
    private static final int GDPR_APN = 13;
    /** Tipo di T-Box per la SystemUI (n1.f(): 8 = ethernet). */
    private static final int TBOX_TYPE_PROP = 0x0101000a;

    // proprietà dell'auto per la fine del viaggio (car SDK della SystemUI SAIC)
    private static final int WIPER_SW_STS = 557897511, FRT_WIPER_MD_STS = 557897519, ICM_FRT_WIPER_MD_STS = 557847978,
            LIGHT_SWITCH_POS_STS = 557880119, SEAT_BELT_DRVR_STATE = 557847888, SEAT_BELT_BUCKLED = 354421634,
            DOOR_POS = 373295872, DLOCK_DOOR_OPEN_STS = 641779235;
    private static final int AREA_ROW1_LEFT = 0x0001, AREA_ROW1_RIGHT = 0x0004;

    private static StudyTrack[] tracks;
    private static int round;

    private Studies103() {}

    public static synchronized void start(Context c, VehicleClient v) {
        if (started || v == null) return;
        started = true;
        Context app = c.getApplicationContext();
        HandlerThread t = new HandlerThread("mg4-studi");
        t.start();
        h = new Handler(t.getLooper());
        h.postDelayed(() -> dati4g(app, v, "20 s dopo l'avvio"), 20_000);
        h.postDelayed(() -> dati4g(app, v, "2 minuti dopo l'avvio"), 120_000);
        boolean rhd = CarFeatures.isRightHandDrive(app);
        tracks = new StudyTrack[]{
                new StudyTrack("tergicristalli, interruttore", "WIPER_SW_STS 557897511"),
                new StudyTrack("tergicristalli, modo", "FRT_WIPER_MD_STS 557897519"),
                new StudyTrack("tergicristalli, modo dal quadro", "ICM_FRT_WIPER_MD_STS 557847978"),
                new StudyTrack("interruttore luci", "LIGHT_SWITCH_POS_STS 557880119"),
                new StudyTrack("interruttore luci (Android)", "HEADLIGHTS_SWITCH 289410576"),
                new StudyTrack("cintura conducente", "SEAT_BELT_DRVR_STATE 557847888"),
                new StudyTrack("cintura conducente (Android)", "SEAT_BELT_BUCKLED " + (rhd ? "area destra" : "area sinistra")),
                new StudyTrack("porta conducente", "DOOR_POS " + (rhd ? "area destra" : "area sinistra")),
                new StudyTrack("porte aperte (maschera)", "DLOCK_DOOR_OPEN_STS 641779235"),
                new StudyTrack("marcia", "VehicleClient.gearNow"),
        };
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                fineViaggio(v, rhd);
                if (++round < 60) h.postDelayed(this, 10_000);   // 10 minuti
            }
        }, 15_000);
    }

    // --- punto 4 ---------------------------------------------------------------------------------------------------

    private static void dati4g(Context c, VehicleClient v, String when) {
        StringBuilder sb = new StringBuilder(when);
        int type = v.vpmInt(TBOX_TYPE_PROP);
        sb.append(" · tipo T-Box (proprietà 0x0101000a) ").append(type == Integer.MIN_VALUE ? "non leggibile" : type + (type == 8 ? " = ethernet" : ""));
        // strada 1: servizio veicolo, T-Box
        IBinder hub = bind(c, VEH_PKG, TBOX_ACTION);
        if (hub == null) sb.append(" · servizio T-Box (").append(TBOX_ACTION).append("): non collegato");
        else {
            try {
                IBinder tb = Rpc.callBinder(hub, HUB, HUB_GET, p -> p.writeString("vehicleTbox"));
                if (tb == null) sb.append(" · vehicleTbox: assente");
                else {
                    sb.append(" · IVehicleTboxService.getAPN2Status (55) = ").append(intOrErr(tb, TBOX, TBOX_APN2))
                            .append(" (1 acceso, -1 non disponibile, altro spento)")
                            .append(" · getWANStatus (48) = ").append(intOrErr(tb, TBOX, TBOX_WAN));
                }
            } catch (Exception e) {
                sb.append(" · T-Box: errore ").append(e.getClass().getSimpleName());
            }
        }
        // strada 2: servizio impostazioni, GDPR (T-Box ethernet)
        IBinder g = bind(c, SET_PKG, GDPR_ACTION);
        sb.append(" · IGdprService.getApnAllowedState (13) = ").append(g == null ? "non collegato" : intOrErr(g, GDPR, GDPR_APN));
        sb.append(" · tasto: nessun comando (switchAPN2 54 non chiamato)");
        Diag.put("studio.dati4g", sb.toString());
    }

    private static String intOrErr(IBinder b, String desc, int code) {
        try {
            return String.valueOf(Rpc.callInt(b, desc, code));
        } catch (Exception e) {
            return "errore " + e.getClass().getSimpleName();
        }
    }

    /** Collegamento in attesa (al massimo 3 s) a un servizio SAIC, letto una volta e poi lasciato. */
    private static IBinder bind(Context c, String pkg, String action) {
        final IBinder[] out = new IBinder[1];
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        ServiceConnection sc = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName n, IBinder b) {
                out[0] = b;
                done.countDown();
            }

            @Override
            public void onServiceDisconnected(ComponentName n) {
            }
        };
        try {
            if (!c.bindService(new Intent(action).setPackage(pkg), sc, Context.BIND_AUTO_CREATE)) return null;
            done.await(3, java.util.concurrent.TimeUnit.SECONDS);
            return out[0];
        } catch (Exception e) {
            return null;
        } finally {
            // il binder resta usabile per la lettura appena fatta; poi si lascia il servizio
            h.postDelayed(() -> {
                try {
                    c.unbindService(sc);
                } catch (Exception ignored) {
                }
            }, 2000);
        }
    }

    // --- punto 5 ---------------------------------------------------------------------------------------------------

    private static void fineViaggio(VehicleClient v, boolean rhd) {
        CarProps p = VehicleClient.carProps();
        int area = rhd ? AREA_ROW1_RIGHT : AREA_ROW1_LEFT;
        int[] vals = {
                p == null ? StudyTrack.NONE : p.getIntSafe(WIPER_SW_STS),
                p == null ? StudyTrack.NONE : p.getIntSafe(FRT_WIPER_MD_STS),
                p == null ? StudyTrack.NONE : p.getIntSafe(ICM_FRT_WIPER_MD_STS),
                p == null ? StudyTrack.NONE : p.getIntSafe(LIGHT_SWITCH_POS_STS),
                p == null ? StudyTrack.NONE : p.getIntSafe(CarProps.HEADLIGHTS_SWITCH),
                p == null ? StudyTrack.NONE : p.getIntSafe(SEAT_BELT_DRVR_STATE),
                p == null ? StudyTrack.NONE : boolArea(p, SEAT_BELT_BUCKLED, area),
                p == null ? StudyTrack.NONE : p.getIntAreaQuiet(DOOR_POS, area),
                p == null ? StudyTrack.NONE : p.getIntSafe(DLOCK_DOOR_OPEN_STS),
                gear(v),
        };
        StringBuilder sb = new StringBuilder("lettura ").append(round + 1).append(" di 60 (ogni 10 s)");
        for (int i = 0; i < tracks.length; i++) {
            tracks[i].read(vals[i]);
            sb.append(" | ").append(tracks[i].line());
        }
        sb.append(" | nessun avviso, nessun bip");
        Diag.put("studio.fineViaggio", sb.toString());
    }

    private static int gear(VehicleClient v) {
        try {
            return v.gearNow();
        } catch (Exception e) {
            return StudyTrack.NONE;
        }
    }

    /** Booleano di un'area (CarPropertyManager.getBooleanProperty): 1/0, NONE se non leggibile. */
    private static int boolArea(CarProps p, int prop, int area) {
        try {
            Object pm = p.manager();
            if (pm == null) return StudyTrack.NONE;
            java.lang.reflect.Method m = pm.getClass().getMethod("getBooleanProperty", int.class, int.class);
            return (Boolean) m.invoke(pm, prop, area) ? 1 : 0;
        } catch (Throwable e) {
            return StudyTrack.NONE;
        }
    }
}
