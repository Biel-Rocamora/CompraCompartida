# Configuració del projecte

## Versions declarades

| Component | Versió |
|---|---|
| Android Gradle Plugin | 9.4.1 |
| Gradle Wrapper | 9.6.0 |
| Connector Compose de Kotlin | 2.2.10 |
| Compose BoM | 2026.02.01 |
| AndroidX Core | 1.19.1 |
| Activity Compose | 1.13.0 |
| Lifecycle | 2.11.0 |
| Coroutines | 1.10.2 |
| Firebase BoM | 35.1.0 |
| Google Services | 4.5.0 |
| JUnit | 4.13.2 |
| compileSdk i targetSdk | 37 |
| minSdk | 24 |
| Bytecode Java | 17 |
| Node per a les eines de regles | 20 o posterior |
| Java per a Emulator Suite | 21 o posterior |

AGP i Gradle provenen de la configuració del projecte Android que ja hi havia a l'ordinador de Biel. Els fitxers de Wrapper són els originals d'aquella instal·lació. La combinació completa d'aquesta app encara s'ha de validar amb una compilació reeixida.

AGP 9 incorpora Kotlin; no s'ha afegit el connector `org.jetbrains.kotlin.android` separadament.

## Emuladors

`.firebaserc` apunta a `demo-compracompartida`. Aquest nom és local i no implica crear un projecte real. Emulator Suite escolta només a `127.0.0.1`.

| Servei | Port local | Adreça des d'Android Emulator |
|---|---|---|
| Authentication | 9099 | 10.0.2.2:9099 |
| Firestore | 8080 | 10.0.2.2:8080 |
| Interfície de proves | 4000 | Navegador de l'ordinador |

`FirebaseContainer` crea una FirebaseApp amb nom `local-emulator` per a aquesta variant. Dirigeix Authentication i Firestore als dos serveis locals abans de fer operacions. La memòria cau Firestore d'aquesta variant és només en memòria.

No hi ha `emulatorRelease`. La permissió de trànsit HTTP és exclusiva del manifest de la variant d'emulador. La versió real conserva HTTPS.

Encara que Biel afegeixi un `google-services.json` real, les tasques Google Services d'emulador es desactiven: no busquen el package amb sufix `.emulator` dins de la configuració real. Aquesta variant usa exclusivament les opcions demo explícites del contenidor.

## Firebase real

Cal afegir `app/google-services.json` amb una aplicació registrada com a `cat.bielmatias.compracompartida`. No s'ha inclòs cap fitxer fals per fer veure que aquest projecte existeix.

La compilació live mostra un error explícit si falta el fitxer. Un cop afegit, sincronitza Gradle.

Authentication requereix habilitar Email/Password. La validació local comprova un mínim de sis caràcters; si configureu una política més exigent al servidor, l'app presentarà el rebuig del servidor. El missatge de recuperació no afirma si un correu concret existeix.

## Organització i navegació

L'app té una Activity. `AppViewModel` manté l'estat de sessió, selector, detall i perfil. Les pantalles Compose són funcions que reben estat i accions. Els repositoris aïllen les crides de Firebase.

Per a aquesta base s'ha utilitzat navegació d'estat dins d'una Activity, amb BackHandler, sense una dependència addicional de navegació. La rotació manté el ViewModel. Després de la mort del procés es restaura la sessió Firebase i es torna al selector; no es promet restaurar un formulari que no s'havia desat.

Les contrasenyes es mantenen només en memòria del formulari; no es guarden amb rememberSaveable ni a Firestore.

## Git

Es versionen el codi, Wrapper, versions, regles, índexs, scripts, proves, documentació i el JSON de client real quan Biel el descarregui.

No es versionen SDK, `local.properties`, caches, `node_modules`, keystores ni credencials administratives. El primer `npm install` generarà un lockfile que també cal versionar.

La ubicació del projecte pot ser diferent a cada ordinador. No modifiqueu l'applicationId per adaptar-la a un nom de carpeta.
