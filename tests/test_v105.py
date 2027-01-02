# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
"""1.0.5 correttiva: preferite con la levetta, frecce in marcia, riscaldamento nella Guida, arresti col nome dell'app."""
import os
import re
import unittest

from javarun import ROOT, run

APP = os.path.join(ROOT, "app", "java")


def sorgenti():
    for d, _, fs in os.walk(APP):
        for f in fs:
            if f.endswith(".java"):
                with open(os.path.join(d, f), encoding="utf-8") as fh:
                    yield f, fh.read()


def senza_commenti(t):
    return re.sub(r"//[^\n]*", "", re.sub(r"/\*.*?\*/", "", t, flags=re.S))


def vietati(files):
    """Chiamate vietate ai servizi dei dati: elenco vuoto = tutto a posto."""
    bad = []
    for nome, testo in files:
        t = senza_commenti(testo)
        for s in ("IGdprService", "IDataUsageService", "com.yfve.tbox", "tbox_jni", "com.saicmotor.carapi.tbox"):
            if s in t:
                bad.append("%s: servizio %s" % (nome, s))
        if nome == "DatiLogic.java":
            codici = {k: int(v) for k, v in re.findall(r"\b([TV]_[A-Z]+|HUB_SERVIZIO|EXPAND_TRAFFICO) = (\d+)", t)}
            attesi = {"HUB_SERVIZIO": 1, "T_CONNESSA": 42, "T_SEGNALE": 45, "T_RETE": 48, "T_ANTENNE": 53, "T_DATI": 55, "V_ATTIVATA": 3, "V_EXPAND": 27,
                      "EXPAND_TRAFFICO": 2}
            if codici != attesi:
                bad.append("codici cambiati: %s" % codici)
            continue
        if re.search(r"IVehicleTboxService|IVehicleAidlInterface|IExpandCallback", t):
            bad.append("%s: descrittore fuori da DatiLogic" % nome)
        if nome == "StudioDati.java":
            if len(re.findall(r"Rpc\.call\w*\(", t)) != 1 or ".transact(" in t:
                bad.append("StudioDati: chiamata che non passa da chiama()")
            for cod in re.findall(r"chiama\([^,]+, DatiLogic\.\w+, ([^,]+),", t):
                if not re.match(r"DatiLogic\.[A-Z_]+$|codice$", cod):
                    bad.append("StudioDati: codice scritto a mano " + cod)
        elif re.search(r"DatiLogic\.(TBOX|VEICOLO|HUB)\b", t):
            bad.append("%s: usa i servizi dei dati" % nome)
    return bad


class V105Test(unittest.TestCase):
    def test_punti_1_2_3_5(self):
        code, out = run(["com/mg4/launcher/svc/LeverRoute.java", "com/mg4/launcher/svc/FrecceLogic.java", "com/mg4/launcher/svc/CrashAge.java",
                         "com/mg4/launcher/ui/GuidaChoice.java", "com/mg4/launcher/svc/V105Check.java"], "com.mg4.launcher.svc.V105Check")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_studio_dati_4g(self):
        code, out = run(["com/mg4/launcher/svc/Riservato.java", "com/mg4/launcher/svc/ContatoriRete.java", "com/mg4/launcher/svc/DatiLogic.java",
                         "com/mg4/launcher/svc/V105DatiCheck.java"], "com.mg4.launcher.svc.V105DatiCheck")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_nessun_comando_vietato(self):
        files = list(sorgenti())
        self.assertEqual(vietati(files), [])
        # la prova deve accorgersi di una chiamata vietata (switchAPN2 54, getIMSI 47, IGdprService 6, setDataEnabled 3)
        for cambio in (("T_DATI = 55", "T_DATI = 54"), ("T_DATI = 55", "T_DATI = 47")):
            self.assertTrue(vietati([(n, t.replace(*cambio)) for n, t in files]), cambio)
        self.assertTrue(vietati(files + [("X.java", 'Rpc.callInt(b, "com.saicmotor.sdk.systemsettings.IGdprService", 6);')]))
        self.assertTrue(vietati(files + [("X.java", 'Rpc.callInt(b, "IDataUsageService", 3);')]))
        self.assertTrue(vietati(files + [("X.java", "Rpc.callInt(b, DatiLogic.TBOX, 70);")]))

    def test_logcat_solo_del_launcher(self):
        """Ogni lettura di logcat è del nostro processo, del registro dei crash o della patch RadioFix."""
        n = 0
        for nome, t in sorgenti():
            for m in re.finditer(r'"logcat".*?\}\)', t, flags=re.S):
                n += 1
                c = m.group(0)
                self.assertTrue('"--pid=" + android.os.Process.myPid()' in c or '"-b", "crash"' in c or '"-s", "RadioFix:*"' in c, nome + ": " + c)
        self.assertEqual(n, 3)


if __name__ == "__main__":
    unittest.main()
