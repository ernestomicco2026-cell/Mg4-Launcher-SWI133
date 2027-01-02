// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.ui;

import android.content.Context;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;

import com.mg4.launcher.svc.Diag;
import com.mg4.launcher.svc.FrecceLogic;
import com.mg4.launcher.svc.LevaFrecce;
import com.mg4.launcher.svc.SafetyPause;
import com.mg4.launcher.svc.TurnSignal;
import com.mg4.launcher.svc.VehicleClient;

/**
 * 1.0.5 (punto 2): frecce sulla figura dell'auto anche in marcia. Ascolta l'avviso della leva ({@link LevaFrecce}) solo
 * con «Luci e gomme» accesa e la home davanti; finché l'avviso non parla, in marcia legge ogni 500 ms la proprietà di
 * sistema dell'AVM. Nessuna domanda al servizio dell'auto, nessuna telecamera aperta. Tutto sul thread principale.
 * Log verifica.frecceFigura: una riga solo quando cambia l'esito o la fonte.
 */
final class FrecceFigura implements LevaFrecce.Ricevitore {
    static final long GIRO_MS = 500, CONTROLLO_MS = 1000;

    /** Conti di questo avvio del launcher (la home può essere ricostruita). */
    private static int daAvviso, daAvm, disegnate, mancate;
    private static String fonte = "nessuna", esito = "";

    private final Handler h = new Handler(Looper.getMainLooper());
    private final FrecceLogic logica = new FrecceLogic();
    private final Context app;
    private final CarView auto;
    private final Runnable ridisegna;
    private boolean attiva;
    private long attivaDa;
    private int ultima;

    FrecceFigura(Context c, CarView auto, Runnable ridisegna) {
        app = c.getApplicationContext();
        this.auto = auto;
        this.ridisegna = ridisegna;
    }

    /** voluta = voce accesa, figura mostrata, home davanti. */
    void attiva(boolean voluta) {
        if (voluta == attiva) return;
        attiva = voluta;
        h.removeCallbacksAndMessages(null);
        ultima = 0;
        if (voluta) {
            attivaDa = SystemClock.elapsedRealtime();
            logica.inizio(attivaDa);
            LevaFrecce.ascolta(app, this);
            h.post(giro);
        } else {
            LevaFrecce.smetti(this);
            logica.azzera();
        }
        ridisegna.run();
    }

    /** Freccia da disegnare adesso (0 = nessuna). */
    int valore(VehicleClient.State s) {
        return logica.valore(inMarcia(), s == null ? -1 : s.lever, s == null ? 0 : s.leverAt, IndicatorCam.lastLever());
    }

    static boolean inMarcia() {
        return SafetyPause.parked() == 0;
    }

    private final Runnable giro = new Runnable() {
        @Override
        public void run() {
            if (!attiva || !logica.serveGiro()) return;
            int v = logica.leggiAvm(inMarcia()) ? TurnSignal.readAvm() : -1;
            logica.avm(v);
            aggiorna();
            // la fonte si decide dopo 2 s: appena tornati nella home il collegamento non è ancora pronto
            if (v >= 0 && !LevaFrecce.attiva()) fonte("AVM");
            else if (!LevaFrecce.attiva() && inMarcia() && SystemClock.elapsedRealtime() - attivaDa > 2000) fonte("nessuna");
            else if (esito.isEmpty()) scrivi();
            h.postDelayed(this, GIRO_MS);
        }
    };

    @Override
    public void leva(int valore) {
        if (!attiva) return;
        logica.evento(valore, SystemClock.elapsedRealtime());
        aggiorna();
    }

    @Override
    public void pronta() {
        if (attiva) fonte("avviso");
    }

    @Override
    public void persa() {
        if (!attiva) return;
        logica.azzera();
        aggiorna();
        h.removeCallbacks(giro);
        h.postDelayed(giro, GIRO_MS);
    }

    private void aggiorna() {
        String da = logica.daDove();
        int v = inMarcia() && da != null ? logica.valore(true, -1, 0, -1) : 0;
        int disegniPrima = auto.turnDraws();
        boolean nuova = v > 0 && v != ultima;
        ultima = v;
        ridisegna.run();
        if (!nuova) return;
        if ("AVM".equals(da)) daAvm++;
        else daAvviso++;
        h.postDelayed(() -> {
            if (auto.turnDraws() != disegniPrima) disegnate++;
            else if (ultima == v && auto.getWindowVisibility() == View.VISIBLE && auto.isShown() && auto.getGlobalVisibleRect(new Rect())) mancate++;
            scrivi();
        }, CONTROLLO_MS);
    }

    private static void fonte(String f) {
        if (f.equals(fonte) && !esito.isEmpty()) return;
        fonte = f;
        scrivi();
    }

    private static void scrivi() {
        String v = FrecceLogic.verifica(fonte, daAvviso, daAvm, disegnate, mancate);
        String e = v.charAt(0) + fonte;
        if (e.equals(esito)) Diag.putQuiet("verifica.frecceFigura", v);   // stesso esito: solo il valore, nessuna riga
        else Diag.put("verifica.frecceFigura", v);
        esito = e;
    }
}
