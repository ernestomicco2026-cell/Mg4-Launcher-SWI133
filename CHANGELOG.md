# MG4 Launcher SWI133 — versioni / changelog

[Italiano](#italiano) · [English](#english)

## Italiano

#### 1.0.4
Correzioni
- La rotella del volume non cambia più brano e le frecce del volante funzionano di nuovo (i codici del volume erano presi per avanti e indietro).
- I fari accesi si vedono di nuovo sulla figura dell'auto, con la voce «Luci e gomme» attiva.
- La temperatura delle gomme, se attivata, si aggiorna anche in marcia (ogni 10 secondi; in P ogni 5 come prima).
- Il grafico dei consumi non si interrompe più a bassa velocità. Corretto da rocchellid.
- Musica USB: copertine dei brani, quando l'auto le fornisce, e titoli in turco corretti.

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

#### 1.0.2
Novità
- Radio FM: tieni premuto ‹ o › per mezzo secondo per cercare la prossima stazione, come nella radio di serie; il tocco breve resta il salto tra le stazioni salvate. Se durante la ricerca la frequenza non cambia entro 4 secondi, si passa alla stazione successiva dell'elenco
- Frecce della temperatura sempre colorate, di giorno e di notte: arancione per alzare, blu per abbassare. L'opzione «Frecce colorate» non serve più ed è stata tolta
- Luce di stop sulla figura dell'auto, con «Luci e gomme» accesa: si accende quando l’auto recupera più di 2 kW (consumo sotto −2 kW) e si spegne sopra −1 kW. È solo un effetto grafico
- Margini ridotti: sopra la barra 8 invece di 10, come sulla SWI68
- Nuova opzione in Media e navigazione, spenta di serie: «Un solo player quando il grande è occupato». Con una mappa o un'app nel pannello grande, la musica resta solo nella barra in basso
- Menu Clima: «Direzione aria» ha anche «Solo parabrezza», con lo stesso comando di MG4 Clima. Se l'auto non lo accetta, esce dal giro
- Modalità officina comune con MG4 Store: se lo Store la attiva per tutte le app, il launcher la segue e ne esce da solo alla fine
- Icone nuove del ricircolo (interno, aria esterna, automatico), disegnate da rocchellid
- Nuova opzione in Media e navigazione, solo con MG4 Link installato: al collegamento di Android Auto il pannello di destra mostra la mappa (spenta di serie; idea e codice di rocchellid)

Correzioni
- Loghi della radio: tolti gli abbinamenti sbagliati che mostravano il logo di un'altra stazione (Portogallo e altri paesi). Il Portogallo ha un nuovo elenco di nomi scritto a mano, con le sigle RDS viste nei log. Una stazione che trasmette solo la frequenza, senza nome RDS, resta senza logo: non si può riconoscere
- Barra del consumo istantaneo con «Entrambe»: compare subito all'accensione (vuota finché non arriva il primo valore)
- Retrocamera all'accensione: una R letta per un attimo all'avvio conta solo se confermata. Il tasto Home riporta sempre il launcher, tranne in R con la telecamera davvero visibile
- Temperature delle gomme: in marcia resta l'ultimo valore valido (al massimo 10 minuti), non spariscono più
- Loghi: l'abbinamento per inizio del nome vale solo a fine parola e con un solo candidato; una stazione non eredita più il logo di un'altra; «Aggiorna» svuota anche la cache
- Ripresa dell'audio all'accensione: se la sorgente era in pausa allo spegnimento, resta in pausa
- App di navigazione nel riquadro (ABRP, Waze, Google Maps): se l'immagine resta ferma più di 20 secondi in marcia, l'app si rianima da sola
- Home di riserva di Android (prima configurazione) rimasta attiva dopo un aggiornamento: il launcher torna home predefinita, senza mai lasciare l'auto senza home
- Diagnostica: niente più falsi ✗ per tasti non a schermo; nuove righe per direzione aria, consumo, officina, retromarcia, gomme, loghi, ripresa, riquadro e gesti
- Comandi del clima e della guida: dopo un tocco, il valore mostrato per un attimo non si confonde più tra servizi diversi con lo stesso numero (per esempio il livello del sedile del guidatore)
- Riquadro radio grande: mostra sempre il nome della stazione, come la barra in basso (nome RDS o DAB se c'è, altrimenti la frequenza)
- Festa del Paese: usa lo stesso paese dei loghi della radio (scelto a mano o automatico), non solo la regione di sistema. Un'auto italiana con regione «it-CH» non mostra più la Svizzera
- Luci sulla figura dell'auto: l'interruttore funziona nel verso giusto. Acceso = fari e frecce visibili, spento = niente (di serie spento). La temperatura delle gomme segue solo il suo interruttore
- Diagnostica: nuove righe per loghi, ricerca della radio dal riquadro, luci, frecce, paese della Festa e margini; letture di studio (solo log) del secondo schermo HDMI, dei tasti ★ del volante e del SOS, di abbaglianti automatici e riconoscimento cartelli (i loro tasti arriveranno quando sarà chiaro quale valore li accende)

#### 1.0.1
Novità
- Icone col tema: con il tema chiaro le app MG4 mostrano la loro icona chiara (es. MG4 Clima), con il tema scuro quella scura; le icone di Android Auto, CarPlay e delle altre app restano originali
- Barra in basso: le scorciatoie alle app hanno la stessa misura degli altri tasti; con la barra grande resta anche la Radio
- Nuova opzione «Margini ridotti» in Impostazioni › Aspetto, spenta di serie: meno spazio intorno ai riquadri, la home riempie meglio lo schermo
- Radio: con la Radio attiva un tocco sul riquadro multimediale (fuori dai tasti) apre MG4 Radio, se è installata; i preferiti scorrono con il dito senza far partire una stazione
- MG4 Energia: se sostituisce l'app Energia originale si apre direttamente, senza la schermata SAIC che compare per un attimo
- Licenza: nuova voce in Impostazioni › Sistema con il testo completo della GNU GPL-3.0 e l'elenco delle parti di terzi
- Tendina ed elenco app: l'ingranaggio usa il tasto grande comune alle app MG4

Correzioni
- «Nascondi sempre il dock di sistema»: la barra laterale SAIC sparisce solo nelle app esterne e resta nelle app SAIC originali
- Diagnostica più precisa: il controllo della retromarcia conta solo gli eventi della versione in uso, il controllo della radio non scambia il nome RDS per un cambio di stazione, la verifica dell'avvio aspetta 60 s se Android sta ancora finendo la prima configurazione
- Telecamera delle frecce: lettura della leva riscritta con codice nuovo, comportamento invariato (idea di lukeet332)
- Letture di studio (solo log) per abbaglianti automatici, riconoscimento dei cartelli e proiezione di Android Auto e CarPlay

#### 1.0.0
Correzioni
- Avvio: tolta la schermata di attesa dei primi secondi. Derivava da MG4Dash e, con entrambe le app installate, può essere la causa del blocco sul logo MG segnalato da due auto. Nei primi secondi ora si vede la schermata di attesa di Android
- Altri launcher: se scegli un altro launcher come home, MG4 Launcher non si rimette al suo posto. Quando ne installi uno nuovo, la domanda di Android su quale usare resta a te. Per tornare a MG4 Launcher: Impostazioni › Sistema › *Usa come home predefinita*
- Accensione con la retromarcia inserita: se il launcher si apre prima che la marcia sia letta, si toglie da davanti alla telecamera
- Avvio sicuro: la schermata della home MG si disattiva solo se Android ha la sua schermata di attesa; altrimenti resta attiva
- Salvavita riscritto: se il launcher si chiude più volte di fila appena aperto, la home MG si riattiva da sola

#### 0.6.4
Novità
- Auto della home rifatta dal modello 3D, con i quattro cerchi (16" nero, Aero 17", Luxury 18", XPower 18") già nell'immagine. Il cerchio scelto cambia subito l'immagine e viene comunicato alle altre app MG4
- Animazione di ricarica per ogni cerchio: si scarica il pacchetto del colore e del cerchio scelti (in Wi-Fi da solo, con i dati dell'auto dopo una conferma). Finché non c'è, si usa quello con il cerchio Aero 17" se è già presente
- Android Auto nel riquadro mappe tramite MG4 Link: con MG4 Link installata e un telefono Android Auto collegato la mappa compare nel riquadro. Voce in Impostazioni › Media e navigazione, accesa di serie. Con CarPlay, senza MG4 Link o se MG4 Link non risponde, il riquadro mostra la musica
- Nuova sezione Suoni: click dei comandi e suono di blocco e sblocco, entrambi spenti di serie. Il blocco delle porte viene solo letto; nessun suono in chiamata, il blocco e lo sblocco suonano solo ad auto ferma (contributo di lukeet332, PR #73)
- Gesti più fluidi: le pagine e la tendina dall'alto seguono il dito (contributo di lukeet332, PR #72)
- MG4 Store dentro il launcher sempre aggiornato all'ultima versione disponibile

Correzioni
- Profili di guida: un profilo automatico (accensione o telefono) non cambia ACC e TJA in marcia; il cambio arriva alla prima sosta in P, se il profilo è ancora quello attivo. Dai profili scelti a mano e dal pulsante del gruppo Guida resta immediato, mai in retromarcia
- Tasto 360: se l'app scelta in Impostazioni › Auto › Telecamera non si apre compare un avviso, senza aprire la telecamera originale al suo posto
- Retromarcia: una retromarcia inserita subito dopo un'altra viene gestita come nuova; ricontrollo più affidabile quando l'auto chiude e riapre la telecamera
- Sicurezza della telecamera: la riparazione «una volta per accensione» segue la vera accensione dell'auto e non si ripete se il launcher si riavvia
- Stabilità: ricostruzione della home più sicura con la telecamera delle frecce attiva

#### 0.6.3
Novità
- Android Auto e CarPlay: con il telefono collegato il riquadro di destra mostra la musica (copertina, titolo, avanzamento, comandi); a tutto schermo si aprono dall'icona nella barra o dalla scheda in alto. La visualizzazione di Android Auto e CarPlay dentro il riquadro mappe è sospesa in questa versione
- Assistenza alla guida: ACC e TJA si possono cambiare anche in marcia, dal pulsante e dai profili di guida; mai in retromarcia. Si cambia solo la modalità, il valore viene riletto dopo il comando
- Icona del launcher in due versioni: scura nel tema notte, chiara nel tema giorno

Correzioni
- Telecamera: una retromarcia vale come riuscita se compare una telecamera qualsiasi, anche come finestra sopra le altre app (MG4 Camera Mod, MG4 Vista) o con la retrocamera veloce del sistema. Il passaggio automatico a Originale avviene solo se per due retromarce di fila non compare nessuna telecamera. Se un'app 360 spegne di nuovo la telecamera originale, il launcher non la riaccende più e mostra un avviso; si riprova cambiando la scelta in Impostazioni › Auto. Chi aveva Originale scelta dal controllo della 0.6.2 torna ad Automatica
- Retromarcia: quando l'auto chiude la telecamera, il ritorno al launcher non viene più segnalato come errore né interrotto
- Musica: con Android Auto la barra del brano avanza correttamente invece di restare tra 0:00 e 0:02
- Tema giorno/notte: controllo ogni 10 s, al massimo un cambio al minuto; galleria con meno di 10 lux per 20 s, uscita dopo 5 s di luce. Niente più notte in pieno giorno nei parcheggi coperti
- Stabilità: corretta la chiusura del launcher all'aggiornamento dell'ora con un tema delle feste attivo

#### 0.6.2
Sicurezza
- Retromarcia: il launcher non apre e non forza mai una telecamera. In R la gestisce l'auto con la telecamera originale oppure l'app esterna scelta (MG4 Vista, MG4 Camera Mod, DriveHub). In R, nei 3 s dopo e finché è davanti una telecamera il launcher non si mette davanti e non apre app; fuori dalla R il tasto Home porta sempre al launcher
- Telecamera: una sola scelta per la retromarcia e il tasto 360 in Impostazioni › Auto (Automatica di serie, Originale, app esterne installate; «Altra app…» e «Nascosto» solo per il tasto 360). Con Originale la telecamera originale viene riattivata anche se è installata un'app esterna
- Sicurezza della telecamera: all'accensione e in P, a veicolo fermo, controlla che la telecamera sia pronta. Riattiva le parti spente dell'originale o ne avvia il servizio, una volta per accensione; se l'app esterna non compare per due retromarce di fila passa a Originale con un avviso. Interruttore «Ripara la telecamera da sola», stato e ultime riparazioni in Impostazioni › Auto, voce nel Controllo funzioni

Novità
- Temi stagionali, ognuno nel suo periodo e con il suo interruttore: Natale, Capodanno (fuochi d'artificio e anno nuovo), San Valentino, Carnevale, Pasqua (data calcolata), Halloween e festa nazionale del paese del sistema. Impostazioni › Aspetto e lingua › Temi delle feste, con «Prova» per 10 s e «Animazione che scende»
- Finestra delle novità con testi più brevi e un tono professionale

Correzioni
- Impostazioni › Aspetto e lingua non chiude più il launcher
- CarPlay e Android Auto nel riquadro: nessuna banda vuota lilla o nera sopra la mappa. Una misura nuova vale solo se due letture di fila coincidono; al cambio CarPlay ↔ Android Auto o di telefono la misura riparte

#### 0.6.1
Sicurezza
- Retromarcia: la rete di sicurezza non si arrende più dopo 3 tentativi. Finché la leva è in R e davanti non c'è una telecamera, la telecamera si rimette davanti ogni mezzo secondo, anche se Android rimette davanti il launcher (all'accensione) o un'altra app (CarPlay, Android Auto, home MG). Il launcher che torna davanti in R si toglie subito. La telecamera delle frecce si chiude appena arriva la R e non si apre in R
- Aggiornamenti: l'APK scaricato deve avere lo sha256 scritto in latest.json, altrimenti non si installa

Novità
- CarPlay e Android Auto nel riquadro mappe prendono la forma dell'immagine: la mappa sta in alto, intera, senza bande, tagli né deformazioni; sotto c'è una striscia con la musica (copertina o logo, titolo, indietro / play / avanti) e l'interruttore Mappa/Media. Se l'immagine è meno larga, la mappa usa tutta l'altezza con bande ai lati. Le app di navigazione restano a riquadro intero
- La parte utile si misura meglio: dal video di sistema e, se non torna, dai pixel (la fascia vuota in alto non si vede più). Finché non è misurata compare «Collegamento…», mai la fascia vuota. MG4Link riconosciuto e misura passata a MG4Link
- La voce si chiama «Android Auto / CarPlay nel riquadro mappe»; tolta la scelta Riempi / Intera / Allarga (non serve più)
- Tema delle feste (Impostazioni → Aspetto e lingua): Automatico di serie, dall'8 dicembre al 6 gennaio. Lucine sui pannelli, neve che scende (si ferma in marcia sopra i 5 km/h, in chiamata e in retromarcia), neve sul tetto dell'auto, alberello, barra della batteria a righe, bordo dorato, «Buone feste»
- Gesti: «Scorrimento dall'alto al centro» può aprire il clima (MG4 Clima o l'originale); ai lati resta la tendina. Vale anche sopra CarPlay e Android Auto a tutto schermo

Correzioni
- Tendina dall'alto: il riquadro Wi-Fi non sparisce più se il comando non riesce (si aprono le impostazioni Wi-Fi). Nessun riquadro sparisce per un errore
- Tendina dall'alto che a volte non scendeva: zona di partenza più alta sulla home, scorrimento breve accettato, gesto rimesso dopo un pannello di sistema
- Barra laterale SAIC: con «Nascondi sempre il dock di sistema» resta nel launcher originale; il valore scritto da altre app si conserva
- Tema giorno/notte: segue i fari in circa 5 s (prima più di un minuto), un solo passaggio all'alba e al tramonto, all'avvio parte dal tema dell'ultimo viaggio senza lampeggi, e se l'auto cambia il tema da sola il launcher non lo ribalta
- Diagnostica: permessi spiegati quando il launcher è installato come app normale, telecamera spenta da MG4 Camera Mod non più segnata come errore, errori 502 del ponte dei log non più segnati come errore
- Studio in sola lettura del quadro strumenti (schermi, zona libera, pagina, servizi dell'auto e di AllGo): solo log, niente disegnato sul quadro
- Log più puliti (permesso dei sensori delle gomme negato scritto una volta sola); compilazione: il CLAUDE.md dice da dove prendere MG4 Store; tolto un test che non valeva per questa variante

#### 0.6.0
Sicurezza
- Il launcher non si mette più sopra la telecamera della retromarcia. Prima, all'accensione, poteva aprirsi sopra MG4 Vista, la telecamera originale o le app 360 di altri. Ora non viene davanti e non apre nessuna app mentre la leva è in R, nei 3 s dopo, o con una telecamera davanti (solo i comandi toccati dall'utente funzionano fuori dalla R). Un solo elenco delle telecamere per tutto il launcher
- Rete di sicurezza: se la telecamera originale aperta resta sotto il launcher, il launcher si toglie da davanti e la riapre (al massimo 3 volte). Con un'app 360 installata aspetta 1,5 s in più, così non si aprono due telecamere una sopra l'altra
- Nuovo controllo «Telecamera mai coperta dal launcher» nella diagnostica

Novità
- Riquadro mappe: CarPlay e Android Auto lo riempiono senza bande (modo «Riempi», di serie; si taglia a destra, la colonna di sinistra resta intera). In Media e navigazione → «Adattamento nel riquadro» si può scegliere anche «Intera» (si vede tutto, con bande) o «Allarga». Regolazioni da remoto con releases/riquadro.json
- Il profilo all'accensione (o del telefono) si applica anche in marcia, per le voci che l'app originale permette in marcia. Le altre (Custom, ACC/TJA) partono da sole alla prima sosta in P. Piccolo avviso in alto
- Home: «Temperatura delle gomme» sotto la pressione, nuova voce spenta di serie

Correzioni
- CarPlay: la barra del brano non torna più a zero (Spotify)
- Diagnostica: aggiornamento letto all'ultimo tentativo riuscito, dock nascosto anche con il valore di un'altra app, ritorni nella home senza contare la ripresa all'accensione (che non cambia più la stazione se la radio è già in onda), DELETE_PACKAGES facoltativo con la spiegazione, app rapide non apribili segnalate nelle impostazioni
- Riavvii: una sola riga per il motivo dell'avvio e il riassunto dei programmi chiusi negli ultimi 10 minuti

#### 0.5.9
Correzioni
- Riquadro mappe con CarPlay e Android Auto rifatto: il video (misurato a ogni collegamento, senza la fascia vuota in alto) si riscala per riempire il riquadro con le sue proporzioni e parte dall'angolo in alto a sinistra; tutto si calcola sulla misura finale del riquadro, e i tocchi seguono la stessa strada. Prima Android Auto finiva in basso a destra sotto una zona nera
- Riquadro mappe: il pulsante per aprire a tutto schermo ora è in basso a destra (in alto lo copriva la fila di Bluetooth e Wi-Fi). Con «Tocco nel riquadro: comanda l'app» il tocco va all'app, con «apre a tutto schermo» apre come prima
- Al collegamento del telefono non si riapre più a tutto schermo per sbaglio un riquadro già partito; se il riquadro non parte, la home riprova e il log dice il motivo
- Righe del riquadro nel log scritte solo a misura ferma: niente più centinaia di righe uguali
- Riavvii: nel rapporto restano il processo e il messaggio completo del tombstone, 200 righe del registro del kernel e il motivo dell'avvio dove Android lo lascia leggere
- Retromarcia: la telecamera di riserva si apre dopo 1,5 s invece di 3

Novità
- «Nel riquadro mostra solo la mappa (senza la barra di CarPlay)» in Media e navigazione, spenta di serie
- Icona della ricarica wireless senza interruttore: compare da sola accanto a Bluetooth e Wi-Fi (home e tendina) quando il telefono si carica o c'è un avviso
- «Debug ADB» in Impostazioni → Sistema, con l'app MG4 ADB (USB e Wi-Fi, il Wi-Fi solo ad auto ferma)
- Navigatore predefinito → «Altra app…»: anche le app CarPlay / Android Auto (come MG4CPlay) e «Mostra tutte le app»
- Icone con lo stesso tratto ovunque; X e ingranaggio come modello per tutte le app MG4 (docs/modello-x-ingranaggio.md)

#### 0.5.8
Correzioni
- Android Auto nel riquadro mappe: il launcher legge dove l'app disegna davvero il video e mostra proprio quella parte, con le bande dove servono (prima: fascia nera in alto e mappa che usciva in basso e a destra); i tocchi seguono la stessa correzione
- Retromarcia: se dopo 3 s non c'è nessuna telecamera davanti, il launcher apre la telecamera originale; non riaccende ricevitori spenti da altre app, ma nel log scrive chi risponde alla R
- Gesti e tendine mai in retromarcia, durante le chiamate o sopra MG4 Vista e le altre app 360
- Riavvii inattesi: nella sezione «Causa secondo Android» le voci di un avvio precedente sono segnate come tali, e DropBox si rilegge 2 minuti dopo l'avvio (riga scatola.causaRiletta)

Novità
- Gesti accesi per tutti (bordo basso anche sopra Android Auto e CarPlay, tendina dall'alto, menu rapido): una volta sola, poi resta la scelta fatta in Impostazioni → Gesti
- Icona della ricarica wireless del telefono nella home (spenta di serie, solo sulle auto con il piatto): telefono in carica o avviso con il motivo
- «Richiudi la tendina del clima quando scende da sola» (sperimentale, spenta di serie): si chiude solo dopo che è comparsa e mai se l'hai aperta tu
- Studio della SystemUI in sola lettura per 14 giorni: stato del bootloader, tendina del clima e tendina dall'alto lette con un dumpsys mirato, accensione del clima dall'avviso del servizio

#### 0.5.7
Correzioni
- CarPlay e Android Auto nel riquadro mappe si vedono interi, senza tagli; «Apri a tutto schermo» sposta la proiezione sullo schermo principale invece di lasciarlo nero
- Elenco stazioni: il tocco fa partire proprio la stazione toccata, anche con le radio che cambiano il nome RDS di continuo; l'elenco non si rifà più sotto il dito
- Le app aperte (anche le app rapide) restano davanti: le finestre del launcher sopra le app non vengono più scambiate per il launcher, quindi Indietro galleggiante e gesti non spariscono
- Riavvii inattesi: classificazione corretta (un'auto parcheggiata non risulta più «in marcia»), l'ultima riga dell'auto viene scritta anche allo spegnimento, e il rapporto contiene la sezione «Causa secondo Android» (DropBox, last_kmsg, pstore, solo testo tecnico)
- Telecamera delle frecce più stabile: superficie nuova a ogni attivazione, nessuna pausa dopo un errore, immagine dritta, leva letta a eventi (contributo di lukeet332, PR #61)

Novità
- Tasto 360: scelta dell'app tra Automatica, 360 originale, MG4-360-Camera-App, MG4 Vista e MG4 Camera Mod (solo quelle installate); se l'app non si apre entro 3 s si apre l'originale
- Opzione «Al collegamento del telefono»: CarPlay / Android Auto a tutto schermo (di serie) oppure nel riquadro mappe
- Studi in sola lettura, per 14 giorni: finestrini, schermata clima all'accensione, SystemUI (nessun comando all'auto)

#### 0.5.6
Correzioni
- Il tasto Home non cambia mai la stazione

#### 0.5.5
Correzioni
- Il tasto Home non cambia più la stazione radio

Novità
- Icona nuova
- Luci e gomme sulla figura dell'auto (da accendere in Impostazioni)

#### 0.5.4
Correzioni
- Il dock di sistema non compare più quando apri la tendina
- Riavvii segnalati solo quando succedono davvero
- Telecamera delle frecce anche con MG4 Vista
- Meno chiamate alla radio, più stabilità
- Android Auto e CarPlay nel riquadro mappe senza deformazioni né tagli

#### 0.5.3
- Loghi, preferiti ed elenco DAB in una cartella comune con MG4 Radio
- Il tasto Radio apre MG4 Radio quando è attiva

#### 0.5.2
Correzioni
- La tendina non apre più il menu laterale di sistema
- Aggiornamenti e pacchetti: subito in Wi-Fi, con i dati dell'auto chiede prima

#### 0.5.1
Correzioni
- Meteo più affidabile: chiede la posizione approssimata quando serve
- Scatola nera senza falsi allarmi a auto ferma
- Menu Clima: il tasto "Apri il clima" scrive una sola riga nel log

#### 0.5.0
Correzioni
- **Scatola nera**: niente più falsi "riavvii inattesi". Uno spegnimento normale resta normale anche se Android scrive
  ancora qualche riga dopo; il rapporto automatico parte solo con un indizio vero (crash del sistema, o auto accesa
  nell'ultima riga). Le chiamate alla radio si scrivono solo quando cambia qualcosa, più un riassunto al minuto; nei
  file e nei log non ci sono più caratteri vuoti.
- Controllo funzioni: niente ✗ per errori di altri (crash della versione di prima, app 360 senza anteprima, internet
  assente, app rapide disinstallate, tasti del volante non premuti).

Novità
- **Tendina dall'alto nuova**: ora, data, meteo, icone di stato, luminosità grande e 8 riquadri (Wi-Fi, Bluetooth, dati
  mobili, hotspot, tema notte, gesto dal bordo, voce del navigatore, spegni schermo). Tocco = accende/spegne, pressione
  lunga = impostazioni. Quali e in che ordine si sceglie in Gesti; segue il dito quando la apri.
- **Meteo** accanto alla temperatura esterna, con una parola ("poco nuvoloso", "rischio ghiaccio"…). Dall'app meteo di
  serie o da Open-Meteo con una posizione approssimata che non si salva; gelo e caldo anche senza internet. Si spegne in
  Home.
- **Menu Clima a 8 tasti**: AUTO, A/C, ricircolo, direzione dell'aria, sbrinamento, lunotto, sbrinamento rapido e il
  tasto per aprire MG4 Clima o il pannello clima.
- **Pulsanti sotto l'auto e voci del gruppo Guida**: scegli quali mostrare e in che ordine (trascinando). Nascosti tutti
  i pulsanti, l'auto prende lo spazio.

#### 0.4.4
Correzioni
- Il launcher non va più in crash all'accensione, prima dello sblocco (succedeva tre volte a ogni avvio dalla 0.4.1).
- **Scatola nera**: il launcher tiene gli ultimi eventi in una piccola memoria (al massimo 128 kB). Dopo un riavvio
  inatteso dell'infotainment manda da solo cosa è successo prima (solo con "Invio automatico dei log" acceso). Nella
  diagnostica c'è la nuova sezione "Avvio precedente".
- I crash di prima di un riavvio restano nel log (il buffer dei crash si legge per tempo, non più per numero di righe).
- La voce **Navigatore predefinito** è di nuovo proporzionata (pulsanti sotto il testo). Lo stesso per "Il tasto 360
  apre", "Riquadro accanto al clima" e "Modalità officina".
- Diagnostica senza falsi errori nei permessi: quelli di app non installate o facoltativi non contano.

#### 0.4.3
- **Riscaldamento intelligente della batteria anche in marcia**, come nell'app originale (issue SWI68 #37, grazie a
  **confor1max**). Stato riletto prima del comando e dopo 2 s; se l'auto non lo accetta, il messaggio lo dice. Quando è
  acceso il pulsante è tutto **rosso** (barra di ricarica, gruppo Guida, menu rapido) e sul pulsante Guida c'è un
  puntino rosso. Nuovo tasto nel **menu rapido**.
- **Telecamera degli indicatori nel riquadro auto** (PR #56 di **lukeet332**, grazie!): con la freccia il riquadro
  dell'auto sfuma nella telecamera laterale dell'app 360 e poi torna. Spenta di serie (Impostazioni → Home); la voce
  compare solo se c'è l'app 360 con l'anteprima. La telecamera originale non viene mai toccata.
- **Gesto dal bordo basso**: chi l'aveva spento a mano lo trova spento; resta acceso di serie per chi non l'aveva mai
  scelto. Allineata alle altre versioni.

#### 0.4.2
- Allineata alle altre versioni: dopo l'aggiornamento compaiono le novità della tornata, con l'avviso su come spegnere
  il gesto dal bordo basso (Impostazioni → Gesti).

#### 0.4.1
Correzioni
- **Radio con l'auto spenta**: se l'infotainment si sveglia da solo con l'auto spenta (per esempio in carica) non parte
  più niente. La sorgente salvata riparte solo con l'auto accesa davvero, **una volta per viaggio**, mai sopra CarPlay o
  Android Auto; il tasto Home non tocca la sorgente. Nuova opzione "Riprendi l'audio all'accensione".
- Il chip **CarPlay/Android Auto** tra le sorgenti passa solo l'audio, senza aprire la schermata.
- **App nel riquadro mappe** (ABRP, Waze…): i tocchi comandano l'app, un pulsante la apre a tutto schermo, l'app resta
  viva e se salta a tutto schermo il riquadro si chiude.
- Retromarcia: la telecamera ha 6 s per aprirsi; DriveHub Kamera e MG4 Camera Mod contano come app 360.
- Controllo funzioni: la riga "Log" guarda l'ultimo invio vero.

Novità
- **Sezione Guida** e gruppo Guida: modalità di guida, recupero, voci Custom e risposta del pedale del freno (prima
  "Pedale freno"). Modalità e recupero anche in marcia, voci Custom solo ad auto ferma; sulla SWI133 i comandi passano
  dalla stessa strada dell'app originale.
- **Profili di guida** (fino a 5): all'accensione, col telefono o a mano; esporta/importa su file.
- **App rapide** accanto a Mappa/Media: da 0 a 3.
- **Riscaldamento della batteria** anche nel gruppo Guida (facoltativo, nel colore caldo quando è acceso).
- **Gesto dal bordo basso** come MG4 Swipe, sopra qualunque app, anche senza il servizio di accessibilità; acceso di
  serie per tutti (chi l'aveva spento nelle impostazioni lo trova spento).
- **Modulo nel quadro strumenti**: consumo, potenza o pneumatici al posto della pagina Navigazione o Media (spento di
  serie).
- Idee prese da **MG4 Control** di **SliDeeN** e da **MG4 Swipe** di **Tommasov**.

#### 0.4.0
- **Riscaldamento intelligente della batteria**: ora si accende e si spegne anche dal launcher (prima solo lettura),
  con la stessa regola dell'app originale (valore 0 = acceso). Solo ad auto ferma, con rilettura; il launcher non lo
  accende mai da solo. Nuovo pulsante "Riscald. batteria" tra i pulsanti di ricarica della home.
- **Tema automatico deciso dal sole**: di giorno resta chiaro anche con i fari accesi; col sole basso i fari accesi
  anticipano la notte; dopo il tramonto è scuro.
- **Android Auto nel riquadro mappe** (Media e navigazione): Spento, dal launcher, oppure con **MG4Link** (grazie a
  **lukeet332**). Un tocco lo apre a tutto schermo; mai durante una chiamata o in retromarcia.
- **Tendina dall'alto**: Wi-Fi, Bluetooth, hotspot e dati mobili, se l'auto li lascia comandare.
- **Telecamera 360**: se c'è un'altra app 360 (MG4 360, MG4 Camera Mod) il launcher non tocca più la telecamera originale.
- **Radio all'accensione**: se il servizio radio non ha ancora una stazione, il launcher sintonizza l'ultima ascoltata.
- **Controllo funzioni** senza falsi errori (fari non ancora pronti, niente internet); invio dei log più paziente con la
  connessione lenta.
- Barra del tempo che avanza anche con **Spotify**; **MG4Link** nell'elenco delle app quando è installato.

#### 0.3.9
- La telecamera 360 originale torna sempre disponibile se un'altra app l'aveva spenta.

#### 0.3.8
- **Impostazioni riordinate in 8 sezioni**; prove, diagnostica e log in Sistema → Prove e diagnostica.
- **Gesti dal bordo**, Indietro galleggiante, menu rapido e tendina dall'alto (tutti facoltativi).
- **LKA e One Pedal** anche in marcia; stato del riscaldamento intelligente della batteria in Impostazioni → Ricarica.
- Niente più domanda **"Sempre / Solo questa volta"**; il tema del sistema segue sempre quello del launcher.
- **Radio** che non parte sotto Android Auto; **animazione di ricarica** con il flusso solo quando passa corrente.
- **Riquadro media** più pulito, barra che avanza con Android Auto, nuova sorgente "App in riproduzione".
- **Frecce della temperatura colorate**; nomi radio illeggibili e coda dei log sistemati.

#### 0.3.7
- **Invio dei log più sicuro** (tramite server ponte).
- **Diagnostica completa**: un pulsante in Impostazioni → Sistema raccoglie e invia tutto quello che serve per
  correggere i problemi. Parte anche da sola una volta per ogni versione (a scelta, solo letture).
- **Controllo funzioni** più preciso dopo l'accensione: aspetta rete e servizi invece di segnare errori.
- **Barre di sistema** a posto durante le chiamate (grazie a **lukeet332**).
- **Copertina con CarPlay**, quando il telefono la manda.
- **Consumo istantaneo** accanto alla batteria (a scelta).
- **Android Auto e radio** più affidabili all'accensione.

#### 0.3.6
- Android Auto, chiavetta USB e radio regolari all'accensione (il riavvio del dongle interviene solo con un dongle vero);
- Spegni la vettura dalle impostazioni (solo in P, ricontrollata prima del comando);
- Riquadro auto nascondibile;
- Navigatore in finestra nel pannello mappe (sperimentale);
- Icone delle manovre;
- Animazione di ricarica: pulsante Simula ricarica, preparazione molto più veloce e log inviato da solo alla prima ricarica;
- Android Auto e CarPlay tra le sorgenti quando il telefono è collegato, con titolo e artista (e copertina, se trovata);
- Testi del brano e della stazione più grandi;
- Scorri in su per tornare (facoltativo);
- Tendina dall'alto a schermo intero (facoltativa);
- Scegli i 5 pulsanti della barra di ricarica;
- Tema scuro quando i fari sono accesi (a scelta);
- Direzione dell'aria, sbrinamento e lunotto nel menu Clima (grazie a sommistica);
- Niente più falso errore delle stazioni.

#### 0.3.5
- **Animazione di ricarica**: ora parte davvero quando si attacca il cavo con lo schermo acceso. Prima scambiava il
  quadro acceso per READY e restava ferma; adesso si ferma solo con il READY vero, in movimento o fuori dalla P.
- **Cavo inserito** riconosciuto anche quando il segnale della presa dice "staccato" ma l'auto è in carica; stessa
  regola per la scritta "in carica" della home.
- Controllo funzioni con la prova "READY letto".
- Le impostazioni restano al loro posto anche dopo una pausa e il pacchetto dell'animazione si riscarica da solo
  quando viene aggiornato (già dalla 0.3.4).
- Traduzioni controllate in tutte le 8 lingue.

#### 0.3.4
- **Disinstallazione sicura**: "Disinstalla" riaccende la home originale MG, controlla che sia davvero attiva e solo
  dopo toglie il launcher; mentre la conferma è a schermo il launcher non la rispegne più. Anche aprendo le impostazioni
  di Android la home MG si riaccende in anticipo. Per chi è già rimasto su "Smartphone starting" c'è la piccola app
  **MG4 Ripristino Home** ([MG4HomeRescue-1.0.apk](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI68/raw/main/releases/MG4HomeRescue-1.0.apk)), valida per tutti i software, che riaccende la home originale.
- **Tema giorno/notte di tutto il sistema**: ora lo decide il launcher (scelta manuale, fari, alba/tramonto) e lo
  scrive nel sistema: il pannello clima, MG4 Control, le app MG e la tendina seguono da soli.
- **Fari letti dall'auto** (luci di posizione e anabbaglianti): fari accesi sull'auto disegnata e tema più preciso.
  Prima le luci di posizione accese non venivano riconosciute.
- **Nuova home**: Mappa/Media in basso, prima dei preferiti; FM/DAB di nuovo sotto Radio; pulsanti delle sorgenti più
  grandi, ognuno con il suo fondo. CarPlay e Android Auto solo nella barra in basso, con la loro icona originale.
- **Elenco delle stazioni** più leggibile, più in alto (accanto a FM/DAB) e a destra; solo righe intere.
- **Auto disegnata dal modello 3D**: la stessa auto dell'animazione di ricarica, nella stessa posa e con gli stessi
  colori, così il passaggio all'animazione non si nota. Restano colori, cerchi, tetto nero e fari accesi.
- **Impostazioni**: cambiando un'opzione la pagina resta dov'era, invece di tornare in cima, anche dopo una pausa.
- **Disinstallare le app**: pressione lunga sull'icona di un'app installata da te → "Disinstalla", con conferma. Le app
  di sistema, quelle MG e le nostre app sono protette.
- **Dimensione "Molto grande"** sistemata: tutte le sorgenti con la scritta, tasti della radio interi, testo della barra
  in basso non più troncato; testo, pulsanti, preferiti ed elenco crescono con la dimensione scelta.
- **Animazione di ricarica**: quando colleghi il cavo l'auto si anima (aggancio, in carica, carica finita, sgancio).
  Il pacchetto del colore scelto si scarica da solo, e si riscarica da solo quando viene aggiornato; si può
  disattivare nelle impostazioni.
- **MG4 Store incluso**: alla prima accensione si installa da solo se manca, poi si aggiorna per conto suo.
- **Sorgenti audio a scelta** e **app di navigazione a scelta** (anche Google Maps, Waze, ABRP...).
- **Radio all'accensione** più affidabile: aspetta che il sintonizzatore sia pronto (fino a circa un minuto).
- **Ritorno dopo la retromarcia**: riporta davanti la finestra già aperta, senza riavviare le app.
- Controllo funzioni con le prove "tema di sistema", "fari" e "animazione di ricarica"; log della patch Radio Fix.
- L'opzione "Ordine in alto" della 0.3.3 non serve più ed è stata tolta.

#### 0.3.3
- **Tema giorno/notte**: sulle auto dove il sistema resta sempre su "notte" il launcher se ne accorge (uiMode che non
  cambia da 12 ore di accensione e contraddice il sole) e segue i fari e l'alba/tramonto. Niente più tema notte in
  pieno giorno. La scelta manuale Giorno/Notte ha sempre la precedenza.
- **FM/DAB** di nuovo accanto ai comandi della radio, come prima, e più grande.
- **Ordine dei comandi in alto** nel riquadro destro, nuova opzione in Impostazioni → Home: "Sorgenti, poi Mappa/Media"
  (come prima) oppure "Mappa/Media, poi Sorgenti", comodo per chi usa lo schermo con la mano destra.
- **Riquadro accanto al clima** configurabile (Barra e pulsanti): Media come prima, fino a 6 preferiti del telefono da
  chiamare con un tocco, oppure fino a 6 scorciatoie alle app.
- **Radio**: l'elenco delle stazioni si aggiorna da solo dopo una ricerca e tornando dall'app Radio; se è vuoto si
  vedono i preferiti.
- **Bluetooth all'accensione**: la musica riparte solo quando il telefono è collegato davvero (fino a 30 s di attesa);
  titolo e artista arrivano prima dal telefono, poi dal sistema.
- **Temperatura interna**: Automatico / Mostra / Nascondi; se l'auto non la fornisce l'opzione sparisce da sola.
- **Aggiornamenti**: se all'accensione la rete non c'è ancora, il controllo riparte appena arriva (o dopo 2 minuti),
  non più dopo 6 ore.
- **Controllo funzioni** in Impostazioni → Sistema: prova in sola lettura cosa funziona su questa auto (servizi,
  temperature, tema, USB, Bluetooth, stazioni, tasti al volante, pannello clima, aggiornamenti, log) e permette di
  inviare il log.
- Corretto un arresto all'apertura di un'app senza nome di attività; se l'app scelta per un pulsante non c'è più torna
  il pulsante predefinito.

#### 0.3.2
- **Dopo la retromarcia** il launcher riapre l'app che avevi davanti: CarPlay, Android Auto (anche da box o dongle),
  il navigatore o un'altra app. Non lo fa se nel frattempo premi Home o scegli un'altra app, se la telecamera resta
  aperta più di 5 minuti o se il telefono/box non è più collegato. Si può spegnere (Avvio e app).
- **Tema giorno/notte** più robusto: segue il sistema e, quando serve, i fari dell'auto o alba e tramonto; prima di
  cambiare aspetta un minuto. La scelta manuale ha sempre la precedenza.
- **Card media**: la scelta FM/DAB sta sotto il pulsante Radio, collegata a lui, e compare solo con la Radio; i
  comandi hanno più spazio. Con «Nessuno» come pulsante in alto a destra le sorgenti hanno sempre la scritta.
- **Audio all'accensione**: riprende l'ultima sorgente usata davvero (Bluetooth, radio, USB, CarPlay/Android Auto);
  la radio parte davvero (anche col tasto Play) e il Bluetooth riprova prima di aprire l'app Musica. Copertina del
  brano Bluetooth quando il telefono la manda.
- **Radio non pronta** all'accensione: nuovi tentativi automatici, senza errori.
- **Temperatura interna** di nuovo attivabile: solo da una fonte valida, altrimenti «--» (mai l'esterna).
- Temperatura esterna più compatta, **fari accesi** sul disegno dell'auto, pressione gomme più grande, animazione
  più fluida verso la schermata App, icone **360°** con la scritta (Video USB con l'icona della pellicola).
- **Limite di ricarica**: in automatico solo se l'auto supporta il comando (Automatico / Mostra / Nascondi).
  **Ricarica programmata** tra i pulsanti di ricarica, solo se l'auto la supporta.
- **Pulsante in alto a destra** a scelta: CarPlay/Android Auto, un'app o nessuno.
- **Aggiornamenti automatici** e avvisi importanti da remoto.

#### 0.3.1
- Il menu delle impostazioni scorre di nuovo e la sezione aggiornamenti è sempre raggiungibile

#### 0.3.0
- **Tasto Home touch dello schermo**: corretto, ora torna sempre al launcher.
- **Tasto Home fisico**: chiude le finestre aperte (impostazioni, app) invece di lasciarle sopra la home.
- **Unità distanza** configurabile (automatica, km o miglia) per l'autonomia e le distanze del navigatore.
- **Icone del clima**: barra in basso e riquadri Clima/Comfort usano ora le icone ufficiali di MG4 Clima (A/C, AUTO,
  ricircolo, sedili e volante riscaldati), con colore e sfondo evidenziati secondo lo stato (acceso, caldo, spento,
  non disponibile), giorno e notte. Aggiunto il riquadro **Sbrinamento parabrezza** nel gruppo Clima.
- **CarPlay / Android Auto**: tutta la scheda si tocca per aprire, non solo il pulsante.
- **Sblocca presa di ricarica**: nuovo pulsante sempre visibile nella barra di ricarica, con conferma prima
  dell'invio; spiega da solo se lo stato della presa non è ancora noto.
- **Impostazioni riorganizzate** (sezioni Barra e pulsanti, Radio e loghi, Avvio e app), **tasto 360** che si può
  scegliere cosa apre, **cartella loghi personali** da USB e **navigatore predefinito** per il riquadro mappa.
- **Paese dei loghi radio automatico**: ordine più affidabile (RDS/DAB → lingua e regione d'accordo → fuso → regione).
- **Rete senza internet**: invio dei log, controllo aggiornamenti e loghi condividono ora una sola pausa crescente.

#### 0.2.8
- **Riavvio del dongle CarPlay/AA**: non resetta più i telefoni collegati col cavo (iPhone, Android Auto). Interviene
  solo sui dongle wireless riconosciuti dal nome (es. smartlinkBox, OKBox, AAWireless, SmartBox, AutoKit) o già visti
  in una sessione con il nome del dongle; i dongle CarPlay che si presentano come iPhone vengono riconosciuti dopo la
  prima sessione. Con un telefono collegato la porta USB non si tocca. Nel log c'è il motivo di ogni esclusione.
- **Velocità**: il launcher si concede il permesso della velocità; se l'auto non lo concede non la rilegge più e lo
  scrive una sola volta nel log.
- **Certificati**: aggiunte le radici USERTrust ECC e Sectigo R46/E46 (oltre a USERTrust RSA) per loghi, aggiornamenti
  e invio dei log; nel log c'è la causa precisa degli errori di connessione.
- **Prima configurazione di Android**: se la home risulta la procedura di prima configurazione, il launcher la
  riconosce, scrive nel log lo stato della configurazione e non la tratta come la home MG.
- **Log**: nessun invio da telefoni, emulatori o firmware non riconosciuti.

#### 0.2.7
- **Schermata App**: dimensione separata per icone e testo (più grandi), da scegliere nelle impostazioni.
- **Dongle**: il log registra se il dongle ricompare dopo il reset.
- **Certificati**: aggiunta la radice di sicurezza USERTrust RSA (Sectigo) per le connessioni a GitHub.

#### 0.2.6
- **Avvio sicuro**: il launcher diventa la home del sistema e parte sempre all'accensione e col tasto Home. Si disattiva
  solo la schermata principale della home MG (il resto dell'app MG resta attivo), che torna da sola con l'officina,
  l'interruttore spento, "Disinstalla", l'apertura apposta della home MG o se il launcher si chiude 3 volte in 3
  minuti. Si spegne in Impostazioni › Sistema.
- **Avvio più affidabile**: la home MG aperta apposta non blocca più l'accensione successiva; se la home MG non
  compare il launcher si apre lo stesso; se un'altra app gli toglie l'accessibilità se la rimette; avviso se è
  installato un altro launcher.
- **Loghi radio**: Australia e Sud America (pacchetti scaricabili), e il paese si può scrivere a mano (pulsante Codice).
- **Sedili riscaldati nel riquadro Comfort**: 3 → 2 → 1 → spento come i pulsanti singoli (prima "spento" non
  restava); con la guida a destra il guidatore è a destra e ogni casella comanda il sedile che ha davanti.
- **Pannello clima di sistema**: con MG4 Clima aperto si chiude da solo appena compare.
- **CarPlay / Android Auto**: si apre con un solo tocco e ha la sua icona nella barra finché il telefono è collegato.
- **Impostazioni**: tolto lo spazio vuoto tra Riquadro auto e Barra in basso.

<details>
<summary><b>Versioni precedenti</b></summary>

#### 0.2.5
- **Gruppo Guida** nella barra (icona dell'auto tra le linee della corsia): LKA, One Pedal, **assistente di guida**
  (Spento / ACC / TJA) e **sensibilità del pedale del freno** (Comfort / Medium / Sport) in un unico riquadro, solo i
  comandi che l'auto ha. Assistente e pedale si cambiano solo ad auto ferma.
- **Ricircolo a 3 stati** come l'app clima originale: Interno → Esterno → Auto, con l'icona che cambia.
- **Temperatura interna tolta**: l'auto non la manda allo schermo (il valore "ambient" era la temperatura esterna).
  Nelle impostazioni c'è la spiegazione.
- **Pagina App**: con **Modifica** si possono nascondere anche le app dell'auto, non solo quelle installate.

#### 0.2.4
- **Ventola su OFF**: l'auto non accetta la ventola a 0 e dopo un attimo la rimetteva a 1. Come nell'app originale,
  la ventola va da 1 in su e OFF ora spegne davvero il clima.

#### 0.2.3
- **Cerchi a scelta** nelle impostazioni (Auto, sotto il colore): 16″ copricerchi neri, 17″ Aero bicolore (di serie),
  18″ Luxury / Trophy e 18″ XPOWER. Si vedono sull'auto della home e nell'anteprima.
- **Temperatura esterna più affidabile**: il launcher controlla il flag di validità del firmware, come il pannello
  originale, e non mostra più valori non validi come -40°.
- **Temperatura interna nascosta**: l'auto non la fornisce con le proprietà standard. Quella chiamata "ambient" è la
  temperatura esterna, che prima con l'opzione accesa si vedeva come interna. Il launcher ora la cerca tra tutte le
  proprietà dell'auto e scrive nei log i valori trovati, per poterla aggiungere in una prossima versione.
- **Dongle CarPlay / Android Auto**: riconosciuti anche quelli che si presentano come un iPhone o un telefono Android
  (es. SmartBox). Se dopo il ritardo non parte nessuna sessione, il dispositivo viene riavviato.
- **Popup delle novità a ogni versione**, con le novità di quella versione.

#### 0.2.2
- **Tasto del clima**: se è installato [MG4 Clima](https://github.com/ernestomicco2026-cell/HVAC-Clima-MG4) apre
  direttamente quello (la nuova schermata del clima in stile Tesla), senza far vedere per un istante il clima originale.
  Senza MG4 Clima tutto resta come prima.

#### 0.2.1
- **La home si apre da sola all'accensione**: dai log di questa versione la home MG arriva spesso *dopo* il launcher
  (fino a 223 secondi dopo), quando il controllo dell'avvio era già finito. Ora, finché la home MG non è comparsa, il launcher la
  aspetta (al massimo 6 minuti) e poi torna davanti; anche *Premi Home da solo* riprova invece di fare un solo
  tentativo. Retrocamera, CarPlay/Android Auto, chiamate e la home MG aperta apposta restano come prima.
- **Niente più crash all'accensione**: prima dello sblocco del sistema le impostazioni del launcher non sono leggibili;
  ora il launcher aspetta lo sblocco invece di chiudersi a ogni avvio.
- **Percentuale batteria in grande** (Impostazioni → Home): inverte km e percentuale.
- **Temperatura interna/esterna e percentuale della batteria più grandi** e più chiare, leggibili durante la guida.
- **Disinstallazione dall'auto**: Impostazioni → Sistema → *Disinstalla MG4 Launcher*. Rimette la home MG originale
  come predefinita e toglie il launcher, senza computer.

#### 0.2.0
Stesse novità della versione SWI68 0.8.2 e 0.8.3, con i servizi della SWI133, verificati sul firmware
`SWI133-29176-1300R36`.
- **Pulsanti raggruppati** nella barra: **Clima** (A/C, AUTO, ricircolo) e **Comfort** (sedili e volante riscaldati,
  solo quelli che l'auto ha). Un tocco apre sopra la barra un riquadro con le caselle grandi (si chiude toccando fuori o
  da solo dopo pochi secondi); i sedili vanno spento → 1 → 2 → 3 → spento. Pressione lunga: A/C o sedile guida.
  Funzionano anche con la barra grande, che ora ha di nuovo il mini player. Si possono spegnere nelle impostazioni
  (*Pulsanti raggruppati*).
- **LKA** (mantenimento corsia) e **OPD** (One Pedal Drive) nella barra, con lo stato reale dell'auto: solo comando
  manuale, nessun automatismo all'avvio. Compaiono solo se l'auto li ha; si possono nascondere.
- **Pacchetti dei loghi radio per paese**, per FM e DAB: si scaricano una volta da questo repository (con controllo
  dell'integrità) e poi funzionano senza internet; paese automatico (dal **fuso orario** dell'auto, poi dalla lingua del
  launcher, confermato dalle stazioni DAB) o scelta di uno o più paesi, *Aggiorna* ed *Elimina* nelle impostazioni,
  installazione da chiavetta. I nomi DAB con `#` davanti e le varianti di una stazione (es. RTL 102.5) trovano il logo.
- **Nome delle stazioni sempre visibile**: nella lista delle stazioni e nei preferiti ci sono sempre logo, nome e
  frequenza (o DAB+). Solo nella copertina grande il logo resta da solo, con il nome accanto.
- **Riavvio del dongle CarPlay/Android Auto** che non si collega: solo con un dongle wireless riconosciuto (mai con un
  telefono via cavo o una chiavetta), al massimo 2 tentativi per accensione, mai durante una chiamata. Attesa
  regolabile e pulsante *Riavvia CarPlay/AA* nelle impostazioni. Sulla SWI133 viene riavviato anche il servizio di
  proiezione MG, così le app dell'auto restano collegate a CarPlay/Android Auto.
- Launcher più leggero: log senza le righe di sistema ripetitive, tolti testi e icone non più usati, immagini dell'auto
  più leggere (identiche), i loghi non sono più dentro l'app.

#### 0.1.0
- Prima versione per **SWI133** (nuova MG4 Luxury), **sperimentale**: stessa grafica, opzioni, testi e lingue della
  versione SWI68 0.8.1, con i servizi verificati sul firmware `SWI133-29176-1300R36`.
- Ricarica, energia, V2L, clima, sedili e volante riscaldati, retronebbia, media, radio, CarPlay/Android Auto,
  navigatore e pressione pneumatici usano gli stessi comandi della SWI68 (verificati uno per uno sul firmware).
- **Clima**: toccando la ventola si apre il pannello Clima dell'auto (sulla SWI133 non è più un'app a parte).
- **Gestione ricarica e Consumi**: aprono la nuova app di ricarica dell'auto, sulla scheda giusta.
- **Fendinebbia anteriori**: sulla SWI133 non sono comandabili, il pulsante non compare.
- **Manuale** e **musica online** (Amazon Music) puntano alle app di questo software.
- Riconosce il software dell'auto (SWI68, SWI69, SWI132 o SWI133): se è quello sbagliato mostra un avviso con il link
  alla versione giusta e non si collega all'auto.
- Log diagnostici nella cartella SWI133 e aggiornamenti da questo repository.

</details>

<details>
<summary><b>Per sviluppatori: compilare, come comunica con l'auto, note</b></summary>

#### Compilare

Nessun Gradle: `./build.sh` usa aapt2, javac (bytecode 8), D8 e firma v1+v2 con la chiave platform AOSP
(la stessa del sistema dell'auto, build test-keys). L'APK esce in `build/`. La versione è in `version.properties`.

**Testi e traduzioni:** stanno tutti in `tools/i18n.py` (una riga per testo, 7 lingue). Dopo una modifica:
`python3 tools/i18n.py` rigenera `app/res/values*/strings.xml`, poi `./build.sh`.

Prima di compilare metti in `tools/` i due file non inclusi nel repository:
- `android.jar` (API 28) da [Sable/android-platforms](https://github.com/Sable/android-platforms);
- `d8.jar`: è `lib/jadx-1.5.1-all.jar` di [jadx 1.5.1](https://github.com/skylot/jadx/releases/tag/v1.5.1), rinominato.

`keys/platform.p12` è la chiave platform **pubblica** di test AOSP (password `android`). Non è inclusa nel repository: va messa in `keys/` prima di compilare.

**Pubblicare una nuova versione:** aumenta `VERSION_CODE` e `VERSION_NAME` in `version.properties`, compila,
copia l'APK in `releases/`, aggiorna `releases/latest.json` (versione, nome del file e dimensione) e le Versioni
qui sopra, poi commit e push. Il launcher controlla `releases/latest.json` e anche le Release di GitHub
(tag `vX.Y.Z` con l'APK allegato) e propone la più recente.
Per la Release di GitHub basta crearla con il tag `vX.Y.Z`: l'automazione `.github/workflows/allega-apk.yml`
allega da sola `releases/MG4Launcher-SWI133-X.Y.Z.apk` (e, se la descrizione è vuota, usa le note di `latest.json`).

#### Come comunica con l'auto

Servizi del software **SWI133** (ricavati dall'analisi del firmware `SWI133-29176-1300R36`; sono gli stessi della SWI68
salvo dove indicato).

| Funzione | Servizio | Note |
|---|---|---|
| Energia, ricarica, V2L | `com.saicmotor.service.vehicle` → hub → `vehiclecharging` | stessi comandi della SWI68 |
| Clima, ventola, temperatura esterna | stesso hub → `aircondition` | temperatura 17–33, ventola 1–11 / auto |
| Pannello Clima | SystemUI `com.android.systemui` (StartActivityService) | come la home MG originale |
| Gestione ricarica e consumi | app `com.saicmotor.hmi.chargesettings` | sulla SWI68 era dentro Impostazioni veicolo |
| Retronebbia | stesso hub → `vehiclesetting` | fendinebbia anteriori non disponibili |
| USB / Bluetooth / Online | `com.saicmotor.service.media` | |
| Radio | `com.saicmotor.service.radio` | FM / AM / DAB, preferiti, logo DAB |
| CarPlay / Android Auto | `com.allgo.rui` + MediaBrowser `com.allgo.remoteui.mediabrowserservice` | metadati e indicazioni |
| Navigatore MG | `com.saicmotor.adapterservice` (GeneralService + notifiche) | |

La mappa del navigatore non può essere mostrata dentro il launcher (è un'altra app):
il pannello Mappa mostra le indicazioni e apre il navigatore a schermo intero.

#### Note

- L'immagine dell'auto deriva da una foto ufficiale MG; marchi e immagini appartengono ai rispettivi proprietari.
- I loghi delle stazioni FM vengono da [radio-browser.info](https://www.radio-browser.info), database pubblico e gratuito.

</details>

## English

#### 1.0.4
Fixes
- The volume wheel no longer changes track and the steering wheel arrows work again (the volume codes were taken for next and previous).
- Headlights that are on show again on the car picture, with “Lights and tyres” turned on.
- Tyre temperature, if turned on, now also updates while driving (every 10 seconds; in P every 5 as before).
- The consumption chart no longer breaks off at low speed. Fixed by rocchellid.
- USB music: track covers, when the car provides them, and Turkish titles shown correctly.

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

#### 1.0.2
New
- FM radio: hold ‹ or › for half a second to seek the next station, as in the stock radio; a short tap still jumps between saved stations. If the frequency does not change within 4 seconds of a seek, it moves to the next station in the list
- Temperature arrows always coloured, day and night: orange to raise, blue to lower. The “Coloured arrows” option is no longer needed and has been removed
- Brake light on the car picture, with “Lights and tyres” on: it lights up when the car regenerates more than 2 kW (consumption below −2 kW) and goes off above −1 kW. It is only a visual effect
- Reduced margins: 8 above the bar instead of 10, as on the SWI68
- New option in Media and navigation, off by default: “One player only when the big panel is busy”. With a map or app in the big panel, the music stays only in the bottom bar
- Climate menu: “Air direction” now also has “Windscreen only”, with the same command as MG4 Clima. If the car does not accept it, it leaves the cycle
- Workshop mode shared with MG4 Store: when the Store turns it on for all apps, the launcher follows it and leaves it by itself at the end
- New recirculation icons (inside, outside air, automatic), drawn by rocchellid
- New option in Media and navigation, only with MG4 Link installed: when Android Auto connects, the right panel shows the map (off by default; idea and code by rocchellid)

Fixes
- Radio logos: removed wrong matches that showed another station's logo (Portugal and other countries). Portugal has a new hand-written list of names, with the RDS names seen in the logs. A station that broadcasts only its frequency, without an RDS name, stays without a logo: it cannot be identified
- Instant consumption bar with “Both”: it appears right away at start-up (empty until the first value arrives)
- Reversing camera at start-up: an R read for a moment at start-up counts only if confirmed. The Home button always brings the launcher back, except in R with the camera really visible
- Tyre temperatures: while driving the last valid value stays (up to 10 minutes), they no longer disappear
- Logos: matching by the start of the name only counts at the end of a word and with a single candidate; a station no longer inherits another station's logo; “Update” also clears the cache
- Audio resume at start-up: if the source was paused when the car was switched off, it stays paused
- Navigation app in the panel (ABRP, Waze, Google Maps): if the picture stays frozen for more than 20 seconds while driving, the app is revived by itself
- Android's fallback home (first setup) left active after an update: the launcher becomes the default home again, never leaving the car without a home
- Diagnostics: no more false ✗ for buttons not on screen; new lines for air direction, consumption, workshop, reverse, tyres, logos, resume, panel and gestures
- Climate and driving controls: after a tap, the value shown for a moment no longer mixes up different services that use the same number (for example the driver's seat level)
- Big radio panel: always shows the station name, like the bottom bar (RDS or DAB name if available, otherwise the frequency)
- National holiday: uses the same country as the radio logos (chosen by hand or automatic), not just the system region. An Italian car with region “it-CH” no longer shows Switzerland
- Lights on the car picture: the switch now works the right way round. On = headlights and turn signals visible, off = nothing (off by default). Tyre temperature follows only its own switch
- Diagnostics: new lines for logos, radio search from the panel, lights, arrows, holiday country and margins; study readings (log only) of the second HDMI screen, the ★ steering-wheel buttons and the SOS button, automatic high beam and traffic sign recognition (their buttons will come once it is clear which value turns them on)

#### 1.0.1
New
- Theme-aware icons: in the light theme MG4 apps show their light icon (e.g. MG4 Clima), in the dark theme the dark one; Android Auto, CarPlay and other apps keep their original icons
- Bottom bar: app shortcuts are the same size as the other buttons; Radio also stays in the large bar
- New “Reduced margins” option in Settings › Appearance, off by default: less space around the panels, so the home screen fills the display better
- Radio: with Radio active, a tap on the media panel (outside the buttons) opens MG4 Radio, if installed; favourites scroll with your finger without starting a station
- MG4 Energia: when it replaces the original Energy app it opens directly, without the SAIC screen flashing first
- License: new entry in Settings › System with the full GNU GPL-3.0 text and the list of third-party parts
- Pull-down panel and app list: the gear uses the large button shared by all MG4 apps

Fixes
- “Always hide the system dock”: the SAIC side bar is hidden only in external apps and stays in the original SAIC apps
- More accurate diagnostics: the reverse check counts only events of the installed version, the radio check no longer mistakes the RDS name for a station change, the start-up check waits 60 s while Android is still finishing its first-time setup
- Indicator camera: turn-lever reading rewritten with new code, same behaviour (idea by lukeet332)
- Study readings (log only) for automatic high beams, traffic sign recognition and the Android Auto and CarPlay projection

#### 1.0.0
Fixes
- Start-up: the waiting screen of the first seconds has been removed. It was derived from MG4Dash and, with both apps installed, it may be the cause of the freeze on the MG logo reported on two cars. Android's own waiting screen is now shown during the first seconds
- Other launchers: if you choose another launcher as home, MG4 Launcher does not take its place back. When you install a new one, Android's question about which one to use is left to you. To go back to MG4 Launcher: Settings › System › *Use as default home*
- Starting with reverse engaged: if the launcher opens before the gear is read, it moves away from in front of the camera
- Reliable start: the MG home screen is turned off only if Android has its own waiting screen; otherwise it stays on
- Crash safeguard rewritten: if the launcher closes several times in a row right after opening, the MG home turns back on by itself

#### 0.6.4
New
- Home screen car redrawn from the 3D model, with the four wheel designs (black 16", Aero 17", Luxury 18", XPower 18") built into the image. The chosen wheel changes the image at once and is shared with the other MG4 apps
- Charging animation for each wheel design: the package for the chosen colour and wheel is downloaded (automatically on Wi-Fi, after confirmation on the car's mobile data). Until it is available, the Aero 17" package is used if already present
- Android Auto in the map panel via MG4 Link: with MG4 Link installed and an Android Auto phone connected the map appears in the panel. Option in Settings › Media and navigation, on by default. With CarPlay, without MG4 Link or if MG4 Link does not respond, the panel shows the music
- New Sounds section: control clicks and lock/unlock sound, both off by default. The door lock is only read; no sounds during calls, lock and unlock play only with the car stationary (contribution by lukeet332, PR #73)
- Smoother gestures: pages and the top panel follow your finger (contribution by lukeet332, PR #72)
- MG4 Store built into the launcher always at the latest available version

Fixes
- Driving profiles: an automatic profile (ignition or phone) does not change ACC and TJA while driving; the change is applied at the first stop in P, if that profile is still active. From manually selected profiles and the Drive group button it stays immediate, never in reverse
- 360 button: if the app chosen in Settings › Car › Camera does not open a notice appears, without opening the original camera instead
- Reverse: a reverse engaged right after another is handled as a new one; more reliable re-check when the car closes and reopens the camera
- Camera safety: the "once per ignition" repair follows the car's real ignition and is not repeated if the launcher restarts
- Stability: safer home screen rebuild with the indicator camera active

#### 0.6.3
New
- Android Auto and CarPlay: with the phone connected the right panel shows the music (cover, title, progress, controls); they open full screen from the bar icon or the tab at the top. Android Auto and CarPlay inside the map panel are suspended in this version
- Driver assistance: ACC and TJA can also be changed while driving, from the button and from the driving profiles; never in reverse. Only the mode changes, and the value is read back after the command
- Launcher icon in two versions: dark in the night theme, light in the day theme

Fixes
- Camera: a reverse counts as answered if any camera appears, also as a window above the other apps (MG4 Camera Mod, MG4 Vista) or with the system fast reverse camera. The automatic switch to Original only happens if no camera appears for two reverses in a row. If a 360 app turns the original camera off again, the launcher no longer re-enables it and shows a notice; it tries again when the choice is changed in Settings › Car. Users with Original chosen by the 0.6.2 check go back to Automatic
- Reverse: when the car closes the camera, the return to the launcher is no longer reported as an error or interrupted
- Music: with Android Auto the track bar now moves forward instead of staying between 0:00 and 0:02
- Day/night theme: checked every 10 s, at most one change per minute; tunnel below 10 lux for 20 s, exit after 5 s of light. No more night theme in broad daylight in covered car parks
- Stability: fixed the launcher closing when the time is updated with a holiday theme active

#### 0.6.2
Safety
- Reverse: the launcher never opens or forces a camera. In R the camera is handled by the car with the original camera or by the chosen external app (MG4 Vista, MG4 Camera Mod, DriveHub). In R, in the 3 s after it and while a camera is in front, the launcher does not come to the front and does not open apps; outside R the Home key always goes to the launcher
- Camera: a single choice for reverse and the 360 key in Settings › Car (Automatic by default, Original, installed external apps; «Other app…» and «Hidden» only for the 360 key). With Original the original camera is re-enabled even when an external app is installed
- Camera safety: at start-up and in P, with the car stopped, it checks that the camera is ready. It re-enables disabled parts of the original camera or starts its service, once per start-up; if the external app does not appear for two reverses in a row it switches to Original with a notice. «Repair the camera automatically» switch, status and latest repairs in Settings › Car, item in the function check

New
- Seasonal themes, each in its own period and with its own switch: Christmas, New Year (fireworks and the new year), Valentine's Day, Carnival, Easter (calculated date), Halloween and the national day of the system country. Settings › Look and language › Holiday themes, with a 10 s «Try» and «Falling animation»
- What's new window with shorter texts and a professional tone

Fixes
- Settings › Look and language no longer closes the launcher
- CarPlay and Android Auto in the panel: no empty lilac or black band above the map. A new measure only counts if two readings in a row agree; switching CarPlay ↔ Android Auto or phone starts the measure again

#### 0.6.1
Safety
- Reverse: the safety net no longer gives up after 3 attempts. While the lever is in R and no camera is in front, the camera is brought back every half second, even if Android brings back the launcher (at start-up) or another app (CarPlay, Android Auto, MG home). A launcher that comes back in front in R leaves right away. The turn-signal camera closes as soon as R arrives and never opens in R
- Updates: the downloaded APK must match the sha256 written in latest.json, otherwise it is not installed

New
- CarPlay and Android Auto in the map panel take the shape of the picture: the map sits on top, whole, with no bands, cuts or stretching; below there is a strip with the music (cover or logo, title, previous / play / next) and the Map/Media switch. If the picture is narrower, the map uses the full height with side bands. Navigation apps keep the whole panel
- The useful area is measured better: from the system video and, if that does not add up, from the pixels (the empty band on top is gone). Until it is measured «Connecting…» is shown, never the empty band. MG4Link recognised and given the panel size
- The option is now called «Android Auto / CarPlay in the map panel»; the Fill / Whole / Stretch choice is gone (no longer needed)
- Holiday theme (Settings → Look and language): Automatic by default, from 8 December to 6 January. Lights on the panels, falling snow (stops when driving above 5 km/h, during calls and in reverse), snow on the car roof, a small tree, striped battery bar, golden border, «Happy holidays»
- Gestures: «Swipe down from the top centre» can open the climate (MG4 Clima or the original); the sides keep the quick panel. Works over full-screen CarPlay and Android Auto too

Fixes
- Quick panel: the Wi-Fi tile no longer disappears when the command fails (the Wi-Fi settings open). No tile disappears because of an error
- Quick panel that sometimes did not come down: taller start area on the home, short swipes accepted, gesture restored after a system panel
- SAIC side bar: with «Always hide the system dock» it stays in the original launcher; values written by other apps are kept
- Day/night theme: follows the headlights in about 5 s (before, over a minute), a single switch at dawn and dusk, starts with the theme of the last trip without flashing, and no longer reverses a change made by the car
- Diagnostics: permissions explained when the launcher is installed as a normal app, camera turned off by MG4 Camera Mod no longer marked as an error, log relay 502 errors no longer marked as errors
- Read-only study of the instrument cluster (screens, free area, page, car and AllGo services): log only, nothing drawn on the cluster
- Cleaner logs (denied tyre sensor permission written only once); build: CLAUDE.md says where to get MG4 Store; removed a test that did not apply to this variant

#### 0.6.0
Safety
- The launcher no longer covers the reversing camera. Before, at start-up it could open over MG4 Vista, the original camera or other 360 apps. Now it does not come to the front or open any app while the lever is in R, in the 3 s after, or with a camera in front (only commands tapped by the user work outside R). One single camera list for the whole launcher
- Safety net: if the original camera it opened stays under the launcher, the launcher steps back and reopens it (at most 3 times). With a 360 app installed it waits 1.5 s more, so two cameras never open on top of each other
- New check «Camera never covered by the launcher» in the diagnostics

New
- Map panel: CarPlay and Android Auto fill it with no bands («Fill» mode, default; the cut is on the right, the left column stays whole). In Media and navigation → «Fit in the panel» you can also choose «Whole» (everything visible, with bands) or «Stretch». Remote tuning with releases/riquadro.json
- The start-up (or phone) profile is applied while driving too, for the settings the original app allows while driving. The others (Custom, ACC/TJA) are applied by themselves at the first stop in P. Small notice at the top
- Home: «Tyre temperature» below the pressure, new option, off by default

Fixes
- CarPlay: the track bar no longer jumps back to zero (Spotify)
- Diagnostics: update read at the last successful try, dock hidden also with another app's value, home returns without counting the start-up resume (which no longer changes the station if the radio is already playing), DELETE_PACKAGES optional with an explanation, quick apps that cannot be opened flagged in the settings
- Reboots: one line for the boot reason and a summary of the programs closed in the last 10 minutes

#### 0.5.9
Fixes
- Map panel with CarPlay and Android Auto redone: the video (measured at every connection, without the empty band at the top) is scaled to fill the panel keeping its proportions and starts from the top left corner; everything is computed on the final size of the panel, and touches follow the same path. Before, Android Auto ended up bottom right under a black area
- Map panel: the full screen button is now at the bottom right (at the top it was covered by the Bluetooth and Wi-Fi row). With «Touch in the panel: controls the app» the touch goes to the app, with «opens full screen» it opens as before
- When the phone connects, a panel that has already started is no longer reopened full screen by mistake; if the panel does not start, the home retries and the log says why
- Map panel log lines written only when the size is steady: no more hundreds of identical lines
- Restarts: the report keeps the process and the full tombstone message, 200 kernel log lines and the boot reason where Android allows reading it
- Reverse gear: the backup camera opens after 1.5 s instead of 3

New
- «Show only the map in the panel (without the CarPlay bar)» in Media and navigation, off by default
- Wireless charging icon without a switch: it appears by itself next to Bluetooth and Wi-Fi (home and top panel) when the phone is charging or there is a warning
- «ADB debugging» in Settings → System, with the MG4 ADB app (USB and Wi-Fi, Wi-Fi only with the car parked)
- Default navigator → «Other app…»: CarPlay / Android Auto apps too (like MG4CPlay) and «Show all apps»
- Icons with the same stroke everywhere; X and gear as the model for all MG4 apps (docs/modello-x-ingranaggio.md)

#### 0.5.8
Fixes
- Android Auto in the map panel: the launcher reads where the app really draws the video and shows exactly that part, with bands where needed (before: black band at the top and map running off the bottom and right); touches follow the same correction
- Reverse gear: if no camera is in front after 3 s, the launcher opens the original camera; it does not re-enable receivers turned off by other apps, but the log says which app answers the R
- Gestures and panels never in reverse, during calls or over MG4 Vista and the other 360 apps
- Unexpected restarts: in the «Cause according to Android» section the entries of an earlier boot are marked as such, and DropBox is read again 2 minutes after boot (scatola.causaRiletta line)

New
- Gestures on for everyone (bottom edge also over Android Auto and CarPlay, top panel, quick menu): only once, then your choice in Settings → Gestures stays
- Phone wireless charging icon on the home screen (off by default, only on cars with the pad): phone charging or a warning with the reason
- «Close the climate panel when it drops by itself» (experimental, off by default): it closes only after it has appeared and never if you opened it
- Read-only SystemUI study for 14 days: bootloader state, climate panel and top panel read with a targeted dumpsys, climate power-on from the service event

#### 0.5.7
Fixes
- CarPlay and Android Auto in the map panel are shown whole, nothing cut off; «Open full screen» moves the projection to the main screen instead of leaving it black
- Station list: a tap plays exactly the station you touched, even with stations that keep changing their RDS name; the list is no longer rebuilt under your finger
- Opened apps (quick apps too) stay in front: launcher windows over apps are no longer mistaken for the launcher, so the floating Back button and gestures don't disappear
- Unexpected restarts: correct classification (a parked car no longer shows as «driving»), the last car line is written at shutdown too, and the report includes a «Cause according to Android» section (DropBox, last_kmsg, pstore, technical text only)
- More stable turn-signal camera: new surface on each activation, no pause after an error, upright image, lever read by events (contribution by lukeet332, PR #61)

New
- 360 button: choose the app among Automatic, original 360, MG4-360-Camera-App, MG4 Vista and MG4 Camera Mod (only the installed ones); if the app doesn't open within 3 s the original one opens
- «When the phone connects» option: CarPlay / Android Auto full screen (default) or in the map panel
- Read-only studies, for 14 days: windows, climate screen at start-up, SystemUI (no commands to the car)

#### 0.5.6
Fixes
- The Home key never changes the station

#### 0.5.5
Fixes
- The Home key no longer changes the radio station

New
- New icon
- Lights and tyres on the car picture (turn it on in Settings)

#### 0.5.4
Fixes
- The system dock no longer shows when you open the top panel
- Restarts reported only when they really happen
- Turn signal camera also with MG4 Vista
- Fewer calls to the radio, more stability
- Android Auto and CarPlay in the map tile without distortion or cropping

#### 0.5.3
- Logos, favourites and DAB list in a folder shared with MG4 Radio
- The Radio button opens MG4 Radio when it is active

#### 0.5.2
Fixes
- The top panel no longer opens the system side menu
- Updates and packs: right away on Wi-Fi, on the car's data it asks first

#### 0.5.1
Fixes
- More reliable weather: asks for the approximate location when needed
- Black box without false alarms when the car is stopped
- Climate menu: the "Open climate" key writes a single log line

#### 0.5.0
Fixes
- **Black box**: no more false "unexpected restarts". A normal shutdown stays normal even if Android writes a few more
  lines afterwards; the automatic report is sent only with real evidence (a system crash, or the car on in the last
  line). Radio calls are written only when something changes, plus a summary every minute; no more empty characters in
  the files and logs.
- Function check: no ✗ for other people's errors (crashes of the previous version, 360 app without preview, no
  internet, uninstalled quick apps, steering wheel keys not pressed).

New
- **New top panel**: time, date, weather, status icons, large brightness bar and 8 tiles (Wi-Fi, Bluetooth, mobile data,
  hotspot, night theme, edge gesture, navigation voice, screen off). Tap = on/off, long press = settings. Choose which
  ones and their order in Gestures; it follows your finger when you open it.
- **Weather** next to the outside temperature, with one word ("partly cloudy", "risk of ice"…). From the built-in
  weather app or from Open-Meteo with an approximate position that is never saved; frost and heat also without
  internet. It can be switched off in Home.
- **8-key climate menu**: AUTO, A/C, recirculation, air direction, demist, rear window, quick defrost and a key to open
  MG4 Clima or the climate panel.
- **Buttons under the car and Driving group items**: choose which ones to show and in what order (by dragging). With all
  buttons hidden, the car takes the space.

#### 0.4.4
Fixes
- The launcher no longer crashes at start-up, before unlock (it happened three times at every boot since 0.4.1).
- **Black box**: the launcher keeps the latest events in a small memory (128 kB at most). After an unexpected restart of
  the infotainment it sends on its own what happened before (only with "Automatic log upload" on). The diagnostics have
  a new "Previous start" section.
- Crashes from before a restart stay in the log (the crash buffer is read by time, no longer by number of lines).
- The **Default navigator** setting is back in proportion (buttons under the text). The same for "The 360 button opens",
  "Panel next to the climate" and "Workshop mode".
- Diagnostics without false errors in the permissions: those of apps not installed or optional ones don't count.

#### 0.4.3
- **Intelligent battery heating while driving too**, as in the original app (issue SWI68 #37, thanks to
  **confor1max**). State read before the command and after 2 s; if the car does not accept it, the message says so.
  When on, the button is all **red** (charging bar, Driving group, quick menu) with a red dot on the Driving button. New
  button in the **quick menu**.
- **Indicator camera in the car card** (PR #56 by **lukeet332**, thanks!): with the turn signal the car card fades into
  the side camera of the 360 app and then back. Off by default (Settings → Home); the option appears only if the 360
  app with the preview is installed. The original camera is never touched.
- **Bottom-edge gesture**: whoever had turned it off by hand finds it off; it stays on by default for whoever never
  chose. Aligned with the other versions.

#### 0.4.2
- Aligned with the other versions: after the update the news of this round appear, with how to turn off the
  bottom-edge gesture (Settings → Gestures).

#### 0.4.1
Fixes
- **Radio with the car off**: if the infotainment wakes up by itself with the car off (for example while charging),
  nothing starts any more. The saved source resumes only when the car is really on, **once per trip**, never over
  CarPlay or Android Auto; the Home button never touches the source. New option "Resume audio at start-up".
- The **CarPlay/Android Auto** chip among the sources switches only the audio, without opening the screen.
- **Apps in the map panel** (ABRP, Waze…): taps control the app, a button opens it full screen, the app stays alive and
  if it jumps to full screen the panel closes.
- Reverse: the camera has 6 s to open; DriveHub Kamera and MG4 Camera Mod count as 360 apps.
- Function check: the "Log" line looks at the last real upload.

New
- **Driving section** and Driving group: drive mode, regeneration, Custom settings and brake pedal response (formerly
  "Brake pedal"). Drive mode and regeneration while driving too, Custom settings only when stopped; on the SWI133 the
  commands go the same way as the original app.
- **Driving profiles** (up to 5): at start-up, with the phone or by hand; export/import to a file.
- **Quick apps** next to Map/Media: from 0 to 3.
- **Battery heating** in the Driving group too (optional, in the warm colour when on).
- **Bottom-edge swipe** like MG4 Swipe, over any app, even without the accessibility service; on by default for
  everyone (whoever had turned it off in the settings finds it off).
- **Instrument cluster module**: consumption, power or tyres instead of the Navigation or Media page (off by default).
- Ideas taken from **MG4 Control** by **SliDeeN** and from **MG4 Swipe** by **Tommasov**.

#### 0.4.0
- **Intelligent battery heating**: it can now be turned on and off from the launcher too (it was read-only), with the
  same rule as the original app (value 0 = on). Only when stopped, with a read-back; the launcher never turns it on by
  itself. New "Battery heating" button among the home charging buttons.
- **Automatic theme decided by the sun**: in daytime it stays light even with the headlights on; with the sun low,
  headlights on bring night forward; after sunset it is dark.
- **Android Auto in the map panel** (Media and navigation): Off, from the launcher, or with **MG4Link** (thanks to
  **lukeet332**). A tap opens it full screen; never during a call or in reverse.
- **Pull-down panel**: Wi-Fi, Bluetooth, hotspot and mobile data, if the car lets them be controlled.
- **360 camera**: if another 360 app is installed (MG4 360, MG4 Camera Mod) the launcher no longer touches the original camera.
- **Radio at power-on**: if the radio service has no station yet, the launcher tunes the last one you listened to.
- **Function check** without false errors (headlights not ready yet, no internet); log upload more patient on slow
  connections.
- Time bar that moves with **Spotify** too; **MG4Link** in the app list when it is installed.

#### 0.3.9
- The original 360 camera is always restored if another app had disabled it.

#### 0.3.8
- **Settings reorganised into 8 sections**; tests, diagnostics and logs in System → Tests and diagnostics.
- **Edge gestures**, floating Back, quick menu and panel from the top (all optional).
- **LKA and One Pedal** while driving too; intelligent battery heating status in Settings → Charging.
- No more **"Always / Just once"** question; the system theme always follows the launcher.
- The **radio** no longer starts under Android Auto; **charging animation** flow only when power is flowing.
- Cleaner **media panel**, progress bar that moves with Android Auto, new "Playing app" source.
- **Coloured temperature arrows**; unreadable radio names and the log queue fixed.

#### 0.3.7
- **Safer log upload** (through a relay server).
- **Full diagnostics**: a button in Settings → System collects and sends everything needed to fix problems. It also
  runs by itself once per version (optional, read-only).
- More accurate **function check** after start-up: it waits for network and services instead of reporting errors.
- **System bars** fixed during calls (thanks to **lukeet332**).
- **Cover art with CarPlay**, when the phone sends it.
- **Instant consumption** next to the battery (optional).
- More reliable **Android Auto and radio** at start-up.

#### 0.3.6
- Android Auto, USB stick and radio work normally at start-up (the dongle restart only acts with a real dongle);
- Turn off the car from the settings (only in P, checked again before the command);
- The car panel can be hidden;
- Navigation in a window inside the map panel (experimental);
- Manoeuvre icons;
- Charging animation: Simulate charging button, much faster preparation and a log sent automatically on the first charge;
- Android Auto and CarPlay among the sources while the phone is connected, with title and artist (and cover, if found);
- Bigger song and station text;
- Swipe up to go back (optional);
- Swipe down from the top in full screen (optional);
- Choose the 5 buttons of the charging bar;
- Dark theme when the headlights are on (optional);
- Air direction, front demist and rear-window heating in the Climate menu (thanks to sommistica);
- No more false station error.

#### 0.3.5
- **Charging animation**: it now really starts when you plug in the cable with the screen on. Before, it mistook the
  dashboard being on for READY and stayed still; now it only stops with real READY, while moving or out of P.
- **Cable plugged in** recognised even when the socket signal says "unplugged" but the car is charging; same rule for
  the "charging" text on the home.
- Feature check with the "READY read" test.
- Settings stay in place even after a pause and the animation pack downloads again by itself when it is updated
  (already since 0.3.4).
- Translations checked in all 8 languages.

#### 0.3.4
- **Safe uninstall**: "Uninstall" turns the original MG home back on, checks that it is really active and only then
  removes the launcher; while the confirmation is on screen the launcher no longer switches it off again. Opening the
  Android settings also turns the MG home back on in advance. If you are already stuck on "Smartphone starting", the
  small **MG4 Ripristino Home** app ([MG4HomeRescue-1.0.apk](https://github.com/ernestomicco2026-cell/Mg4-Launcher-SWI68/raw/main/releases/MG4HomeRescue-1.0.apk)), valid for every software, turns the original
  home back on.
- **System-wide day/night theme**: the launcher now decides it (manual choice, headlights, sunrise/sunset) and writes
  it to the system, so the climate panel, MG4 Control, MG apps and the pull-down panel follow by themselves.
- **Headlights read from the car** (side lights and dipped beam): headlights on the drawn car and a more accurate theme.
  Before, side lights switched on were not recognised.
- **New home**: Map/Media at the bottom, before the favourites; FM/DAB back under Radio; bigger source buttons, each
  with its own background. CarPlay and Android Auto only in the bottom bar, with their original icon.
- **Station list** easier to read, higher up (next to FM/DAB) and to the right; whole rows only.
- **Car drawn from the 3D model**: the same car as the charging animation, in the same pose and colours, so the switch
  to the animation is seamless. Colours, wheels, black roof and lit headlights are still there.
- **Settings**: changing an option keeps the page where it was, instead of jumping back to the top, even after a pause.
- **Uninstalling apps**: long-press the icon of an app you installed → "Uninstall", with confirmation. System apps, MG
  apps and our own apps are protected.
- **"Extra large" size** fixed: every source keeps its label, radio buttons no longer cut, bottom bar text no longer
  truncated; text, buttons, favourites and list grow with the chosen size.
- **Charging animation**: when you plug in the cable the car comes to life (plug-in, charging, charge complete,
  unplug). The pack for the chosen colour downloads by itself, and downloads again by itself when it is updated; it can
  be switched off in the settings.
- **MG4 Store included**: on the first start it installs itself if missing, then it updates on its own.
- **Choose your audio sources** and **your navigation app** (Google Maps, Waze, ABRP...).
- **Radio at start-up** more reliable: it waits until the tuner is ready (up to about a minute).
- **Return after reversing**: brings the window that was already open back to the front, without restarting apps.
- Feature check with the "system theme", "headlights" and "charging animation" tests; Radio Fix patch log.
- The 0.3.3 "Order at the top" option is no longer needed and has been removed.

#### 0.3.3
- **Day/night theme**: on cars where the system is always stuck on "night" the launcher now notices (uiMode that hasn't
  changed for 12 hours of power-on and contradicts the sun) and follows the headlights and sunrise/sunset. No more
  night theme in broad daylight. The manual Day/Night choice still takes priority.
- **FM/DAB** back next to the radio controls, as before, and bigger.
- **Order of the controls at the top** of the right panel, new option in Settings → Home: "Sources, then Map/Media" (as
  before) or "Map/Media, then Sources", handy if you use the screen with your right hand.
- **Panel next to the climate** can be configured (Bar and buttons): Media as before, up to 6 phone favourites to call
  with one tap, or up to 6 app shortcuts.
- **Radio**: the station list updates by itself after a search and when you come back from the Radio app; if it's
  empty, favourites are shown.
- **Bluetooth at start-up**: music restarts only once the phone is really connected (up to 30 s wait); title and artist
  come from the phone first, then from the system.
- **Inside temperature**: Automatic / Show / Hide; if the car doesn't provide it the option disappears by itself.
- **Updates**: if there's no network yet at start-up, the check runs again as soon as it arrives (or after 2 minutes),
  no longer after 6 hours.
- **Feature check** in Settings → System: checks, read-only, what works on this car (services, temperatures, theme,
  USB, Bluetooth, stations, steering wheel buttons, climate panel, updates, logs) and lets you send the log.
- Fixed a crash when opening an app without an activity name; if the app chosen for a button is gone, the default
  button comes back.

#### 0.3.2
- **After reversing** the launcher reopens the app you had open: CarPlay, Android Auto (also through a box or
  dongle), the navigator or another app. It doesn't if you press Home or pick another app meanwhile, if the camera
  stays open for more than 5 minutes or if the phone/box is no longer connected. Can be turned off (Startup and apps).
- More robust **day/night theme**: follows the system and, when needed, the car's headlights or sunrise and sunset;
  it waits one minute before switching. The manual choice always wins.
- **Media card**: the FM/DAB choice sits under the Radio button, linked to it, and appears only with Radio; the
  controls have more room. With «None» as the top-right button the sources always show their label.
- **Audio at start-up**: resumes the last source really used (Bluetooth, radio, USB, CarPlay/Android Auto); radio
  really starts (Play button too) and Bluetooth retries before opening the Music app. Bluetooth track cover when the
  phone sends it.
- **Radio not ready** at start-up: automatic retries, no errors.
- **Inside temperature** can be turned on again: only from a valid source, otherwise «--» (never the outside one).
- More compact outside temperature, **headlights on** in the car drawing, bigger tyre pressures, smoother animation
  to the Apps screen, **360°** icons with the text (USB Video with the film icon).
- **Charge limit**: automatically only if the car supports the command (Automatic / Show / Hide). **Scheduled
  charging** among the charging buttons, only if the car supports it.
- **Top-right button** of your choice: CarPlay/Android Auto, an app or none.
- **Automatic updates** and important remote notices.

#### 0.3.1
- The settings menu scrolls again and the updates section is always reachable

#### 0.3.0
- **Screen's touch Home button**: fixed, now always returns to the launcher.
- **Physical Home button**: now closes any open window (settings, apps) instead of leaving it on top of the home.
- Configurable **distance unit** (automatic, km or miles) for range and navigator distances.
- **Climate icons**: the bottom bar and the Climate/Comfort panels now use the official MG4 Clima icons (A/C, AUTO,
  recirculation, heated seats and steering wheel), with color and highlighted background by state (on, warm, off,
  unavailable), day and night. Added a **Front defrost** tile to the Climate group.
- **CarPlay / Android Auto**: the whole card now opens it, not just the button.
- **Unlock charging socket**: new always-visible button on the charging bar, with confirmation before sending it;
  it explains itself if the socket status isn't known yet.
- **Reorganized settings** (Bar and buttons, Radio and logos, Startup and apps sections), a **360 button** you can
  choose what it opens, a **personal logos folder** from USB, and a **default navigator** for the map panel.
- **Automatic radio logo country**: more reliable order (RDS/DAB → language and region agreement → time zone → region).
- **Offline network**: log upload, update checks and logo packs now share a single growing back-off pause.

#### 0.2.8
- **CarPlay/AA dongle restart**: phones connected with a cable (iPhone, Android Auto) are no longer reset. It only acts
  on wireless dongles recognized by name (e.g. smartlinkBox, OKBox, AAWireless, SmartBox, AutoKit) or already seen in a
  session with the dongle's name; CarPlay dongles that show up as an iPhone are recognized after the first session.
  With a phone connected the USB port is left alone. The log shows why each device was excluded.
- **Speed**: the launcher grants itself the speed permission; if the car doesn't allow it, speed is no longer read
  and this is written to the log only once.
- **Certificates**: added the USERTrust ECC and Sectigo R46/E46 roots (besides USERTrust RSA) for logos, updates and
  log upload; the log shows the exact cause of connection errors.
- **Android first-time setup**: if the home turns out to be Android's first-time setup, the launcher recognizes it,
  writes the setup state to the log and doesn't treat it as the MG home.
- **Logs**: nothing is sent from phones, emulators or unrecognized firmware.

#### 0.2.7
- **App screen**: separate size for icons and text (larger), chosen in settings.
- **Dongle**: the log records whether the dongle reappears after the reset.
- **Certificates**: added the USERTrust RSA (Sectigo) security root for connections to GitHub.

#### 0.2.6
- **Reliable start**: the launcher becomes the system home and always starts when the car turns on and with the Home
  button. Only the main screen of the MG home is turned off (the rest of the MG app keeps working); it comes back by
  itself with workshop mode, the switch turned off, "Uninstall", opening the MG home on purpose, or if the launcher
  closes 3 times in 3 minutes. It can be turned off in Settings › System.
- **More reliable start**: opening the MG home on purpose no longer blocks the next start; if the MG home doesn't
  show up the launcher opens anyway; if another app removes its accessibility service it puts it back; warning if
  another launcher is installed.
- **Radio logos**: Australia and South America (downloadable packs), and the country can be typed by hand (Code button).
- **Heated seats in the Comfort panel**: 3 → 2 → 1 → off like the single buttons (before, "off" didn't stay);
  with right-hand drive the driver is on the right and each tile controls the seat in front of it.
- **System climate panel**: with MG4 Clima open it closes by itself as soon as it appears.
- **CarPlay / Android Auto**: opens with a single tap and has its own icon in the bar while the phone is connected.
- **Settings**: removed the blank space between Car panel and Bottom bar.

<details>
<summary><b>Older versions</b></summary>

#### 0.2.5
- **Driving group** in the bar (car icon between the lane lines): LKA, One Pedal, **driving assistant** (Off / ACC / TJA)
  and **brake pedal feel** (Comfort / Medium / Sport) in a single panel, only the controls the car has. Assistant and
  pedal can only be changed with the car stopped.
- **3-state recirculation** like the original climate app: Inside → Outside → Auto, with a changing icon.
- **Inside temperature removed**: the car does not send it to the screen (the "ambient" value was the outside
  temperature). The settings explain why.
- **Apps page**: with **Modifica** (Edit) you can now hide the car apps too, not only the installed ones.

#### 0.2.4
- **Fan set to OFF**: the car doesn't accept the fan at 0 and put it back to 1 after a moment. Like the original app,
  the fan goes from 1 up and OFF now really turns the climate off.

#### 0.2.3
- **Choose your wheels** in the settings (Car, under the colour): 16″ black covers, 17″ Aero two-tone (standard),
  18″ Luxury / Trophy and 18″ XPOWER. They show on the car in the home and in the preview.
- **More reliable outside temperature**: the launcher checks the firmware validity flag, like the original panel, and
  no longer shows invalid values such as -40°.
- **Inside temperature hidden**: the car doesn't provide it through the standard properties. The one called "ambient"
  is the outside temperature, which used to show as inside with the option on. The launcher now looks for it among all
  the car properties and writes what it finds in the logs, so it can be added in a future version.
- **CarPlay / Android Auto dongles**: those that show up as an iPhone or an Android phone (e.g. SmartBox) are now
  recognised too. If no session starts after the delay, the device is restarted.
- **What's new popup for every version**, with that version's news.

#### 0.2.2
- **Climate button**: if [MG4 Clima](https://github.com/ernestomicco2026-cell/HVAC-Clima-MG4) is installed it opens it
  directly (the new Tesla-style climate screen), without briefly showing the original climate. Without MG4 Clima
  everything stays as before.

#### 0.2.1
- **The home opens by itself at start-up**: the logs of this version show the MG home often arriving *after* the
  launcher (up to 223 seconds later), when the start-up check had already ended. Now, until the MG home has appeared,
  the launcher waits for it (up to 6 minutes) and then comes back to the front; *Press Home automatically* also
  retries instead of trying once. Rear camera, CarPlay/Android Auto, calls and an MG home opened on purpose are left alone.
- **No more crashes at start-up**: before the system is unlocked the launcher settings can't be read; the launcher now
  waits for the unlock instead of closing at every start.
- **Large battery percentage** (Settings → Home): swaps km and percentage.
- **Bigger, brighter inside/outside temperature and battery percentage**, easy to read while driving.
- **Uninstall from the car**: Settings → System → *Uninstall MG4 Launcher*. It restores the original MG home as
  default and removes the launcher, no computer needed.

#### 0.2.0
Same changes as the SWI68 versions 0.8.2 and 0.8.3, with the SWI133 services, checked on the `SWI133-29176-1300R36`
firmware.
- **Grouped buttons** in the bar: **Climate** (A/C, AUTO, recirculation) and **Comfort** (heated seats and steering wheel,
  only those the car has). One tap opens a panel with big tiles above the bar (it closes when you tap outside or by
  itself after a few seconds); seats go off → 1 → 2 → 3 → off. Long press: A/C or driver's seat. They also work with the
  large bar, which now has the mini player again. They can be turned off in settings (*Grouped buttons*).
- **LKA** (lane keeping) and **OPD** (One Pedal Drive) in the bar, with the car's real state: manual command only, nothing
  automatic at start-up. They only appear if the car has them; they can be hidden.
- **Radio logo packs per country**, for FM and DAB: downloaded once from this repository (with an integrity check) and
  then they work offline; automatic country (from the car's **time zone**, then the launcher language, confirmed by DAB
  stations) or one or more countries of your choice, *Update* and *Delete* in settings, install from a USB stick. DAB
  names starting with `#` and station variants (e.g. RTL 102.5) find their logo.
- **Station names always shown**: the station list and the favourites always show logo, name and frequency (or DAB+).
  Only the large cover keeps the logo on its own, with the name next to it.
- **Restart of a CarPlay/Android Auto dongle** that does not connect: only with a recognised wireless dongle (never with a
  wired phone or a USB stick), at most 2 attempts per start, never during a call. Adjustable wait and a *Restart
  CarPlay/AA* button in settings. On SWI133 the MG projection service is restarted too, so the car's apps stay
  connected to CarPlay/Android Auto.
- Lighter launcher: logs without repetitive system lines, unused texts and icons removed, lighter car images (identical),
  logos no longer inside the app.

#### 0.1.0
- First version for **SWI133** (new MG4 Luxury), **experimental**: same design, options, texts and languages as
  SWI68 version 0.8.1, with the services checked on the `SWI133-29176-1300R36` firmware.
- Charging, energy, V2L, climate, heated seats and steering wheel, rear fog, media, radio, CarPlay/Android Auto,
  navigator and tyre pressure use the same commands as SWI68 (checked one by one on the firmware).
- **Climate**: tapping the fan opens the car's Climate panel (on SWI133 it is no longer a separate app).
- **Charging management and Consumption**: open the car's new charging app, on the right tab.
- **Front fog lights**: they cannot be controlled on SWI133, so the button is not shown.
- **Manual** and **online music** (Amazon Music) point to this software's apps.
- Recognises the car software (SWI68, SWI69, SWI132 or SWI133): if it is the wrong one it shows a notice with a link to
  the right version and does not connect to the car.
- Diagnostic logs in the SWI133 folder and updates from this repository.

</details>

<details>
<summary><b>For developers: building, how it talks to the car, notes</b></summary>

#### Building

No Gradle: `./build.sh` uses aapt2, javac (bytecode 8), D8 and v1+v2 signing with the AOSP platform key
(the same as the car's system, test-keys build). The APK ends up in `build/`. The version is in `version.properties`.

**Texts and translations:** all in `tools/i18n.py` (one line per text, 7 languages). After a change,
`python3 tools/i18n.py` regenerates `app/res/values*/strings.xml`, then run `./build.sh`.

Before building, put the two files not included in the repository into `tools/`:
- `android.jar` (API 28) from [Sable/android-platforms](https://github.com/Sable/android-platforms);
- `d8.jar`: it is `lib/jadx-1.5.1-all.jar` from [jadx 1.5.1](https://github.com/skylot/jadx/releases/tag/v1.5.1), renamed.

`keys/platform.p12` is the **public** AOSP test platform key (password `android`). It is not included in the repository: put it in `keys/` before building.

**Publishing a new version:** bump `VERSION_CODE` and `VERSION_NAME` in `version.properties`, build,
copy the APK to `releases/`, update `releases/latest.json` (version, file name and size) and the changelog above,
then commit and push. The launcher checks `releases/latest.json` and GitHub Releases
(tag `vX.Y.Z` with the APK attached) and offers the newest one.

#### How it talks to the car

Services of the **SWI133** software (taken from analysing the `SWI133-29176-1300R36` firmware; the same as SWI68 except
where noted).

| Feature | Service | Notes |
|---|---|---|
| Energy, charging, V2L | `com.saicmotor.service.vehicle` → hub → `vehiclecharging` | same commands as SWI68 |
| Climate, fan, outside temperature | same hub → `aircondition` | temperature 17–33, fan 1–11 / auto |
| Climate panel | SystemUI `com.android.systemui` (StartActivityService) | as the original MG home |
| Charging management and consumption | app `com.saicmotor.hmi.chargesettings` | on SWI68 it was inside Vehicle settings |
| Rear fog | same hub → `vehiclesetting` | front fog lights not available |
| USB / Bluetooth / Online | `com.saicmotor.service.media` | |
| Radio | `com.saicmotor.service.radio` | FM / AM / DAB, favourites, DAB logo |
| CarPlay / Android Auto | `com.allgo.rui` + MediaBrowser `com.allgo.remoteui.mediabrowserservice` | metadata and guidance |
| MG navigator | `com.saicmotor.adapterservice` (GeneralService + notifications) | |

The navigator's map cannot be shown inside the launcher (it is a separate app):
the Map panel shows the guidance and opens the navigator full screen.

#### Notes

- The car image is derived from an official MG photo; trademarks and images belong to their respective owners.
- FM station logos come from [radio-browser.info](https://www.radio-browser.info), a free public database.

</details>

---

> Progetto amatoriale e **non ufficiale**: non è affiliato né approvato da MG Motor o SAIC Motor.
> I nomi MG / MG4 servono solo a indicare l'auto compatibile (infotainment SWI133). Installalo e usalo a tuo rischio.
>
> Hobby project, **not official**: not affiliated with or endorsed by MG Motor or SAIC Motor.
> The MG / MG4 names only identify the compatible car (SWI133 infotainment). Install and use it at your own risk.
