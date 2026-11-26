# Sirena Tapo

App Android minimale che trasforma la notifica d'intrusione di [Tapo](https://www.tapo.com) in una sirena da antifurto.

L'app Tapo avvisa di un'intrusione con una normale notifica push, facile da non vedere. Sirena Tapo la intercetta e fa suonare il telefono come una sveglia finché non la fermi.

> Progetto indipendente, non affiliato a TP-Link. Tapo è un marchio di TP-Link.

<p>
  <img src="screenshot/allarme.png" alt="Schermata di allarme rossa con il pulsante STOP" width="240">
  <img src="screenshot/app.png" alt="Schermata principale con il pulsante Prova la sirena" width="240">
</p>

## Cosa fa

- Legge le notifiche dell'app Tapo (`com.tplink.iot`), senza mai cancellarle o modificarle.
- Se titolo o testo contengono "intrusione" (Tapo: titolo "Allarme", testo "Allarme Intrusione!!"):
  - porta al massimo il volume della sveglia;
  - suona in loop la suoneria della sveglia e vibra, anche in silenzioso e con Non disturbare;
  - apre una schermata rossa lampeggiante, anche a telefono bloccato.
- Il grande pulsante **STOP** al centro ferma sirena e vibrazione. Il tasto Indietro non le ferma.
- Ignora le altre notifiche Tapo (batteria scarica, diretta delle telecamere).

## Limiti

- Funziona solo se la notifica Tapo arriva: senza rete sul telefono non suona.
- Riconosce solo il testo italiano "intrusione". Con l'app Tapo in un'altra lingua va cambiato `AlarmFilter`.
- Con il telefono sbloccato e in uso Android può mostrare un banner rosso al posto della schermata intera: toccalo per aprirla.
- Non sostituisce un servizio di vigilanza.

## Installazione

Requisiti: Android 14 o successivo.

1. Scarica `sirena-tapo.apk` e aprilo sul telefono. Conferma l'installazione da origine sconosciuta.
2. Android blocca l'accesso alle notifiche per le app installate da file. Sbloccalo così:
   - Impostazioni › App › Sirena Tapo;
   - menu ⋮ in alto a destra › **Consenti impostazioni con limitazioni**.
3. Apri **Sirena Tapo** e concedi i tre permessi con i pulsanti:
   - accesso alle notifiche;
   - notifiche;
   - schermo intero.
4. Premi **Prova la sirena** e verifica che suoni, vibri e si fermi con STOP.

## Sviluppo

Serve solo l'Android SDK (build-tools 37.0.0, platform android-36) e un JDK 17 o successivo. Niente Gradle né Android Studio.

| Comando | Cosa fa |
|---|---|
| `./test.sh` | Test del filtro delle notifiche, sul computer |
| `./build.sh` | Crea `build/sirena-tapo.apk` |
| `adb install -r build/sirena-tapo.apk` | Installa via USB |

- L'SDK viene cercato in `$ANDROID_HOME`, altrimenti in `~/Library/Android/sdk`.
- L'APK è firmato con la chiave di debug in `~/.android/debug.keystore` (creata se manca).
- La CI su GitHub (test e build) parte solo a mano: Actions › CI › Run workflow.

### Struttura

| File | Ruolo |
|---|---|
| `AlarmFilter.java` | Decide se una notifica fa scattare la sirena |
| `TapoListener.java` | Riceve le notifiche di sistema |
| `Siren.java` | Suono, vibrazione e apertura della schermata |
| `AlarmActivity.java` | Schermata rossa con il pulsante STOP |
| `MainActivity.java` | Permessi e pulsante di prova |

## Licenza

[MIT](LICENSE)
