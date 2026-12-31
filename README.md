# MG4 Launcher — SWI133

<p align="center"><img src="docs/hero.png" alt="MG4 Launcher per l'infotainment SWI133, tema notte e giorno (simulazione) · MG4 Launcher for the SWI133 infotainment, night and day theme (mock-up)" width="100%"></p>

<p align="center">
<b>Launcher in stile Tesla per l'infotainment MG4 SWI133</b><br>
<i>Tesla-style launcher for the MG4 SWI133 infotainment</i>
</p>

<p align="center">
<a href="releases/MG4Launcher-SWI133-1.0.3.apk"><img alt="Scarica / Download 1.0.3" src="https://img.shields.io/badge/Scarica%20%2F%20Download-1.0.3-2ea44f?style=for-the-badge&logo=android&logoColor=white"></a>
<a href="https://paypal.me/ErnestoMicco?locale.x=it_IT&country.x=IT"><img alt="Sostieni il progetto con PayPal · Support the project with PayPal" src="https://img.shields.io/badge/Sostieni%20%2F%20Support-PayPal-0070BA?style=for-the-badge&logo=paypal&logoColor=white"></a> <img alt="sperimentale / experimental" src="https://img.shields.io/badge/sperimentale%20%2F%20experimental-orange?style=for-the-badge">
</p>

<p align="center">
🇮🇹 <a href="#italiano">Italiano</a> · 🇬🇧 <a href="#english">English</a> ·
<a href="#quale-versione-installare--which-version-should-i-install">Quale versione? / Which version?</a> ·
<a href="#versioni">Novità</a> / <a href="#changelog">What's new</a>
</p>

> ⚠️ **Compatibilità / Compatibility:** solo infotainment **SWI133** · only **SWI133** infotainment.
> **Versione sperimentale**: è costruita sul firmware `SWI133-29176-1300R36` e sui log degli utenti, perché non ho un'auto con questo software. Se la usi, lascia attivo l'invio dei log e scrivimi cosa non va.
> <br>**Experimental version**: built on the `SWI133-29176-1300R36` firmware and on users' logs, because I don't have a car with this software. If you use it, keep log upload on and tell me what doesn't work.

<sub>To remove the launcher, always use Settings → System → **Uninstall**, never Android's Apps menu (see [Going back to the MG home](#going-back-to-the-mg-home)).</sub>

> [!CAUTION]
> **Progetto amatoriale e non ufficiale**, non affiliato a MG Motor o SAIC Motor. Sostituisce la schermata principale
> dell'infotainment: installalo e usalo **a tuo rischio**, ad auto ferma. Può far decadere la garanzia dell'infotainment.
>
> **Hobby project, not official**, not affiliated with MG Motor or SAIC Motor. It replaces the infotainment home screen:
> install and use it **at your own risk**, with the car stopped. It may void the infotainment warranty.

---

## Schermate / Screenshots

<p align="center"><img src="docs/home-1.0.2-ricarica.gif" alt="Animazione di ricarica (simulazione) · Charging animation (mock-up)" width="100%"></p>

<table>
<tr>
<td width="50%" valign="top"><img src="docs/home-1.0.2-ricarica.png" alt="La tua MG4 in carica · Your MG4 charging" width="100%"><br>
<sub><b>La tua MG4 in carica</b> · <i>Your MG4 charging</i></sub></td>
<td width="50%" valign="top"><img src="docs/home-1.0.2-androidauto.png" alt="Android Auto e CarPlay · Android Auto and CarPlay" width="100%"><br>
<sub><b>Android Auto e CarPlay</b> · <i>Android Auto and CarPlay</i></sub></td>
</tr>
<tr>
<td width="50%" valign="top"><img src="docs/clima-1.0.2.png" alt="Menu Clima · Climate menu" width="100%"><br>
<sub><b>Menu Clima</b> · <i>Climate menu</i></sub></td>
<td width="50%" valign="top"><img src="docs/guida-1.0.2.png" alt="Menu Guida · Drive menu" width="100%"><br>
<sub><b>Menu Guida</b> · <i>Drive menu</i></sub></td>
</tr>
<tr>
<td width="50%" valign="top"><img src="docs/tendina-1.0.2.png" alt="Tendina dall'alto · Top panel" width="100%"><br>
<sub><b>Tendina dall'alto</b> · <i>Top panel</i></sub></td>
<td width="50%" valign="top"><img src="docs/home-1.0.2-temi.png" alt="Temi delle feste · Holiday themes" width="100%"><br>
<sub><b>Temi delle feste</b> · <i>Holiday themes</i></sub></td>
</tr>
<tr>
<td width="50%" valign="top"><img src="docs/home-1.0.2-margini.png" alt="Margini normali e ridotti · Normal and reduced margins" width="100%"><br>
<sub><b>Margini normali e ridotti</b> · <i>Normal and reduced margins</i></sub></td>
<td width="50%" valign="top"><img src="docs/impostazioni-1.0.2-licenza.png" alt="Impostazioni: Licenza · Settings: License" width="100%"><br>
<sub><b>Impostazioni: Licenza</b> · <i>Settings: License</i></sub></td>
</tr>
<tr>
<td width="50%" valign="top"><img src="docs/consumi-1.0.3.png" alt="Grafico dei consumi · Consumption chart" width="100%"><br>
<sub><b>Grafico dei consumi</b> · <i>Consumption chart</i></sub></td>
<td width="50%" valign="top"><img src="docs/usb-1.0.3.png" alt="Elenco dei brani USB · USB track list" width="100%"><br>
<sub><b>Elenco dei brani USB</b> · <i>USB track list</i></sub></td>
</tr>
</table>

<sub>Simulazioni della grafica, valori di esempio · Design mock-ups, example values.</sub>

---

## Quale versione installare? / Which version should I install?

I quattro launcher hanno le stesse funzioni ma **non sono intercambiabili** · The four launchers have the same features but are **not interchangeable**.

| Software | Auto / Car | Launcher |
|---|---|---|
| **SWI68 SAIC 1.0+** | MG4 | [Mg4-Launcher-SWI68](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI68) |
| **SWI69 Color Radio** | MG4 MY23 | [Mg4-Launcher-SWI69](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI69) |
| **SWI132** | MG4 MY24 | [Mg4-Launcher-SWI132](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI132) |
| **SWI133** | MG4 Luxury MY24 | **questo · this one** |

Per sapere quale hai / To find yours: `adb shell getprop ro.build.mt2712.version`. Se installi quello sbagliato, il launcher
avvisa e non si collega all'auto · If you install the wrong one, the launcher warns you and does not connect to the car.

---

## Video recensione / Video review

<a href="https://youtu.be/JKZ0N3Lr7FI"><img width="480" alt="Video recensione di MG4 Launcher su YouTube · MG4 Launcher video review on YouTube" src="https://img.youtube.com/vi/JKZ0N3Lr7FI/hqdefault.jpg" /></a>

---

## Italiano

Sostituisce la schermata principale dell'infotainment con una più chiara e con comandi grandi. L'app originale **non viene modificata**: puoi tornarci quando vuoi.

**Indice:** [Cosa fa](#cosa-fa) · [Installazione](#installazione) · [Aggiornamenti](#aggiornamenti) · [Tornare alla home MG](#tornare-alla-home-mg) · [Problemi](#segnalare-un-problema) · [Sostieni](#sostieni-il-progetto) · [Versioni](#versioni) · [Ringraziamenti](#ringraziamenti--thanks)

### Cosa fa

- **Auto e batteria:** autonomia, percentuale, orologio, temperatura esterna, pneumatici. La tua MG4 in 8 colori e con quattro cerchi, con l'animazione quando ricarichi.
- **Mappa:** indicazioni del navigatore MG, ricerca della destinazione, Casa e Lavoro, oppure Waze e Google Maps se installati.
- **Media:** radio FM/DAB con i loghi delle stazioni, USB, Bluetooth, Android Auto e CarPlay.
- **Barra in basso:** temperatura da 17 (LO) a 33 (HI), ventola, sedili e volante riscaldati, fendinebbia, telefono, 360°. Compaiono solo i comandi che l'auto ha.
- **Guida:** modalità di guida, recupero, LKA, One Pedal e profili di guida.
- **Gesti:** indietro e home dal bordo basso, tendina dall'alto, menu rapido.
- **Aspetto:** tema giorno e notte, tre dimensioni dei comandi, guida a destra o a sinistra, temi stagionali.
- **8 lingue:** italiano, inglese, spagnolo, tedesco, portoghese, francese, turco e polacco.

#### Temi stagionali

- **Natale:** 8 dicembre–6 gennaio; **Capodanno:** 31 dicembre–1 gennaio; **San Valentino:** 10–14 febbraio.
- **Carnevale:** da 52 a 47 giorni prima di Pasqua; **Pasqua:** da 3 giorni prima a 1 giorno dopo. La data di Pasqua è calcolata ogni anno.
- **Halloween:** 25–31 ottobre; **Festa del Paese:** nei giorni previsti per il Paese scelto per i loghi della radio (a mano o in automatico).

Se più temi coincidono, ne viene mostrato uno solo, con questa priorità: **Paese > Capodanno > Carnevale > San Valentino > Pasqua > Halloween > Natale**. Se il tema prioritario è disattivato, viene scelto il successivo attivo che corrisponde a quel giorno. L'opzione generale **Spento** disattiva tutti i temi.

Le impostazioni si aprono tenendo premuta l'auto.

### Installazione

**Da MG4 Store**: se nell'auto c'è già [MG4 Store](https://github.com/ernestomicco2026-cell/Store), aprilo e installa o aggiorna MG4 Launcher SWI133 da lì.

**Da chiavetta USB**
1. Scarica l'APK con il pulsante in alto e copialo su una chiavetta **FAT32** o **exFAT**.
2. Nell'auto apri un file manager e tocca l'APK.
3. Se Android lo chiede, attiva **Consenti da questa fonte**, torna indietro e tocca **Installa**.
4. Premi **Home**, scegli **MG4 Launcher** e poi **Sempre**.

**Da computer, con [adb](https://developer.android.com/tools/releases/platform-tools)**

```bash
adb install -r -f MG4Launcher-SWI133-1.0.2.apk
adb shell cmd package set-home-activity com.mg4.launcher/.MainActivity
```

Se installi più launcher, Android chiede quale usare: la tua scelta viene rispettata.

### Aggiornamenti

Il launcher controlla da solo se c'è una versione nuova. In Wi-Fi la scarica; con la connessione dati dell'auto prima chiede.
Si aggiorna anche da [MG4 Store](https://github.com/ernestomicco2026-cell/Store), già incluso, con cui installi e aggiorni anche le altre app MG4.

### Tornare alla home MG

- **Per un momento:** Impostazioni → **Apri la home originale MG**.
- **Per l'assistenza:** Impostazioni → Sistema → **Modalità officina**, per 1, 3 o 7 giorni.
- **Disinstallare:** usa sempre Impostazioni → Sistema → **Disinstalla**, mai il menu App di Android.

Se l'auto resta su «Smartphone starting», installa da chiavetta [MG4 Ripristino Home](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI68/raw/main/releases/MG4HomeRescue-1.0.apk) e aprila: riaccende la home originale.

#### Se l'auto resta bloccata sul logo MG

Procedura di recupero scoperta e condivisa da **[Skittle6938](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI69/issues/15)** (autore di MG4Dash), che ringraziamo. Serve una **tastiera USB con il tasto multimediale Volume giù**.

1. Collega la tastiera alla porta **USB-A** (quella grande e rettangolare). L'infotainment ignora le lettere: funziona solo il tasto Volume giù della tastiera, non quelli dell'auto.
2. Riavvia lo schermo tenendo premuto il tasto **Home**.
3. Appena riparte, durante l'avvio, premi **Volume giù** sulla tastiera: su un'auto è servito premerlo velocemente più volte per circa 30 secondi, su un'altra tenerlo premuto. Se il tasto è condiviso con un'altra funzione (spesso F2 o F3), tieni premuto anche **Fn**.
4. L'infotainment parte in **modalità provvisoria** (scritta «Safe mode» in basso a sinistra). In questo passaggio non viene cancellato niente.
5. Apri le impostazioni di Android come per installare le app e scegli di nuovo un launcher come home, oppure disinstalla quello che dà problemi. In alternativa puoi fare il ripristino dei dati di fabbrica, che però **cancella tutto**.
6. Riavvia l'auto normalmente.

### Segnalare un problema

Apri una [segnalazione](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI133/issues) e scrivi quando è successo. Se puoi, prima tocca **Salva log** in
Impostazioni → Sistema → Prove e diagnostica. Il launcher invia log tecnici senza dati personali; l'invio si spegne nella stessa pagina.

### Sostieni il progetto

MG4 Launcher è e resterà **gratuito**. Se ti è utile puoi lasciare un'offerta **volontaria**, senza importo minimo: anche
**2 €** sono un aiuto prezioso. Lo sono anche una stella al repository o una segnalazione. Grazie!

[![Offrimi un caffè con PayPal](https://img.shields.io/badge/Offrimi%20un%20caff%C3%A8-PayPal-0070BA?style=for-the-badge&logo=paypal&logoColor=white)](https://paypal.me/ErnestoMicco?locale.x=it_IT&country.x=IT)

### Versioni

#### 1.0.3
Novità
- Grafico dei consumi, spento di serie: in Impostazioni › Home scegli se vederlo nella scheda «Consumi» (accanto a Mappa e Media), nel riquadro dell'auto o nel pannello Media. Mostra i kWh/100 km degli ultimi 10 minuti su una scala fissa da −10 a 30; sotto lo zero, in verde, l'energia recuperata in frenata. Sotto il grafico la media dall'accensione. Riparte da zero a ogni accensione. Idea e prima versione di rocchellid
- Musica USB: a destra l'elenco dei brani (fino a 500, attorno a quello in onda); tocca un brano per sentirlo
- Barra in basso: nuova scelta «Musica nella barra in basso», Sempre (di serie) o Solo se non è già nella home. Con la seconda, quando la musica è nel pannello Media o sotto la mappa, il mini-player sparisce e i tasti del clima si distribuiscono su tutta la barra
- Levetta del volante con la radio: se dopo mezzo secondo l'auto non ha cambiato stazione, il launcher passa alla preferita successiva (o alla stazione successiva dell'elenco, se non ci sono preferite). In chiamata, in retromarcia e con Android Auto o CarPlay non fa niente. Un comando per ogni pressione, anche tenendo premuto
- Collegamento con MG4 Radio: se è installata, stazione, preferite e loghi arrivano da lì e i comandi passano a MG4 Radio. Se MG4 Radio non risponde entro 5 secondi, il launcher fa da solo come prima
- Modalità officina comune a tutte le app MG4: si attiva e si termina dalle impostazioni del launcher o da MG4 Store, e vale per tutte le app finché non scade
- Il launcher scrive per le altre app MG4 se è giorno o notte (tema scelto)

Correzioni
- Loghi della radio: parole come «Radio», «FM», «The», «Hits» non bastano più per abbinare un logo («Radio TEDDY» non prende il logo di un'altra «Radio»); il «#» davanti ai nomi DAB non conta; il logo DAB si salva solo se due letture di fila danno la stessa immagine; «Aggiorna» svuota anche i loghi delle stazioni ricevuti
- Menu Clima: un tocco su volante o sedili entro 0,4 secondi dal tocco su un altro di questi tasti viene ignorato (due tasti presi insieme con un dito)
- Corretto un arresto del launcher con la prova del tema di Halloween.
- Diagnostica: niente più ✗ sbagliate per il nome della radio e per i tasti quando l'orologio dell'auto non è ancora giusto all'avvio: dopo 2 minuti la riga dice «non controllato»; nuove righe per grafico, elenco USB, barra, levetta, MG4 Radio, officina e tema

Versioni precedenti: [`CHANGELOG.md`](CHANGELOG.md).

---

## English

It replaces the infotainment home screen with a clearer one and large controls. The original app is **not modified**: you can go back whenever you want.

**Contents:** [Features](#features) · [Installation](#installation) · [Updates](#updates) · [Going back](#going-back-to-the-mg-home) · [Problems](#reporting-a-problem) · [Support](#support-the-project) · [Changelog](#changelog) · [Thanks](#ringraziamenti--thanks)

### Features

- **Car and battery:** range, percentage, clock, outside temperature, tyres. Your MG4 in 8 colours and with four wheel designs, animated while charging.
- **Map:** MG navigator directions, destination search, Home and Work, or Waze and Google Maps if installed.
- **Media:** FM/DAB radio with station logos, USB, Bluetooth, Android Auto and CarPlay.
- **Bottom bar:** temperature from 17 (LO) to 33 (HI), fan, heated seats and steering wheel, fog lights, phone, 360°. Only the controls your car has are shown.
- **Driving:** drive modes, regeneration, LKA, One Pedal and driving profiles.
- **Gestures:** back and home from the bottom edge, top panel, quick menu.
- **Appearance:** day and night theme, three control sizes, right- or left-hand drive, seasonal themes.
- **8 languages:** Italian, English, Spanish, German, Portuguese, French, Turkish and Polish.

#### Seasonal themes

- **Christmas:** December 8–January 6; **New Year:** December 31–January 1; **Valentine's Day:** February 10–14.
- **Carnival:** from 52 to 47 days before Easter; **Easter:** from 3 days before to 1 day after Easter. Easter's date is calculated each year.
- **Halloween:** October 25–31; **Country holiday:** on the date(s) for the country chosen for the radio logos (by hand or automatically).

When periods overlap, only one theme is shown, in this priority order: **Country > New Year > Carnival > Valentine's Day > Easter > Halloween > Christmas**. If the highest-priority theme is disabled, the next enabled theme matching that day is used. The global **Off** option disables all themes.

Press and hold the car to open the settings.

### Installation

**From MG4 Store**: if [MG4 Store](https://github.com/ernestomicco2026-cell/Store) is already in the car, open it and install or update MG4 Launcher SWI133 from there.

**From a USB stick**
1. Download the APK with the button at the top and copy it to a **FAT32** or **exFAT** stick.
2. In the car, open a file manager and tap the APK.
3. If Android asks, enable **Allow from this source**, go back and tap **Install**.
4. Press **Home**, choose **MG4 Launcher** and then **Always**.

**From a computer, with [adb](https://developer.android.com/tools/releases/platform-tools)**

```bash
adb install -r -f MG4Launcher-SWI133-1.0.2.apk
adb shell cmd package set-home-activity com.mg4.launcher/.MainActivity
```

If you install more than one launcher, Android asks which one to use: your choice is respected.

### Updates

The launcher checks for new versions by itself. On Wi-Fi it downloads them; on the car's mobile data it asks first.
It also updates from [MG4 Store](https://github.com/ernestomicco2026-cell/Store), already included, which installs and updates the other MG4 apps too.

### Going back to the MG home

- **For a moment:** Settings → **Open the original MG home**.
- **For the workshop:** Settings → System → **Workshop mode**, for 1, 3 or 7 days.
- **Uninstalling:** always use Settings → System → **Uninstall**, never the Android Apps menu.

If the car stays on "Smartphone starting", install [MG4 Ripristino Home](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI68/raw/main/releases/MG4HomeRescue-1.0.apk) from a USB stick and open it: it turns the original home back on.

#### If the car is stuck on the MG logo

Recovery procedure discovered and shared by **[Skittle6938](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI69/issues/15)** (author of MG4Dash), with our thanks. You need a **USB keyboard with a Volume down media key**.

1. Plug the keyboard into the **USB-A** port (the larger, rectangular one). The head unit ignores the letter keys: only the keyboard's Volume down key works, not the car's volume buttons.
2. Restart the screen by holding the **Home** button.
3. As soon as it restarts, press **Volume down** on the keyboard during start-up: on one car it worked by pressing it quickly again and again for about 30 seconds, on another by holding it down. If the key is shared with another function (often F2 or F3), hold **Fn** as well.
4. The head unit starts in **safe mode** ("Safe mode" at the bottom left). Nothing is erased at this step.
5. Open Android's settings the same way as when installing apps and set a launcher as the home app again, or uninstall the one causing the problem. Alternatively you can do a factory reset, which **erases everything**.
6. Restart the car normally.

### Reporting a problem

Open an [issue](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI133/issues) and say when it happened. If you can, first tap **Save log** in
Settings → System → Tests and diagnostics. The launcher sends technical logs with no personal data; you can turn this off on the same page.

### Support the project

MG4 Launcher is and will stay **free**. If you find it useful you can leave a **voluntary** donation, with no minimum amount:
even **€2** is a precious help. So are a star on the repository or a bug report. Thank you!

[![Buy me a coffee with PayPal](https://img.shields.io/badge/Buy%20me%20a%20coffee-PayPal-0070BA?style=for-the-badge&logo=paypal&logoColor=white)](https://paypal.me/ErnestoMicco?locale.x=it_IT&country.x=IT)

### Changelog

#### 1.0.3
New
- Consumption chart, off by default: in Settings › Home choose whether to see it in the “Consumption” tab (next to Map and Media), in the car panel or in the Media panel. It shows kWh/100 km for the last 10 minutes on a fixed scale from −10 to 30; below zero, in green, the energy recovered when braking. Under the chart, the average since power-on. It starts again from zero at every power-on. Idea and first version by rocchellid
- USB music: the track list on the right (up to 500, around the one playing); tap a track to play it
- Bottom bar: new choice “Music in the bottom bar”, Always (default) or Only if not already on the home. With the second one, when the music is in the Media panel or under the map, the mini player disappears and the climate buttons spread across the whole bar
- Steering wheel lever with the radio: if after half a second the car has not changed station, the launcher moves to the next favourite (or to the next station in the list, if there are no favourites). During a call, in reverse and with Android Auto or CarPlay it does nothing. One command per press, even when held
- Link with MG4 Radio: if it is installed, station, favourites and logos come from it and the controls go to MG4 Radio. If MG4 Radio does not answer within 5 seconds, the launcher works on its own as before
- Workshop mode shared by all MG4 apps: turned on and ended from the launcher settings or from MG4 Store, it applies to all apps until it expires
- The launcher tells the other MG4 apps whether it is day or night (chosen theme)

Fixes
- Radio logos: words like “Radio”, “FM”, “The”, “Hits” are no longer enough to match a logo (“Radio TEDDY” no longer gets another “Radio” logo); a “#” in front of DAB names is ignored; a DAB logo is saved only if two reads in a row give the same picture; “Update” also clears the station logos received
- Climate menu: a tap on the steering wheel or a seat within 0.4 seconds of a tap on another of these buttons is ignored (two buttons hit with one finger)
- Fixed a launcher crash when previewing the Halloween theme.
- Diagnostics: no more wrong ✗ for the radio name and the buttons when the car clock is not yet right at start-up: after 2 minutes the line says “not checked”; new lines for the chart, USB list, bar, lever, MG4 Radio, workshop and theme

Earlier versions: [`CHANGELOG.md`](CHANGELOG.md).

---

## Ringraziamenti / Thanks

- **[sommistica](https://github.com/sommistica):** icone delle manovre e comandi dell'aria nel menu Clima · manoeuvre icons and airflow controls in the Climate menu.
- **[lukeet332](https://github.com/lukeet332):** telecamera degli indicatori, gesti che seguono il dito, suoni, nomi DAB britannici · indicator camera, gestures that follow your finger, sounds, UK DAB labels.
- **[SliDeeN](https://github.com/SliDeeN/MG4Control)** (MG4 Control) e · and **[Tommasov](https://github.com/Tommasov/MG4_Swipe)** (MG4 Swipe): alcune idee su guida e gesti · some ideas about driving and gestures.
- **[rocchellid](https://github.com/rocchellid):** icone del ricircolo, mappa al collegamento di Android Auto, grafico dei consumi e simulatore per le prove · recirculation icons, map when Android Auto connects, consumption chart and simulator for testing.
- **Tutti gli utenti** che mandano log e segnalazioni · **All the users** who send logs and reports.

## Licenza / License

**IT:** MG4 Launcher è software libero: dalla versione 1.0.0 il codice è pubblicato con licenza [GNU GPL-3.0 o successive (GPL-3.0-or-later)](LICENSE). Puoi usarlo, studiarlo, modificarlo e ridistribuirlo, a condizione di mantenere la stessa licenza, i crediti e il codice sorgente pubblico. È fornito senza alcuna garanzia. Copyright © 2026 ernestomicco2026-cell e gli autori dei contributi. La licenza non riguarda marchi, loghi e materiali di terzi (MG, SAIC, emittenti radio), che restano dei rispettivi proprietari, né MG4 Store incluso nell'APK, che è un programma separato.

**EN:** MG4 Launcher is free software: from version 1.0.0 on, the code is released under the [GNU GPL-3.0 or later (GPL-3.0-or-later)](LICENSE) license. You may use, study, modify and redistribute it, provided you keep the same license, the credits and the source code public. It comes with no warranty. Copyright © 2026 ernestomicco2026-cell and the authors of the contributions. The license does not cover third-party trademarks, logos and materials (MG, SAIC, radio stations), which belong to their owners, nor the MG4 Store bundled in the APK, which is a separate program.

**IT:** Le versioni dalla 0.2.6 alla 0.6.4 contengono una schermata di avvio e un salvavita dei crash derivati da [MG4Dash](https://github.com/Skittle6938/MG4Dash) di Skittle6938, pubblicato con licenza GPL-3.0, e modificati. Quelle versioni sono coperte dalla stessa licenza: il testo è in [`licenses/GPL-3.0.txt`](licenses/GPL-3.0.txt), i dettagli in [`licenses/MG4Dash.md`](licenses/MG4Dash.md), i sorgenti nella cronologia di questo repository. Dalla 1.0.0 quel codice non c'è più.

**EN:** Versions 0.2.6 to 0.6.4 include a start-up screen and a crash safeguard derived from [MG4Dash](https://github.com/Skittle6938/MG4Dash) by Skittle6938, released under the GPL-3.0, with changes. Those versions are covered by the same license: the text is in [`licenses/GPL-3.0.txt`](licenses/GPL-3.0.txt), the details in [`licenses/MG4Dash.md`](licenses/MG4Dash.md), the source code in the history of this repository. From 1.0.0 on, that code is no longer included.
