# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
"""1.0.1: scelta dei tasti Guida, regola dei margini, conteggio retroAvvio per versione, confronto delle stazioni
(homeRadio) e riga di licenza SPDX in cima a ogni file di codice."""
import os
import re
import subprocess
import unittest

from javarun import ROOT, run

SPDX = "SPDX-License-Identifier: GPL-3.0-or-later"
# File di terzi o generati, esclusi dal controllo SPDX (tengono la loro intestazione e licenza). Oggi nessuno:
# licenses/ contiene solo testi, LogConfig.java si genera in build/ e non sta nel repository.
EXCLUDE = set()


class V101Test(unittest.TestCase):
    def test_guida_e_margini(self):
        code, out = run(["com/mg4/launcher/ui/GuidaChoice.java", "com/mg4/launcher/ui/HomeMargins.java",
                         "com/mg4/launcher/ui/V101UiCheck.java"], "com.mg4.launcher.ui.V101UiCheck")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_retro_e_radio(self):
        code, out = run(["com/mg4/launcher/svc/RetroAvvioConto.java", "com/mg4/launcher/svc/StationCompare.java",
                         "com/mg4/launcher/svc/V101Check.java"], "com.mg4.launcher.svc.V101Check")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_spdx(self):
        files = subprocess.run(["git", "ls-files", "-co", "--exclude-standard"], cwd=ROOT, capture_output=True, text=True).stdout.split("\n")
        missing = []
        for f in files:
            if not re.search(r"\.(java|kt|py|sh)$", f) or f in EXCLUDE:
                continue
            with open(os.path.join(ROOT, f), encoding="utf-8") as h:
                head = [next(h, "") for _ in range(4)]
            if not any(SPDX in l for l in head):
                missing.append(f)
        self.assertEqual(missing, [], "senza riga SPDX")

    def test_nessun_nome_e_cognome(self):
        """Regola di Ernesto: mai nome e cognome nell'app, nel codice, nei testi e nel README (al massimo l'account GitHub
        ernestomicco2026-cell). Esclusi CLAUDE.md (nomina chi decide) e LICENSE (testo originale della GPL)."""
        files = subprocess.run(["git", "ls-files", "-co", "--exclude-standard"], cwd=ROOT, capture_output=True, text=True).stdout.split("\n")
        found = []
        for f in files:
            if not f or f in ("CLAUDE.md", "LICENSE") or not re.search(r"\.(java|kt|py|sh|xml|md|txt|json)$", f):
                continue
            try:
                with open(os.path.join(ROOT, f), encoding="utf-8") as h:
                    if re.search(r"ernesto\s+micco", h.read(), re.IGNORECASE):
                        found.append(f)
            except (UnicodeDecodeError, FileNotFoundError):
                continue
        self.assertEqual(found, [], "nome e cognome trovati")

    def test_licenza_nell_apk(self):
        self.assertTrue(os.path.isfile(os.path.join(ROOT, "LICENSE")))
        with open(os.path.join(ROOT, "build.sh"), encoding="utf-8") as h:
            self.assertIn('cp "$ROOT/LICENSE" "$OUT/assets/LICENSE"', h.read())


if __name__ == "__main__":
    unittest.main()
