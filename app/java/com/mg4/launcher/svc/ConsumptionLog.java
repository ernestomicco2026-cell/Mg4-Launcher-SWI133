// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import android.os.Handler;
import android.os.Looper;

/**
 * 1.0.3 (punto 5B, PR #86 di rocchellid, adattata): raccolta dei consumi per il grafico. Gira SOLO se il grafico è
 * acceso: chiede a VehicleClient la lettura continua della potenza (keepPower) e la ferma quando il grafico si spegne.
 * Con un'altra app davanti VehicleClient è in pausa: niente letture, niente campioni. Riparte da zero a ogni accensione
 * (niente storico salvato: lo storico dei consumi è di MG4 Energia).
 */
public final class ConsumptionLog {
    public static final ConsumptionCore CORE = new ConsumptionCore();
    private static final Handler H = new Handler(Looper.getMainLooper());
    private static volatile VehicleClient vehicle;
    private static volatile String position = "spento";
    private static boolean ticking;
    private static long lastTick;
    private static int sampled;

    private ConsumptionLog() {}

    private static final Runnable TICK = new Runnable() {
        @Override
        public void run() {
            VehicleClient v = vehicle;
            if (v == null || "spento".equals(position)) {
                ticking = false;
                return;
            }
            H.postDelayed(this, 1000);
            if (!v.isRunning()) {
                lastTick = 0;   // launcher non visibile: nessun campione (e nessun buco contato come guida)
                return;
            }
            long now = android.os.SystemClock.elapsedRealtime();
            float dt = lastTick == 0 ? 1f : Math.min(3f, (now - lastTick) / 1000f);
            lastTick = now;
            CORE.add(v.powerNow(), VehicleClient.speedKmh(), dt);
            if (sampled > 0 && sampled % 60 == 0) verifica();   // 1.0.4: punti vuoti in marcia, una volta al minuto
            if (++sampled == 10) Diag.put("consumi.grafico", position + " · fonte potenza: corrente × tensione della batteria (IVehicleChargingService 7 e 64)"
                    + " · velocità: CarService (velocità del veicolo) · punti " + CORE.count());
        }
    };

    /** Grafico acceso in una posizione («scheda», «auto», «media») o spento («spento»). */
    public static void set(VehicleClient v, String pos) {
        vehicle = v;
        String old = position;
        position = pos == null ? "spento" : pos;
        boolean on = !"spento".equals(position);
        if (v != null) v.keepPower(on);
        if (on && !ticking) {
            ticking = true;
            lastTick = 0;
            H.postDelayed(TICK, 1000);
        }
        if (!position.equals(old)) Diag.put("consumi.grafico", position + (on ? " · lettura della potenza continua accesa" : " · lettura della potenza come prima"));
        verifica();
    }

    public static String position() {
        return position;
    }

    /** Nuova accensione: il grafico riparte da zero. */
    public static void reset(String why) {
        CORE.reset();
        sampled = 0;
        Diag.put("consumi.grafico", position + " · ripartito da zero (" + why + ")");
    }

    static void verifica() {
        VehicleClient v = vehicle;
        boolean power = v != null && VehicleClient.powerReadable(v.last()), speed = !Float.isNaN(VehicleClient.speedKmh());
        int em = CORE.emptyMoving(), emr = CORE.emptyMovingRead();
        Diag.put("verifica.grafico", (emr > 0 ? "✗ " : "✓ ") + "posizione " + position + " · potenza " + (power ? "leggibile" : "non leggibile") + " · velocità "
                + (speed ? "leggibile" : "non leggibile") + " · punti " + CORE.count() + " · lettura continua " + (v != null && v.powerKept() ? "accesa" : "spenta")
                + " · punti in marcia rimasti vuoti " + em + (emr > 0 ? " (di cui " + emr + " con potenza e velocità lette)" : ""));
    }
}
