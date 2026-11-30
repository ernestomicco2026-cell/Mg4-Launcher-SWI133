package com.mg4.launcher.ui;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import com.mg4.launcher.svc.Diag;
import com.mg4.launcher.svc.OrigCamera;

/**
 * 1.0.0: cosa apre il tasto 360 della barra. Scelte: 360 originale (predefinito), MG4 360 (solo se installata),
 * un'altra app installata, nascosto. Se l'auto non ha la telecamera 360 il predefinito è "nascosto".
 */
public final class Cam360 {
    public static final String ORIG_PKG = "com.saicmotor.hmi.aroundview";
    public static final String ORIG_CLS = "com.saicmotor.hmi.aroundview.AVMActivity";

    public static final int ORIGINAL = 0, MG4 = 1, APP = 2, HIDDEN = 3;

    /** Cosa fare: tipo, pacchetto e attività da aprire (cls null = attività principale del pacchetto). */
    public static final class Target {
        public final int kind;
        public final String pkg, cls, label;

        Target(int kind, String pkg, String cls, String label) {
            this.kind = kind;
            this.pkg = pkg;
            this.cls = cls;
            this.label = label;
        }
    }

    private static String lastDiag = "", lastChoice = "scelta non ancora letta";

    private Cam360() {}

    /** True se c'è l'app originale della telecamera 360 (l'auto ha la telecamera). */
    public static boolean hasOriginal(Context c) {
        return installed(c, ORIG_PKG);
    }

    /** Pacchetto di MG4 360 se installata (com.mg4.* con "360" nel nome o nell'etichetta), altrimenti null. */
    public static String mg4Package(Context c) {
        PackageManager pm = c.getPackageManager();
        try {
            Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            for (ResolveInfo ri : pm.queryIntentActivities(q, 0)) {
                String pkg = ri.activityInfo.packageName;
                if (!pkg.startsWith("com.mg4.") || pkg.equals(c.getPackageName())) continue;
                String label = String.valueOf(ri.loadLabel(pm));
                if (pkg.contains("360") || label.contains("360")) return pkg;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    static boolean installed(Context c, String pkg) {
        try {
            c.getPackageManager().getPackageInfo(pkg, 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static boolean launchable(Context c, String pkg) {
        try {
            return c.getPackageManager().getLaunchIntentForPackage(pkg) != null;
        } catch (Exception e) {
            return false;
        }
    }

    static String label(Context c, String pkg) {
        try {
            PackageManager pm = c.getPackageManager();
            return String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)));
        } catch (Exception e) {
            return pkg;
        }
    }

    /** Scelta effettiva; se l'app scelta non c'è più si torna al predefinito (e lo si scrive nella diagnostica). */
    public static Target resolve(Context c, Prefs p) {
        String v = p.cam360();
        boolean orig = hasOriginal(c);
        Target t;
        String note = "";
        if (Prefs.CAM_HIDDEN.equals(v)) {
            t = new Target(HIDDEN, null, null, "");
        } else if (Prefs.CAM_MG4.equals(v)) {
            String pkg = mg4Package(c);
            if (pkg != null) t = new Target(MG4, pkg, null, label(c, pkg));
            else {
                t = def(orig);
                note = " (MG4 360 non installata: predefinito)";
            }
        } else if (v.startsWith(Prefs.CAM_APP)) {
            String pkg = v.substring(Prefs.CAM_APP.length());
            // 1.0.3: se l'app scelta non c'è più (o non si può aprire) torna il tasto predefinito, senza crash
            if (!pkg.isEmpty() && installed(c, pkg) && launchable(c, pkg)) t = new Target(APP, pkg, null, label(c, pkg));
            else {
                t = def(orig);
                note = " (" + (pkg.isEmpty() ? "app vuota" : pkg) + " non installata o non apribile: predefinito)";
            }
        } else if (Prefs.CAM_ORIGINAL.equals(v)) {
            t = orig ? new Target(ORIGINAL, ORIG_PKG, ORIG_CLS, "") : def(false);
            if (!orig) note = " (360 originale assente: nascosto)";
        } else {
            t = def(orig);
        }
        String kind = t.kind == ORIGINAL ? "360 originale" : t.kind == MG4 ? "MG4 360 " + t.pkg
                : t.kind == APP ? "app " + t.pkg : "nascosto";
        lastChoice = "scelta " + (v.isEmpty() ? "predefinita" : v) + " → " + kind + note;
        publish(c);
        return t;
    }

    /**
     * 0.3.9: riga barra.tasto360 con lo stato VERO dell'app originale ("attiva" oppure "SPENTA (<cosa>)", poi
     * "riattivata dal launcher" o "non riattivabile: <errore>"), dall'ultimo controllo di OrigCamera.
     */
    public static synchronized void publish(Context c) {
        String d = lastChoice + " · " + OrigCamera.text() + " · MG4 360 " + (mg4Package(c) != null ? "installata" : "assente");
        if (!d.equals(lastDiag)) {
            lastDiag = d;
            Diag.put("barra.tasto360", d);
        }
    }

    /** Per aprire un'attività (MainActivity.launch). */
    public interface Opener {
        void open(String pkg, String cls);
    }

    private static final long CHECK_MS = 3000;
    private static int presses;

    /**
     * 0.3.9: tasto 360 premuto. Originale: prima il controllo (e la riaccensione se MG4 360 non c'è), poi si apre.
     * MG4 360: si apre; se dopo 3 s non è davanti si apre l'originale. Una riga tasto360.premuto con cosa si è aperto
     * e l'esito (cosa c'è davanti dopo 3 s). Dal thread principale.
     */
    public static void press(Context c, Target t, Opener op) {
        Context app = c.getApplicationContext();
        android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        android.os.Handler bg = OrigCamera.worker();
        final int n = ++presses;
        if (t.kind == ORIGINAL) {
            Runnable work = () -> {
                OrigCamera.beforeOpen(app);
                String st = OrigCamera.text();
                main.post(() -> {
                    op.open(ORIG_PKG, ORIG_CLS);
                    main.postDelayed(() -> result(app, n, "360 originale (" + st + ")", ORIG_PKG), CHECK_MS);
                });
            };
            if (bg != null) bg.post(work);
            else work.run();
        } else if (t.kind == MG4) {
            op.open(t.pkg, t.cls);
            main.postDelayed(() -> {
                String top = top(app);
                if (t.pkg.equals(top)) {
                    Diag.put("tasto360.premuto", "MG4 360 " + t.pkg + " · davanti dopo 3 s: sì · pressione " + n);
                    return;
                }
                String head = "MG4 360 " + t.pkg + " · non davanti dopo 3 s (davanti " + (top == null ? "non leggibile" : top) + ")";
                if (!hasOriginal(app)) {
                    Diag.put("tasto360.premuto", head + " · 360 originale assente · pressione " + n);
                    return;
                }
                op.open(ORIG_PKG, ORIG_CLS);
                main.postDelayed(() -> result(app, n, head + " → aperta la 360 originale", ORIG_PKG), CHECK_MS);
            }, CHECK_MS);
        } else if (t.kind == APP) {
            op.open(t.pkg, t.cls);
            main.postDelayed(() -> result(app, n, "app " + t.pkg, t.pkg), CHECK_MS);
        }
    }

    private static void result(Context c, int n, String what, String pkg) {
        String top = top(c);
        boolean ok = pkg.equals(top) || (ORIG_PKG.equals(pkg) && com.mg4.launcher.svc.RetroReturn.isCamera(top));
        Diag.put("tasto360.premuto", what + " · davanti dopo 3 s: " + (ok ? "sì" : "no (" + (top == null ? "non leggibile" : top) + ")")
                + " · pressione " + n);
    }

    /** App davanti sullo schermo centrale (null se non leggibile). */
    private static String top(Context c) {
        try {
            return com.mg4.launcher.svc.StartGuard.topPackage(c);
        } catch (Throwable e) {
            return null;
        }
    }

    private static Target def(boolean orig) {
        return orig ? new Target(ORIGINAL, ORIG_PKG, ORIG_CLS, "") : new Target(HIDDEN, null, null, "");
    }
}
