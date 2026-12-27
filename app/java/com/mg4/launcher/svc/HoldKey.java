// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

/**
 * 1.0.2 (allineamento dei 4 launcher, errore grave trovato nella SWI133): chiave della memoria dei tasti di
 * VehicleClient (hold / held / predicted / unhold) = servizio + codice della lettura, mai il solo codice. Senza Android,
 * provata a parte: cartelli (vehiclesetting 77) e sedile del guidatore (clima 77) non si influenzano.
 */
public final class HoldKey {
    private HoldKey() {}

    public static long of(int service, int code) {
        return ((long) service << 32) | (code & 0xffffffffL);
    }
}
