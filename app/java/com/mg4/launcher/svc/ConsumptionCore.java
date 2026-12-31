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
    /** Sotto questa distanza il punto non ha senso (auto ferma): NaN. */
    static final float MIN_KM = 0.005f;
    /** Sotto questa velocità il consumo istantaneo non si calcola (da fermo si mostra la potenza). */
    public static final float MIN_KMH = 3f;

    private final float[] kwh = new float[POINTS], km = new float[POINTS];
    private int count, samples, total;
    private float e, d, totE, totD;
    private float nowKw = Float.NaN, nowKmh = Float.NaN;

    public synchronized void reset() {
        count = samples = total = 0;
        e = d = totE = totD = 0;
        nowKw = nowKmh = Float.NaN;
    }

    /** Un campione di dt secondi. kw positivo = consumo, negativo = recupero. */
    public synchronized void add(float kw, float kmh, float dtSec) {
        nowKw = kw;
        nowKmh = kmh;
        if (!Float.isNaN(kw) && !Float.isNaN(kmh) && dtSec > 0) {
            float de = kw * dtSec / 3600f, dd = Math.abs(kmh) * dtSec / 3600f;
            e += de;
            d += dd;
            totE += de;
            totD += dd;
        }
        if (++samples < SAMPLES_PER_POINT) return;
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
        return totD < MIN_KM * 4 ? Float.NaN : totE / totD * 100f;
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
