package com.mg4.launcher.svc;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.HandlerThread;

import com.mg4.launcher.ui.Cam360;
import com.mg4.launcher.ui.Prefs;

import java.util.ArrayList;
import java.util.List;

/**
 * 0.3.9 (SWI68 1.0.8, aggiunta "telecamera originale sempre disponibile"): rete di sicurezza per l'app originale della
 * telecamera (com.saicmotor.hmi.aroundview, presente anche sul firmware SWI133 R36 con AVMActivity).
 *
 * Perché: dopo la disinstallazione di MG4 360 né la retromarcia né il tasto 360 aprivano più la telecamera, perché
 * l'app originale era rimasta spenta (in tutto o in parte). Prima il launcher controllava solo che il pacchetto esistesse.
 *
 * Cosa fa:
 * - all'avvio, a ogni PACKAGE_REMOVED / PACKAGE_CHANGED e prima di aprire la 360 dal tasto controlla che l'app originale
 *   sia davvero attiva: pacchetto abilitato (getApplicationEnabledSetting) e nessun componente spento
 *   (getComponentEnabledSetting, tutti: attività, servizi, ricevitori, provider);
 * - se MG4 360 NON è installata e l'originale è spenta la riaccende (setComponentEnabledSetting / setApplicationEnabledSetting
 *   a DEFAULT, permesso CHANGE_COMPONENT_ENABLED_STATE con la firma platform). Si riaccende soltanto: mai spegnere niente;
 * - se MG4 360 è installata non si tocca niente (decide lei);
 * - in retromarcia, se dopo 3 s non è davanti nessuna telecamera, una riga retro.nessunaTelecamera. Solo log: la
 *   telecamera in retromarcia la apre il sistema.
 * Le righe di log si scrivono solo quando qualcosa cambia (Diag.put non ripete lo stesso valore).
 */
public final class OrigCamera {
    public static final String PKG = Cam360.ORIG_PKG;

    private static final int GET_ALL = PackageManager.GET_ACTIVITIES | PackageManager.GET_SERVICES
            | PackageManager.GET_RECEIVERS | PackageManager.GET_PROVIDERS
            | PackageManager.MATCH_DISABLED_COMPONENTS | PackageManager.MATCH_DISABLED_UNTIL_USED_COMPONENTS;
    private static final long GEAR_MS = 1000, GEAR_RETRY_MS = 5000, REVERSE_CHECK_MS = 3000;
    private static final int GEAR_R = 2;

    private static HandlerThread thread;
    private static Handler bg;
    private static Context app;
    private static volatile String text = "telecamera originale non ancora controllata";
    private static int lastGear = Integer.MIN_VALUE;
    private static long reverseSeq;
    private static int noCamCount;

    private OrigCamera() {}

    /** Stato letto dell'app originale. */
    public static final class State {
        public final boolean installed, appOff;
        public final int appSetting;
        public final List<ComponentName> off = new ArrayList<>();
        public final List<String> offDesc = new ArrayList<>();
        public String note = "";

        State(boolean installed, boolean appOff, int appSetting) {
            this.installed = installed;
            this.appOff = appOff;
            this.appSetting = appSetting;
        }

        public boolean ok() {
            return installed && !appOff && off.isEmpty();
        }

        /** "attiva", "assente" oppure "SPENTA (<cosa>)". */
        public String describe() {
            if (!installed) return "telecamera originale assente" + note;
            if (ok()) return "telecamera originale attiva";
            StringBuilder b = new StringBuilder();
            if (appOff) b.append("app disattivata (").append(settingName(appSetting)).append(')');
            if (!offDesc.isEmpty()) {
                if (b.length() > 0) b.append("; ");
                b.append(offDesc.size() == 1 ? "componente spento: " : offDesc.size() + " componenti spenti: ");
                for (int i = 0; i < offDesc.size(); i++) b.append(i == 0 ? "" : ", ").append(offDesc.get(i));
            }
            return "telecamera originale SPENTA (" + b + ")";
        }
    }

    public static String settingName(int s) {
        switch (s) {
            case PackageManager.COMPONENT_ENABLED_STATE_DEFAULT: return "predefinito";
            case PackageManager.COMPONENT_ENABLED_STATE_ENABLED: return "attivato";
            case PackageManager.COMPONENT_ENABLED_STATE_DISABLED: return "disattivato";
            case PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER: return "disattivato dall'utente";
            case PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED: return "disattivato fino all'uso";
            default: return "stato " + s;
        }
    }

    private static boolean isOff(int s) {
        return s == PackageManager.COMPONENT_ENABLED_STATE_DISABLED || s == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
                || s == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED;
    }

    private static String shortName(String cls) {
        if (cls.startsWith(PKG + ".")) return cls.substring(PKG.length());
        return cls;
    }

    /** Legge lo stato dell'app originale e di tutti i suoi componenti (non cambia niente). */
    public static State read(Context c) {
        PackageManager pm = c.getPackageManager();
        PackageInfo pi;
        try {
            pi = pm.getPackageInfo(PKG, GET_ALL);
        } catch (Exception e) {
            State s = new State(false, false, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT);
            try {
                pm.getPackageInfo(PKG, PackageManager.MATCH_UNINSTALLED_PACKAGES);
                s.note = " (il pacchetto c'è ma non per questo utente: nascosto o disinstallato per l'utente)";
            } catch (Exception ignored) {
            }
            return s;
        }
        int as = PackageManager.COMPONENT_ENABLED_STATE_DEFAULT;
        try {
            as = pm.getApplicationEnabledSetting(PKG);
        } catch (Exception ignored) {
        }
        State s = new State(true, isOff(as), as);
        for (ComponentInfo[] group : new ComponentInfo[][]{pi.activities, pi.services, pi.receivers, pi.providers}) {
            if (group == null) continue;
            for (ComponentInfo ci : group) {
                ComponentName cn = new ComponentName(PKG, ci.name);
                int cs;
                try {
                    cs = pm.getComponentEnabledSetting(cn);
                } catch (Exception e) {
                    continue;
                }
                if (isOff(cs)) {
                    s.off.add(cn);
                    s.offDesc.add(shortName(ci.name) + " " + settingName(cs));
                }
            }
        }
        return s;
    }

    /** Ultimo stato controllato, per la riga barra.tasto360. */
    public static String text() {
        return text;
    }

    /**
     * Controlla e, se serve e si può, riaccende l'app originale. Da un thread di lavoro. Restituisce lo stato finale.
     * why = cosa ha fatto partire il controllo (avvio, PACKAGE_REMOVED, tasto 360).
     */
    public static synchronized State check(Context c, String why) {
        State s = read(c);
        String t;
        if (!s.installed || s.ok()) {
            t = s.describe();
        } else if (Cam360.mg4Package(c) != null) {
            t = s.describe() + " · non toccata: MG4 360 installata, decide lei";
        } else {
            String err = repair(c, s);
            State after = read(c);
            if (after.ok()) t = s.describe() + " · riattivata dal launcher (" + why + ")";
            else t = s.describe() + " · non riattivabile: " + (err != null ? err : "dopo il tentativo " + after.describe());
            s = after;
        }
        text = t;
        Cam360.publish(c);
        return s;
    }

    /** Rimette a DEFAULT pacchetto e componenti spenti. Solo riaccendere. null = nessun errore. */
    private static String repair(Context c, State s) {
        PackageManager pm = c.getPackageManager();
        String err = null;
        if (s.appOff) {
            try {
                pm.setApplicationEnabledSetting(PKG, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, 0);
            } catch (Throwable e) {
                err = "app: " + e.getClass().getSimpleName() + (e.getMessage() == null ? "" : " " + e.getMessage());
            }
        }
        for (ComponentName cn : s.off) {
            try {
                pm.setComponentEnabledSetting(cn, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, PackageManager.DONT_KILL_APP);
            } catch (Throwable e) {
                if (err == null) err = shortName(cn.getClassName()) + ": " + e.getClass().getSimpleName()
                        + (e.getMessage() == null ? "" : " " + e.getMessage());
            }
        }
        return err;
    }

    // ---- avvio, eventi dei pacchetti, retromarcia ---------------------------------------------------------------

    /** All'avvio del launcher: primo controllo e controllo della retromarcia. */
    public static synchronized void start(Context c) {
        if (thread != null) return;
        app = c.getApplicationContext();
        thread = new HandlerThread("mg4-camera");
        thread.start();
        bg = new Handler(thread.getLooper());
        bg.post(() -> check(app, "avvio"));
        bg.postDelayed(gearLoop, GEAR_MS);
    }

    /** PACKAGE_REMOVED / PACKAGE_CHANGED: controllo (l'eventuale riaccensione genera un altro CHANGED, che trova tutto a posto). */
    public static void onPackageEvent(Intent i) {
        Handler h = bg;
        if (h == null || i == null) return;
        String a = i.getAction();
        String pkg = i.getData() == null ? "" : i.getData().getSchemeSpecificPart();
        boolean removed = Intent.ACTION_PACKAGE_REMOVED.equals(a);
        if (!removed && !(Intent.ACTION_PACKAGE_CHANGED.equals(a) && PKG.equals(pkg))) return;
        // durante un aggiornamento (REMOVED con EXTRA_REPLACING) l'app torna subito: niente controllo
        if (removed && i.getBooleanExtra(Intent.EXTRA_REPLACING, false)) return;
        String why = removed ? "app disinstallata" : "telecamera originale cambiata";
        h.postDelayed(() -> check(app, why), 1500);
    }

    /** Prima di aprire la 360 originale dal tasto: controllo (e riaccensione se serve). Da un thread di lavoro. */
    public static State beforeOpen(Context c) {
        return check(c, "tasto 360");
    }

    private static final Runnable gearLoop = new Runnable() {
        @Override
        public void run() {
            VehicleClient v = SelfCheck.vehicle();
            int g = v == null ? Integer.MIN_VALUE : v.readGear();
            if (g == GEAR_R && lastGear != GEAR_R) {
                final long seq = ++reverseSeq;
                bg.postDelayed(() -> reverseCheck(seq), REVERSE_CHECK_MS);
            }
            if (g != Integer.MIN_VALUE) lastGear = g;
            bg.postDelayed(this, g == Integer.MIN_VALUE ? GEAR_RETRY_MS : GEAR_MS);
        }
    };

    /** 3 s dopo l'inserimento della R: se è ancora R e davanti non c'è una telecamera, una riga di log. */
    private static void reverseCheck(long seq) {
        if (seq != reverseSeq || lastGear != GEAR_R) return;
        String top = StartGuard.topPackage(app);
        if (isAnyCamera(app, top)) return;
        noCamCount++;
        Diag.put("retro.nessunaTelecamera", "marcia " + lastGear + " (R) da 3 s · davanti " + (top == null ? "non leggibile" : top)
                + " · " + read(app).describe() + " · MG4 360 " + (Cam360.mg4Package(app) != null ? "installata" : "assente")
                + " · volta " + noCamCount);
    }

    /** True se pkg è una telecamera: l'originale, la retrocamera di sistema, MG4 360 o l'app scelta per il tasto 360. */
    public static boolean isAnyCamera(Context c, String pkg) {
        if (pkg == null) return false;
        if (RetroReturn.isCamera(pkg) || PKG.equals(pkg) || pkg.equals(Cam360.mg4Package(c))) return true;
        String cam = new Prefs(c).cam360();
        return cam.startsWith(Prefs.CAM_APP) && pkg.equals(cam.substring(Prefs.CAM_APP.length()));
    }

    /** Thread di lavoro della telecamera (null prima dell'avvio). */
    public static Handler worker() {
        return bg;
    }
}
