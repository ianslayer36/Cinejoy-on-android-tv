# Cinejoy TV — Android TV WebView-app

> Versie 1.1: zie README.md (Engels) voor de nieuwe bediening en bouwinstructies. Die vervangt wat hieronder over de afstandsbediening staat.

Dit is een eenvoudige Android Studio-projectmap voor een Android TV / Xiaomi Mi Box / TV Stick. De app opent de opgegeven website in een fullscreen WebView.

## Belangrijke waarschuwing

De start-URL is ingesteld op `https://cinejoy.pk/`, zoals gevraagd. Ik kan de veiligheid, rechtmatigheid, beschikbaarheid of werking van die website en de videostreams niet garanderen. Open geen onbekende downloads, installeer geen aangeboden APK's en geef geen persoonlijke of betaalgegevens op als je de site niet vertrouwt.

De app gebruikt HTTPS voor de verbinding. Als de site HTTPS niet ondersteunt of de URL verandert, pas `HOME_URL` in `MainActivity.java` aan naar de officiële beveiligde URL. Schakel HTTP-verkeer niet zomaar in: HTTP is niet versleuteld.

## Functies

- App-icoon op Android TV-launcher en normale Android-launcher.
- Fullscreen / immersive mode.
- Afstandsbediening: standaard D-pad/OK-toetsen worden aan de website-WebView doorgegeven.
- Navigatie blijft binnen de app voor HTTP(S)-links.
- Terugknop navigeert terug in de webgeschiedenis.
- HTML5-video fullscreen via WebChromeClient.
- WebView-navigatiestatus wordt lokaal opgeslagen bij pauzeren/afsluiten; cookies en DOM storage zijn ingeschakeld. Of een video exact verdergaat op dezelfde seconde hangt af van de website/player.

## Vereisten

- Android Studio (recente stabiele versie)
- Android SDK Platform 35
- JDK 17 (Android Studio kan deze doorgaans zelf gebruiken)

## APK bouwen

1. Pak `CinejoyTV-AndroidStudio.zip` uit.
2. Open de map `CinejoyTV` in Android Studio (File → Open).
3. Wacht tot Gradle Sync klaar is. Laat Android Studio ontbrekende SDK-componenten installeren als daarom wordt gevraagd.
4. Kies Build → Build Bundle(s) / APK(s) → Build APK(s).
5. De debug-APK staat normaal in `app/build/outputs/apk/debug/app-debug.apk`.

## Installeren op Xiaomi Mi Box / TV Stick

Optie A — ADB via hetzelfde wifi-netwerk:
1. Schakel Developer options en USB debugging / Network debugging in op de Xiaomi.
2. Zoek het IP-adres van de TV-stick.
3. Verbind vanaf een computer: `adb connect TV_IP:5555` (poort kan per Android-versie verschillen).
4. Installeer: `adb install -r app/build/outputs/apk/debug/app-debug.apk`

Optie B — USB of een betrouwbare sideload-app:
Kopieer de APK naar het apparaat en open hem met een bestandsbeheerder. Sta installatie uit onbekende bronnen alleen toe voor de app die je bewust gebruikt; schakel dit daarna weer uit.

## Gedrag en beperkingen

- Sommige websites blokkeren WebView, vereisen browserfuncties/DRM of gebruiken videospelers die niet werken in Android System WebView. Dan kan de website wel laden maar video niet afspelen. Dit project kan die beperkingen niet omzeilen.
- De site kan ontworpen zijn voor touchscreen/muis. D-pad-navigatie hangt mede af van de HTML/CSS van de website.
- “Onthouden waar ik gebleven ben” is afhankelijk van de website. WebView-state en cookies worden bewaard, maar de app kan geen afspeelpositie garanderen als de site die niet opslaat.
- De app bevat geen ingebouwde zoekfunctie of eigen videobibliotheek; de inhoud en zoekfunctie komen volledig van de website.
- De APK is niet vooraf gebouwd of getest op jouw specifieke Xiaomi-apparaat. Bouw en test eerst zelf.

## Aanpassen

Website wijzigen: verander `HOME_URL` bovenaan `MainActivity.java`.

Appnaam wijzigen: wijzig `android:label` in `app/src/main/AndroidManifest.xml`.
