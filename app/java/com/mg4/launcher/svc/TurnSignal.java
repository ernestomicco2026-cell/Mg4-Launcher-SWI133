// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.1.0: leva degli indicatori di direzione.
 * <p>
 * L'AVM dell'auto pubblica lo stato della leva nella proprietà di sistema
 * {@code arcsoft.avm.mCurCarTurnLamp}: 0 = spenta, 1 = sinistra, 2 = destra, 3 = quattro frecce.
 * La classe {@code android.os.SystemProperties} non è nell'SDK: si legge per riflessione, come le
 * altre app di sistema su questa piattaforma.
 */
public final class TurnSignal {

    public static final int OFF = 0, LEFT = 1, RIGHT = 2, HAZARD = 3;

    private static final String PROP = "arcsoft.avm.mCurCarTurnLamp";

    private static java.lang.reflect.Method getter;
    private static boolean probed;

    private TurnSignal() {
    }

    /** Stato corrente della leva; {@link #OFF} se la proprietà non c'è o non si legge. */
    public static int read() {
        String value = value(PROP);
        if (value.isEmpty()) return OFF;
        try {
            int n = Integer.parseInt(value.trim());
            return n == LEFT || n == RIGHT || n == HAZARD ? n : OFF;
        } catch (Throwable e) {
            return OFF;
        }
    }

    /** 1.0.5: come {@link #read()}, ma -1 se l'AVM non pubblica la proprietà (auto senza 360° originale). */
    public static int readAvm() {
        return value(PROP).isEmpty() ? -1 : read();
    }

    /**
     * 0.5.5 (dalla SWI69 0.5.3/0.6.5, solo per la figura dell'auto): prima l'AVM, poi la leva del CarService
     * (proprietà 557880102, 0 spenta, 1 sinistra, 2 destra; nella SWI133 è nell'elenco del CarService). La telecamera
     * delle frecce continua a usare {@link #read()} come prima.
     */
    public static int readAny(CarProps props) {
        String value = value(PROP);
        if (!value.isEmpty()) {
            source = "AVM";
            try {
                int n = Integer.parseInt(value.trim());
                return n == LEFT || n == RIGHT || n == HAZARD ? n : OFF;
            } catch (Throwable e) {
                return OFF;
            }
        }
        int v = props == null ? Integer.MIN_VALUE : props.getIntQuiet(CAR_TURN_SIGNAL);
        if (v == Integer.MIN_VALUE) {
            source = "non leggibile";
            return -1;
        }
        source = "CarService";
        return v == LEFT || v == RIGHT || v == HAZARD ? v : OFF;
    }

    /** 0.5.5: leva degli indicatori nel CarService (CarAdapterLampManager.getTurnSignal sulla SWI69). */
    static final int CAR_TURN_SIGNAL = 557880102;
    private static volatile String source = "";

    /** 0.5.5: da dove arriva la leva letta da {@link #readAny} (AVM, CarService, non leggibile), per il log. */
    public static String source() {
        return source;
    }

    private static String value(String key) {
        try {
            if (!probed) {
                probed = true;
                Class<?> sp = Class.forName("android.os.SystemProperties");
                getter = sp.getMethod("get", String.class, String.class);
            }
            if (getter == null) return "";
            Object v = getter.invoke(null, key, "");
            return v == null ? "" : (String) v;
        } catch (Throwable e) {
            return "";
        }
    }
}
