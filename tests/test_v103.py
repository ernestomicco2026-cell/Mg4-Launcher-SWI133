# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
"""1.0.3: levetta, loghi, controlli rimandati, officina comune, grafico dei consumi, elenco USB, tocchi vicini;
nessuna traccia del simulatore (solo banco) nel repository."""
import os
import re
import unittest

from javarun import ROOT, run


class V103Test(unittest.TestCase):
    def test_logica(self):
        code, out = run(["com/mg4/launcher/svc/LeverRoute.java", "com/mg4/launcher/svc/LogoMatch.java", "com/mg4/launcher/svc/DabLogoRule.java",
                         "com/mg4/launcher/svc/CheckGate.java", "com/mg4/launcher/svc/OfficinaChiave.java",
                         "com/mg4/launcher/svc/ConsumptionCore.java", "com/mg4/launcher/svc/UsbWindow.java",
                         "com/mg4/launcher/svc/V103Check.java"], "com.mg4.launcher.svc.V103Check")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_tocchi_vicini(self):
        code, out = run(["com/mg4/launcher/ui/NearTap.java", "com/mg4/launcher/ui/NearTapCheck.java"], "com.mg4.launcher.ui.NearTapCheck")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_avvio_prima_dello_sblocco(self):
        code, out = run(["com/mg4/launcher/svc/LockedStart.java", "com/mg4/launcher/svc/LockedStartCheck.java"],
                        "com.mg4.launcher.svc.LockedStartCheck")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_decorazioni_feste(self):
        code, out = run(["com/mg4/launcher/svc/FestiveGuard.java", "com/mg4/launcher/svc/FestiveGuardCheck.java"],
                        "com.mg4.launcher.svc.FestiveGuardCheck")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_studi_sola_lettura(self):
        code, out = run(["com/mg4/launcher/svc/StudyTrack.java", "com/mg4/launcher/svc/StudyTrackCheck.java"], "com.mg4.launcher.svc.StudyTrackCheck")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_studi_senza_comandi(self):
        """Studi in sola lettura: nessun switchAPN2 (54) e nessuna scrittura di proprietà."""
        with open(os.path.join(ROOT, "app/java/com/mg4/launcher/svc/Studies103.java"), encoding="utf-8") as fh:
            src = fh.read()
        for bad in ("setIntProperty", "setBooleanProperty", "VPROP_SET", "TBOX_SWITCH", "54, ", "setApnAllowedState"):
            self.assertNotIn(bad, src, bad)

    def test_crash_recenti(self):
        code, out = run(["com/mg4/launcher/svc/CrashAge.java", "com/mg4/launcher/svc/CrashAgeCheck.java"], "com.mg4.launcher.svc.CrashAgeCheck")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_servizio_non_apre_preferenze_prima_dello_sblocco(self):
        """BootAccessibility: prima dello sblocco solo HomeMode.onLockedStart (osservatore), mai checkExpiry/diag."""
        with open(os.path.join(ROOT, "app/java/com/mg4/launcher/svc/BootAccessibility.java"), encoding="utf-8") as fh:
            src = fh.read()
        a = src.index("protected void onServiceConnected()")
        b = src.index("private void start()", a)
        block = src[a:b]
        locked = block[block.index("if (!StartGuard.unlocked(this)) {"):block.index("start();\n    }")]
        self.assertIn("HomeMode.onLockedStart(this)", locked)
        for bad in ("checkExpiry", "HomeMode.diag", "HomeMode.active", "new Prefs", "getSharedPreferences", "migrateOld"):
            self.assertNotIn(bad, locked, bad + " prima dello sblocco")

    def test_niente_simulatore(self):
        bad = []
        for base in ("app", "tests", "tools"):
            for d, _, fs in os.walk(os.path.join(ROOT, base)):
                for f in fs:
                    p = os.path.join(d, f)
                    if f.startswith("sim_"):
                        bad.append(p)
                    if f.endswith((".java", ".xml", ".py")) and not f.startswith("test_v103"):
                        with open(p, encoding="utf-8", errors="ignore") as fh:
                            if re.search(r"\bSim(Car|Panel)\b|com\.mg4\.launcher\.sim\b", fh.read()):
                                bad.append(p)
        self.assertEqual(bad, [], "tracce del simulatore nel repository: %s" % bad)

    def test_tema_e_collegamento_nel_manifest(self):
        with open(os.path.join(ROOT, "app/AndroidManifest.xml"), encoding="utf-8") as fh:
            m = fh.read()
        self.assertIn('android:name="mg4.tema_fonte"', m)
        self.assertIn("com.mg4.radio.permission.COLLEGAMENTO", m)


if __name__ == "__main__":
    unittest.main()
