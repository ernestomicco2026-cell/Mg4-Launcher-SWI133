// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
package com.mg4.launcher.svc;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * 1.0.1: leva delle frecce come avviso dell'auto (idea della telecamera degli indicatori: lukeet332). Riscritta da zero
 * con codice nostro al posto della vecchia LampEvents; per chi usa l'auto non cambia niente.
 * <p>
 * Come funziona: ci si collega al servizio dell'auto (android.car.Car, presente nel firmware ma non nell'SDK pubblico,
 * per questo tutto passa dalla riflessione), si prende il gestore delle luci («lamp») e gli si dà un ascoltatore. Quando
 * cambia la proprietà della leva ({@link #LEVA}) il valore arriva sul thread principale a chi ha chiamato
 * {@link #ascolta}. 1.0.5: possono ascoltare insieme la telecamera delle frecce e la figura dell'auto, con un solo
 * collegamento; il servizio dell'auto si lascia quando non ascolta più nessuno. Se qualcosa manca si scrive
 * indicatore.eventi e {@link com.mg4.launcher.ui.IndicatorCam} continua
 * con la lettura lenta della proprietà di sistema.
 */
public final class LevaFrecce {

    /** Proprietà dell'auto con la posizione della leva delle frecce (CarLampManager). */
    public static final int LEVA = 0x21409326;

    /** Chi riceve il valore della leva (sul thread principale). */
    public interface Ricevitore {
        void leva(int valore);

        /** 1.0.5: gli avvisi arrivano (ascoltatore registrato), sul thread principale. */
        default void pronta() {}

        /** 1.0.5: collegamento con il servizio dell'auto perso, sul thread principale. */
        default void persa() {}
    }

    /** Collegamento in corso: tutto quello che serve per staccarsi. Uno solo alla volta. */
    private static final class Collegamento {
        Object auto, gestore, ascoltatore;
        Class<?> tipoAscoltatore;
        boolean registrato, fallito;
    }

    private static final Handler PRINCIPALE = new Handler(Looper.getMainLooper());
    private static Collegamento attuale;
    private static final java.util.ArrayList<Ricevitore> RICEVITORI = new java.util.ArrayList<>();

    private LevaFrecce() {}

    /** Inizia ad ascoltare la leva (se non lo si fa già) e manda i valori a r. */
    public static void ascolta(Context c, Ricevitore r) {
        Collegamento nuovo, vecchio;
        synchronized (LevaFrecce.class) {
            if (!RICEVITORI.contains(r)) RICEVITORI.add(r);
            vecchio = attuale;
            if (vecchio != null && !vecchio.fallito) return;
            nuovo = new Collegamento();
            attuale = nuovo;
        }
        if (vecchio != null) stacca(vecchio);   // non era riuscito: si riprova da capo, mai due collegamenti
        Context app = c.getApplicationContext();
        Thread t = new Thread(() -> collega(app, nuovo), "mg4-leva-frecce");
        t.setDaemon(true);
        t.start();
    }

    /** r smette di ascoltare; il servizio dell'auto si lascia solo se non ascolta più nessuno. */
    public static void smetti(Ricevitore r) {
        Collegamento vecchio;
        synchronized (LevaFrecce.class) {
            RICEVITORI.remove(r);
            if (!RICEVITORI.isEmpty()) return;
            vecchio = attuale;
            attuale = null;
        }
        if (vecchio != null) stacca(vecchio);
    }

    /** true se gli avvisi della leva arrivano davvero (ascoltatore registrato). */
    public static boolean attiva() {
        synchronized (LevaFrecce.class) {
            return attuale != null && attuale.registrato;
        }
    }

    private static boolean ancoraValido(Collegamento k) {
        synchronized (LevaFrecce.class) {
            return attuale == k;
        }
    }

    // ---- collegamento --------------------------------------------------------------------------------------------

    private static void collega(Context app, Collegamento k) {
        try {
            Class<?> car = Class.forName("android.car.Car");
            ServiceConnection quando = new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName n, IBinder b) {
                    registra(k);
                }

                @Override
                public void onServiceDisconnected(ComponentName n) {
                    synchronized (LevaFrecce.class) {
                        k.registrato = false;
                    }
                    Diag.put("indicatore.eventi", "servizio dell'auto scollegato · fallback polling");
                    avvisa(k, Ricevitore::persa);
                }
            };
            Object auto = metodo(car, "createCar", Context.class, ServiceConnection.class).invoke(null, app, quando);
            if (auto == null) throw new IllegalStateException("createCar ha restituito null");
            synchronized (LevaFrecce.class) {
                k.auto = auto;
            }
            if (!ancoraValido(k)) {
                stacca(k);
                return;
            }
            metodo(car, "connect").invoke(auto);
        } catch (Throwable e) {
            synchronized (LevaFrecce.class) {
                k.fallito = true;
            }
            Diag.put("indicatore.eventi", "non disponibile · " + motivo(e) + " · fallback polling");
        }
    }

    private static void registra(Collegamento k) {
        Object auto;
        synchronized (LevaFrecce.class) {
            if (attuale != k || k.registrato) return;
            auto = k.auto;
        }
        if (auto == null) return;
        try {
            Object gestore = metodo(auto.getClass(), "getCarManager", String.class).invoke(auto, "lamp");
            if (gestore == null) throw new IllegalStateException("gestore delle luci assente");
            Class<?> tipo = Class.forName("android.car.hardware.CarLampManager$CarLampEventCallback");
            Object ascoltatore = Proxy.newProxyInstance(tipo.getClassLoader(), new Class<?>[]{tipo}, new Ascolto(k));
            metodo(gestore.getClass(), "registerCallback", tipo).invoke(gestore, ascoltatore);
            synchronized (LevaFrecce.class) {
                k.gestore = gestore;
                k.ascoltatore = ascoltatore;
                k.tipoAscoltatore = tipo;
                k.registrato = attuale == k;
            }
            if (!ancoraValido(k)) {
                stacca(k);
                return;
            }
            Diag.put("indicatore.eventi", "registrato · CarLampManager 0x" + Integer.toHexString(LEVA));
            avvisa(k, Ricevitore::pronta);
        } catch (Throwable e) {
            synchronized (LevaFrecce.class) {
                k.fallito = true;
            }
            Diag.put("indicatore.eventi", "non disponibile · " + motivo(e) + " · fallback polling");
        }
    }

    /** Toglie l'ascoltatore e chiude il collegamento; ogni errore qui si ignora (si sta comunque lasciando). */
    private static void stacca(Collegamento k) {
        Object gestore, ascoltatore, auto;
        Class<?> tipo;
        synchronized (LevaFrecce.class) {
            gestore = k.gestore;
            ascoltatore = k.ascoltatore;
            tipo = k.tipoAscoltatore;
            auto = k.auto;
            k.gestore = k.ascoltatore = k.auto = null;
            k.registrato = false;
        }
        if (gestore != null && ascoltatore != null && tipo != null) {
            try {
                metodo(gestore.getClass(), "unregisterCallback", tipo).invoke(gestore, ascoltatore);
            } catch (Throwable ignored) {
                // il servizio potrebbe essere già andato via
            }
        }
        if (auto != null) {
            try {
                metodo(auto.getClass(), "disconnect").invoke(auto);
            } catch (Throwable ignored) {
                // idem
            }
        }
    }

    // ---- avvisi dell'auto ----------------------------------------------------------------------------------------

    /** Riceve le chiamate del gestore delle luci; tiene solo i cambi della leva delle frecce. */
    private static final class Ascolto implements InvocationHandler {
        private final Collegamento k;

        Ascolto(Collegamento k) {
            this.k = k;
        }

        @Override
        public Object invoke(Object self, Method m, Object[] a) throws Throwable {
            String nome = m.getName();
            if (m.getDeclaringClass() == Object.class) {
                if ("equals".equals(nome)) return a != null && a.length == 1 && a[0] == self;
                if ("hashCode".equals(nome)) return System.identityHashCode(self);
                return "LevaFrecce.Ascolto";
            }
            if (!"onChangeEvent".equals(nome) || a == null || a.length == 0 || a[0] == null) return null;
            Object evento = a[0];
            Object id = evento.getClass().getMethod("getPropertyId").invoke(evento);
            if (!(id instanceof Integer) || (Integer) id != LEVA) return null;
            Object valore = evento.getClass().getMethod("getValue").invoke(evento);
            if (valore instanceof Integer) consegna(k, (Integer) valore);
            return null;
        }
    }

    private static void consegna(Collegamento k, int valore) {
        avvisa(k, r -> r.leva(valore));
    }

    /** Sul thread principale, a chi ascolta in quel momento; gli avvisi di un collegamento già lasciato si buttano. */
    private static void avvisa(Collegamento k, java.util.function.Consumer<Ricevitore> cosa) {
        PRINCIPALE.post(() -> {
            java.util.List<Ricevitore> chi;
            synchronized (LevaFrecce.class) {
                if (attuale != k) return;
                chi = new java.util.ArrayList<>(RICEVITORI);
            }
            for (Ricevitore r : chi) cosa.accept(r);
        });
    }

    // ---- aiuti ---------------------------------------------------------------------------------------------------

    private static Method metodo(Class<?> c, String nome, Class<?>... tipi) throws NoSuchMethodException {
        return c.getMethod(nome, tipi);
    }

    /** Motivo leggibile di un errore (senza l'involucro della riflessione), al massimo 80 caratteri di messaggio. */
    private static String motivo(Throwable e) {
        Throwable x = e;
        while (x instanceof InvocationTargetException && x.getCause() != null) x = x.getCause();
        String m = x.getMessage();
        if (m == null || m.isEmpty()) return x.getClass().getSimpleName();
        return x.getClass().getSimpleName() + " (" + (m.length() > 80 ? m.substring(0, 80) : m) + ")";
    }
}
