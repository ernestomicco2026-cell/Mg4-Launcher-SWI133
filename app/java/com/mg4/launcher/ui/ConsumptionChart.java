// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import com.mg4.launcher.L;
import com.mg4.launcher.R;
import com.mg4.launcher.svc.ConsumptionCore;
import com.mg4.launcher.svc.ConsumptionLog;

/**
 * 1.0.3 (punto 5B): grafico dei consumi, idea e prima versione di rocchellid (PR #86), adattato alle decisioni di
 * Ernesto: scala fissa da −10 a 30 kWh/100 km, linea dello zero in evidenza, parte sotto lo zero (recupero in frenata)
 * nel verde della batteria semitrasparente, colori della palette giorno/notte, ridisegno al massimo 2 volte al secondo
 * e solo se a schermo. Tre misure: scheda «Consumi» (grande, con il consumo di adesso sopra), riquadro dell'auto,
 * pannello Media (compatto).
 */
final class ConsumptionChart extends View {
    static final int TAB = 0, CAR = 1, MEDIA = 2;
    private final Theme t;
    private final int mode;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path line = new Path(), area = new Path();
    private final DashPathEffect dash;

    ConsumptionChart(Context c, Theme t, int mode) {
        super(c);
        this.t = t;
        this.mode = mode;
        float dp = c.getResources().getDisplayMetrics().density;
        dash = new DashPathEffect(new float[]{3 * dp, 7 * dp}, 0);
        setContentDescription(L.s(R.string.chart_title));
    }

    @Override
    protected void onDraw(Canvas cv) {
        float dp = getResources().getDisplayMetrics().density, k = Ui.K;
        ConsumptionCore core = ConsumptionLog.CORE;
        boolean big = mode == TAB;
        float headH = big ? 96 * dp * k : mode == CAR ? 46 * dp * k : 0;
        float footH = (big ? 40 : 30) * dp * k;
        float axisW = (big ? 52 : 40) * dp * k;
        float left = 8 * dp, right = getWidth() - axisW, top = headH + 10 * dp, bottom = getHeight() - footH;
        if (right - left < 40 * dp || bottom - top < 30 * dp) return;

        // righe della scala (ogni 10) e numeri a destra
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp);
        p.setColor(t.track);
        p.setPathEffect(dash);
        for (int g = (int) ConsumptionCore.SCALE_MIN; g <= ConsumptionCore.SCALE_MAX; g += 10) {
            if (g == 0) continue;
            float y = y(g, top, bottom);
            cv.drawLine(left, y, right, y, p);
        }
        p.setPathEffect(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(t.sub);
        p.setTextSize((big ? 16 : 13) * dp * k);
        // con poco spazio in altezza solo 0 e 30 (i numeri non si sovrappongono)
        boolean all = (bottom - top) / 4 >= 20 * dp * k;
        for (int g = (int) ConsumptionCore.SCALE_MIN; g <= ConsumptionCore.SCALE_MAX; g += 10)
            if (all || g == 0 || g == ConsumptionCore.SCALE_MAX)
                cv.drawText(String.valueOf(g), right + 8 * dp, y(g, top, bottom) + 5 * dp, p);

        float zero = y(0, top, bottom);
        build(core, left, right, top, bottom, zero);
        // sopra lo zero: consumo (tinta del testo, leggera); sotto: recupero nel verde della batteria
        side(cv, 0, zero, (t.text & 0x00FFFFFF) | 0x26000000, t.text, dp);
        side(cv, zero, getHeight(), (t.battery & 0x00FFFFFF) | 0x73000000, t.battery, dp);
        // linea dello zero in evidenza
        p.setStyle(Paint.Style.FILL);
        p.setColor(t.text);
        cv.drawRect(left, zero - 1.5f * dp, right, zero + 1.5f * dp, p);

        float avg = core.average();
        if (headH > 0) header(cv, core, left, headH, dp, k, big);
        // sotto il grafico: «dall'accensione · media X kWh/100 km»
        p.setStyle(Paint.Style.FILL);
        p.setColor(t.sub);
        p.setTextSize((big ? 18 : 14) * dp * k);
        String foot = Float.isNaN(avg) ? L.s(R.string.chart_wait)
                : String.format(L.s(R.string.chart_since), String.format(L.locale(), "%.1f", avg));
        cv.drawText(foot, left, getHeight() - footH * 0.3f, p);
        if (isShown()) postInvalidateDelayed(500);
    }

    /** In alto: consumo di adesso in grande (da fermo la potenza in kW). */
    private void header(Canvas cv, ConsumptionCore core, float x, float h, float dp, float k, boolean big) {
        float now = core.now(), kw = core.powerNow();
        String value = !Float.isNaN(now) ? String.format(L.locale(), "%.1f kWh/100 km", now)
                : Float.isNaN(kw) ? "—" : String.format(L.locale(), "%.1f kW", Math.abs(kw) < 0.05f ? 0f : kw);
        p.setStyle(Paint.Style.FILL);
        p.setColor(!Float.isNaN(now) && now < 0 ? t.battery : t.text);
        p.setTextSize((big ? 40 : 26) * dp * k);
        p.setFakeBoldText(false);
        cv.drawText(value, x, h * (big ? 0.55f : 0.75f), p);
        if (big) {
            p.setColor(t.sub);
            p.setTextSize(17 * dp * k);
            cv.drawText(L.s(R.string.chart_now), x, h * 0.88f, p);
        }
    }

    private void side(Canvas cv, float from, float to, int fill, int stroke, float dp) {
        cv.save();
        cv.clipRect(0, from, getWidth(), to);
        p.setStyle(Paint.Style.FILL);
        p.setColor(fill);
        cv.drawPath(area, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.5f * dp);
        p.setColor(stroke);
        cv.drawPath(line, p);
        cv.restore();
    }

    private static float y(float v, float top, float bottom) {
        return bottom - ConsumptionCore.level(v) * (bottom - top);
    }

    /** Curva morbida; ogni tratto continuo si chiude sullo zero per il riempimento. Punti fermi (NaN) = buco. */
    private void build(ConsumptionCore core, float left, float right, float top, float bottom, float zero) {
        line.reset();
        area.reset();
        int n = core.count();
        float step = (right - left) / (ConsumptionCore.POINTS - 1), px = 0, py = 0;
        boolean drawing = false;
        for (int i = 0; i < n; i++) {
            float v = core.value(i);
            if (Float.isNaN(v)) {
                if (drawing) area.lineTo(px, zero);
                drawing = false;
                continue;
            }
            float x = right - (n - 1 - i) * step, yy = y(v, top, bottom);
            if (drawing) {
                line.cubicTo(px + step / 2, py, x - step / 2, yy, x, yy);
                area.cubicTo(px + step / 2, py, x - step / 2, yy, x, yy);
            } else {
                line.moveTo(x, yy);
                area.moveTo(x, zero);
                area.lineTo(x, yy);
            }
            drawing = true;
            px = x;
            py = yy;
        }
        if (drawing) area.lineTo(px, zero);
    }
}
