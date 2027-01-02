// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;

/**
 * 1.0.3 (aggiunta finale, punti 4 e 5): due studi in SOLA LETTURA, nessun comando, nessuna voce nelle impostazioni.
 * <ul>
 * <li>studio.dati4g: dalla 1.0.5 in {@link StudioDati}.</li>
 * <li>studio.fineViaggio: tergicristalli, interruttore delle luci, cintura e porta del conducente, marcia; letti ogni
 * 10 s per 10 minuti dall'avvio, con primo valore, ultimo, cambi e valori visti.</li>
 * </ul>
 * Parte da MainActivity (utente sbloccato), una volta per processo, sul suo thread. Log in italiano, Locale.US, senza
 * dati personali.
 */
public final class Studies103 {
    private static boolean started;
    private static Handler h;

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
        StudioDati.start(app);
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
