# SPDX-License-Identifier: GPL-3.0-or-later
# Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi
"""1.0.2: Festa del Paese col paese dei loghi, abbinamento dei loghi (con il vero alias.txt di PT), luci sulla figura,
tasti Guida, pacchetti dei loghi coerenti con indice.json."""
import hashlib
import json
import os
import unittest
import zipfile

from javarun import ROOT, run


class V102Test(unittest.TestCase):
    def test_logica(self):
        code, out = run(["com/mg4/launcher/svc/PaeseScelta.java", "com/mg4/launcher/svc/LogoMatch.java",
                         "com/mg4/launcher/svc/LuciFigura.java", "com/mg4/launcher/svc/GuidaTasti.java", "com/mg4/launcher/svc/RadioNome.java",
                         "com/mg4/launcher/svc/V102Check.java"], "com.mg4.launcher.svc.V102Check")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_aggiunta(self):
        code, out = run(["com/mg4/launcher/svc/ClimaAria.java", "com/mg4/launcher/svc/ConsumoBarra.java", "com/mg4/launcher/svc/OfficinaChiave.java",
                         "com/mg4/launcher/svc/RetroLogic.java", "com/mg4/launcher/svc/GommeTemp.java", "com/mg4/launcher/svc/LogoMatch.java",
                         "com/mg4/launcher/svc/PausaRipresa.java", "com/mg4/launcher/svc/RiquadroVivo.java",
                         "com/mg4/launcher/svc/V102AggCheck.java"], "com.mg4.launcher.svc.V102AggCheck")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def test_memoria_tasti(self):
        code, out = run(["com/mg4/launcher/svc/HoldKey.java", "com/mg4/launcher/svc/HoldKeyCheck.java"], "com.mg4.launcher.svc.HoldKeyCheck")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)
        # nessuna chiamata della memoria dei tasti con il solo codice: il primo argomento è sempre il servizio
        import re
        src = open(os.path.join(ROOT, "app/java/com/mg4/launcher/svc/VehicleClient.java"), encoding="utf-8").read()
        bad = [m.group(0) for m in re.finditer(r"(?<![\w.])(unhold|hold|held|predicted)\(([^,()]+),", src)
               if not re.match(r"\s*(S_AC|S_CHG|S_SET|serviceOf\(|int service)", m.group(2))]
        self.assertEqual(bad, [], bad)

    def test_tasti_non_a_schermo(self):
        src = open(os.path.join(ROOT, "app/java/com/mg4/launcher/ui/TastiCheck.java"), encoding="utf-8").read()
        self.assertIn("non controllato ora", src)
        self.assertIn('!v.isShown()', src)

    def test_officina_manifest(self):
        m = open(os.path.join(ROOT, "app/AndroidManifest.xml"), encoding="utf-8").read()
        self.assertIn('android:name="mg4.officina_comune" android:value="1"', m)

    def test_guida(self):
        code, out = run(["com/mg4/launcher/ui/GuidaChoice.java", "com/mg4/launcher/ui/HomeMargins.java", "com/mg4/launcher/ui/V102UiCheck.java"],
                        "com.mg4.launcher.ui.V102UiCheck")
        print(out)
        self.assertEqual(code, 0, out)
        self.assertIn("TUTTE OK", out)

    def _alias(self, z):
        out = {}
        for line in z.read("alias.txt").decode("utf-8").splitlines():
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            k, v = line.split("=", 1)
            out[k.strip()] = v.strip()
        return out

    def test_alias_pt(self):
        with zipfile.ZipFile(os.path.join(ROOT, "loghi", "PT.zip")) as z:
            alias = self._alias(z)
            logos = {os.path.splitext(os.path.basename(n))[0] for n in z.namelist() if n.lower().endswith((".png", ".webp", ".jpg"))}
        # mapping sbagliati segnalati nella issue: spariti
        for bad in ("beatfm", "antenna2opera", "4drivejazz"):
            self.assertNotIn(bad, alias, bad)
            self.assertNotIn(bad, alias.values(), bad)
        # mapping sicuri: sigle RDS dai log e nomi pieni
        # serie di riferimento = SWI68 2.0.2 (allineamento dei 4 launcher): «antena1» non c'è più
        want = {"obsrvdor": "radioobservador", "comrcial": "radiocomercial", "tsf": "tsfradionoticias",
                "antena2": "antena2portugal", "renascenca": "radiorenascenca", "rum": "radiouniversitariauminho"}
        for k, v in want.items():
            self.assertEqual(alias.get(k), v, k)
        # ogni alias punta a un logo che c'è
        self.assertEqual([v for v in alias.values() if v not in logos], [])

    def test_loghi_come_swi68(self):
        # allineamento: loghi/ e indice.json copiati dalla SWI68 2.0.2 così come sono; l'indice deve corrispondere ai pacchetti
        import hashlib
        with open(os.path.join(ROOT, "loghi", "indice.json"), encoding="utf-8") as h:
            idx = json.load(h)
        self.assertEqual(len(idx["paesi"]), 64)
        for p in idx["paesi"]:
            data = open(os.path.join(ROOT, "loghi", p["file"]), "rb").read()
            self.assertEqual(hashlib.sha256(data).hexdigest(), p["sha256"], p["file"])
            self.assertEqual(len(data), p["dimensione"], p["file"])

    def test_indice(self):
        with open(os.path.join(ROOT, "loghi", "indice.json"), encoding="utf-8") as h:
            idx = json.load(h)
        packs = idx["paesi"]
        self.assertTrue(packs)
        for p in packs:
            path = os.path.join(ROOT, "loghi", p["file"])
            if not os.path.exists(path):
                continue
            data = open(path, "rb").read()
            self.assertEqual(hashlib.sha256(data).hexdigest(), p["sha256"], p["file"])
            self.assertEqual(len(data), p["dimensione"], p["file"])


if __name__ == "__main__":
    unittest.main()
