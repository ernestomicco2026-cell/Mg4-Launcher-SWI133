// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.3 (punto 5B, PR #86 di rocchellid, adattata): conti del grafico dei consumi, senza Android (provati a parte).
 * Un campione al secondo (potenza in kW, velocità in km/h), un punto ogni 2 secondi (energia / distanza del punto),
 * ultimi 10 minuti. Media dall'accensione su tutti i campioni, non solo su quelli visibili. Scala fissa da −10 a
 * 30 kWh/100 km (decisione di Ernesto): il grafico non si allarga da solo.
 */
public final class ConsumptionCore {
    public static final int POINTS = 300, SAMPLES_PER_POINT = 2;
    public static final float SCALE_MIN = -10f, SCALE_MAX = 30f;
    /**
     * Sotto questa distanza il punto non ha senso (auto ferma): NaN. 1.0.4 (punto 2, PR SWI68 #93 di rocchellid):
     * 0,001 km in 2 s, circa 1,8 km/h, uguale nei 4 launcher (con 0,005 il grafico si interrompeva sotto i 9 km/h).
     */
    static final float MIN_KM = 0.001f;
    /** 1.0.4: soglia della media dall'accensione, separata da quella dei punti e uguale a prima (4 × 0,005 km). */
    static final float AVG_MIN_KM = 0.02f;
    /** 1.0.4: sopra questa velocità media del punto l'auto è in marcia (per verifica.grafico). */
    static final float MOVING_KMH = 3f;
    /** Sotto questa velocità il consumo istantaneo non si calcola (da fermo si mostra la potenza). */
    public static final float MIN_KMH = 3f;

    private final float[] kwh = new float[POINTS], km = new float[POINTS];
    private int count, samples, total;
    private float e, d, totE, totD;
    private float nowKw = Float.NaN, nowKmh = Float.NaN;
    /** 1.0.4: nel punto in corso, campioni con potenza e velocità lette; punti in marcia rimasti vuoti. */
    private int validSamples;
    private float spdKm, spdSec;
    private int emptyMoving, emptyMovingRead;

    public synchronized void reset() {
        count = samples = total = validSamples = emptyMoving = emptyMovingRead = 0;
        e = d = totE = totD = spdKm = spdSec = 0;
        nowKw = nowKmh = Float.NaN;
    }

    /** Un campione di dt secondi. kw positivo = consumo, negativo = recupero. */
    public synchronized void add(float kw, float kmh, float dtSec) {
        nowKw = kw;
        nowKmh = kmh;
        if (!Float.isNaN(kmh) && dtSec > 0) {
            spdKm += Math.abs(kmh) * dtSec / 3600f;   // strada fatta anche senza potenza (per i buchi in marcia)
            spdSec += dtSec;
        }
        if (!Float.isNaN(kw) && !Float.isNaN(kmh) && dtSec > 0) {
            float de = kw * dtSec / 3600f, dd = Math.abs(kmh) * dtSec / 3600f;
            e += de;
            d += dd;
            totE += de;
            totD += dd;
            validSamples++;
        }
        if (++samples < SAMPLES_PER_POINT) return;
        // 1.0.4: un punto in marcia (media sopra 3 km/h) non deve restare vuoto
        float kmhAvg = spdSec > 0 ? spdKm / (spdSec / 3600f) : 0;
        if (d < MIN_KM && kmhAvg > MOVING_KMH) {
            emptyMoving++;
            if (validSamples == SAMPLES_PER_POINT) emptyMovingRead++;
        }
        validSamples = 0;
        spdKm = spdSec = 0;
        if (count == POINTS) {
            System.arraycopy(kwh, 1, kwh, 0, POINTS - 1);
            System.arraycopy(km, 1, km, 0, POINTS - 1);
            count--;
        }
        kwh[count] = e;
        km[count++] = d;
        total++;
        e = d = 0;
        samples = 0;
    }

    public synchronized int count() {
        return count;
    }

    /** Punti fatti dall'accensione (anche quelli usciti dal grafico). */
    public synchronized int total() {
        return total;
    }

    /** kWh/100 km del punto i; NaN se l'auto era (quasi) ferma. */
    public synchronized float value(int i) {
        if (i < 0 || i >= count || km[i] < MIN_KM) return Float.NaN;
        return kwh[i] / km[i] * 100f;
    }

    /** Media dall'accensione in kWh/100 km; NaN se non si è ancora percorso abbastanza. */
    public synchronized float average() {
        return totD < AVG_MIN_KM ? Float.NaN : totE / totD * 100f;
    }

    /** 1.0.4: punti in marcia rimasti vuoti (per qualsiasi motivo) e quelli con potenza e velocità lette (✗). */
    public synchronized int emptyMoving() {
        return emptyMoving;
    }

    public synchronized int emptyMovingRead() {
        return emptyMovingRead;
    }

    /** Consumo di adesso in kWh/100 km; NaN da fermo. */
    public synchronized float now() {
        return Float.isNaN(nowKmh) || Float.isNaN(nowKw) || Math.abs(nowKmh) < MIN_KMH ? Float.NaN : nowKw / Math.abs(nowKmh) * 100f;
    }

    public synchronized float powerNow() {
        return nowKw;
    }

    /** Posizione verticale 0..1 (0 = −10, 1 = 30) di un valore, con la scala fissa (fuori scala si ferma al bordo). */
    public static float level(float v) {
        if (Float.isNaN(v)) return Float.NaN;
        float c = Math.max(SCALE_MIN, Math.min(SCALE_MAX, v));
        return (c - SCALE_MIN) / (SCALE_MAX - SCALE_MIN);
    }
}
