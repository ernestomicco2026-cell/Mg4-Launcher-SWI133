# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
"""1.0.4 correttiva: levetta e volume, grafico, titoli turchi, gomme in marcia, fari, copertine USB."""
import os
import unittest

from javarun import ROOT, run


class V104Test(unittest.TestCase):
    def test_levetta(self):
        code, out = run(["com/mg4/launcher/svc/LeverRoute.java", "com/mg4/launcher/svc/V104LeverCheck.java"], "com.mg4.launcher.svc.V104LeverCheck")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_punti_2_3_5_6_7(self):
        code, out = run(["com/mg4/launcher/svc/ConsumptionCore.java", "com/mg4/launcher/svc/TurkishTitles.java", "com/mg4/launcher/svc/GommeGiro.java",
                         "com/mg4/launcher/svc/GommeTemp.java", "com/mg4/launcher/svc/LuciFigura.java", "com/mg4/launcher/svc/CoverSource.java",
                         "com/mg4/launcher/svc/V104Check.java"], "com.mg4.launcher.svc.V104Check")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_nessuna_vecchia_tabella(self):
        """Nel progetto 297/298 non sono più avanti/indietro."""
        bad = []
        for base in ("app", "tests"):
            for d, _, fs in os.walk(os.path.join(ROOT, base)):
                for f in fs:
                    if not f.endswith(".java"):
                        continue
                    with open(os.path.join(d, f), encoding="utf-8", errors="ignore") as fh:
                        for i, line in enumerate(fh, 1):
                            if ("297" in line or "298" in line) and ("avanti" in line or "indietro" in line) and "1.0.4" not in line \
                                    and "Nella 1.0.3" not in line and "volume" not in line:
                                bad.append("%s:%d" % (f, i))
        self.assertEqual(bad, [], bad)


if __name__ == "__main__":
    unittest.main()
