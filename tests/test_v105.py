# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
"""1.0.5 correttiva: preferite con la levetta, frecce in marcia, riscaldamento nella Guida, arresti col nome dell'app."""
import unittest

from javarun import run


class V105Test(unittest.TestCase):
    def test_punti_1_2_3_5(self):
        code, out = run(["com/mg4/launcher/svc/LeverRoute.java", "com/mg4/launcher/svc/FrecceLogic.java", "com/mg4/launcher/svc/CrashAge.java",
                         "com/mg4/launcher/ui/GuidaChoice.java", "com/mg4/launcher/svc/V105Check.java"], "com.mg4.launcher.svc.V105Check")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)


if __name__ == "__main__":
    unittest.main()
