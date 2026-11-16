# Passos pendents de Biel

Aquesta guia cobreix el que no s'ha pogut executar des de la sessió de ChatGPT. El codi ja és a l'ordinador. Segueix els passos en aquest ordre i executa les comandes a la terminal PowerShell d'Android Studio, dins de la carpeta del projecte.

## 1 Obrir el projecte existent

1. Obre Android Studio.
2. Prem **Open**.
3. Selecciona aquesta carpeta completa, no només `app`:

```text
C:\Users\rocam\.codex\.chatgpt-projects\g-p-695cf06e924081919d3b7e04e8d1ae45\CompraCompartida
```

4. Espera que Android Studio reconegui `settings.gradle.kts`.
5. Confirma la confiança en el projecte si l'IDE ho demana.
6. Deixa que instal·li els components Android necessaris. Encara no premis Run.

Si prefereixes la ubicació habitual, pots copiar la carpeta completa amb l'Explorador a `C:\Users\rocam\AndroidStudioProjects\CompraCompartida` abans d'obrir-la. Conserva la carpeta oculta `.git` i, a partir d'aquell moment, treballa només sobre la còpia escollida. No copiïs fitxers d'altres projectes sobre aquest.

**Resultat:** el projecte apareix a Android Studio amb els fitxers existents.

## 2 Preparar SDK i Java

1. Obre **Tools → SDK Manager**.
2. Instal·la la plataforma **Android API 37**, que és la indicada a `app/build.gradle.kts`.
3. A **SDK Tools**, comprova Android SDK Platform-Tools, Android SDK Build-Tools i Android Emulator.
4. A **Settings → Build, Execution, Deployment → Build Tools → Gradle**, selecciona el JDK compatible inclòs amb la teva instal·lació d'Android Studio. La instal·lació detectada disposava de JBR 25.
5. Comprova que l'SDK de l'IDE sigui el de la teva instal·lació. Android Studio ha de crear `local.properties`; aquest fitxer no es puja a Git.
6. Prem **Sync Project with Gradle Files**.

El projecte usa AGP 9.4.1 i Gradle 9.6.0, presos de la configuració Android existent a aquest ordinador. Encara no s'ha pogut validar la combinació sencera d'aquest projecte. Si l'IDE mostra un error de compatibilitat, conserva el missatge exacte i no actualitzis només una dependència a l'atzar.

La primera sincronització necessita Internet per descarregar Firebase i altres dependències.

**Si apareix SDK location not found:** revisa SDK Manager i `local.properties`.
**Si la terminal no troba Java:** configura el JDK de l'IDE i, en aquesta terminal, pots fer:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
```

Això només afecta la terminal actual. No modifica la configuració global de Windows. Torna a executar `java -version` per comprovar que aquesta terminal ja troba Java.

## 3 Instal·lar les eines de prova Firebase

1. Instal·la Node.js 20 o posterior i Java 21 o posterior per a Emulator Suite si no els tens.
2. A la terminal del projecte:

```powershell
node --version
```

```powershell
java -version
```

```powershell
npm.cmd install
```

Les dependències estan declarades a `package.json`; no cal instal·lar Firebase CLI globalment. El primer install genera `package-lock.json`, que sí que has de pujar a GitHub. A partir de llavors es pot utilitzar `npm.cmd ci`.

La instal·lació no ha pogut completar-se des de ChatGPT perquè el registre npm retornava un error d'accés. No hi ha cap instal·lació acabada que s'hagi de donar per suposada.

## 4 Executar les proves de regles abans de desplegar

Amb cap altre Firestore Emulator ocupant el port 8080:

```powershell
npm.cmd run test:rules:emulator
```

La comanda inicia Firestore local, executa la suite i atura l'emulador. Les proves es fan al projecte demo i esborren només les seves dades locals entre casos. No utilitzen una base de dades real.

**Resultat:** tots els casos de seguretat han de passar. Si hi ha errors, no publiquis les regles encara. Copia el nom del cas i el missatge d'error.

## 5 Compilar la variant d'emuladors

1. Obre **Build Variants**.
2. Selecciona **emulatorDebug** per al mòdul `app`.
3. A la terminal:

```powershell
.\gradlew.bat testEmulatorDebugUnitTest
```

```powershell
.\gradlew.bat lintEmulatorDebug
```

```powershell
.\gradlew.bat assembleEmulatorDebug
```

També tens el script `scripts/Comprovar-Android.ps1`, que agrupa aquestes comprovacions. Si Windows impedeix executar scripts PowerShell, utilitza les tres comandes anteriors; no cal canviar la política de seguretat.

**Resultat:** compilació, tests i lint acabats correctament. Aquest resultat encara no s'ha obtingut en aquesta sessió.

## 6 Executar l'app amb dades locals

1. A **Device Manager**, crea un emulador Android API 24 o superior.
2. Inicia'l.
3. En una terminal que deixaràs oberta:

```powershell
npm.cmd run emulators
```

4. Espera que Authentication i Firestore estiguin preparats.
5. La interfície local és [http://127.0.0.1:4000](http://127.0.0.1:4000).
6. Amb **emulatorDebug** seleccionat, prem **Run** a Android Studio.
7. Ha d'aparèixer «Entorn de proves local».
8. Crea un compte de prova. En mode emulador, fes servir credencials de prova i no contrasenyes reals.
9. Crea dues llistes, una categoria i diversos productes.
10. Completa un producte, desmarca'l i elimina una categoria amb productes.
11. Tanca i reobre l'app mentre els emuladors continuen oberts.

La variant usa `10.0.2.2` per arribar des de l'emulador Android a aquest ordinador. No és una configuració per a un mòbil físic. Per provar en un mòbil físic utilitza `liveDebug` després del pas 8.

Els comptes locals i els comptes reals són diferents. Les dades locals desapareixen quan reinicies Emulator Suite amb aquesta configuració.

## 7 Crear Firebase real

Aquest pas l'has de fer amb el teu compte de Google:

1. Entra a [Firebase Console](https://console.firebase.google.com/).
2. Crea un projecte nou, per exemple amb nom visible **CompraCompartida**.
3. Anota l'**ID real del projecte**, que pot portar un sufix. No és necessàriament igual al nom visible. compracompartida-2a892
4. Comença amb Spark si només utilitzes els serveis previstos.
5. Registra una aplicació Android amb aquest package:

```text
cat.bielmatias.compracompartida
```

6. Descarrega el fitxer **google-services.json**.
7. Desa'l exactament a:

```text
CompraCompartida\app\google-services.json
```

8. A Authentication, activa el proveïdor **Email/Password**.
9. Crea Cloud Firestore Standard en mode restrictiu/producció.
10. Selecciona una ubicació europea disponible.

No cal tornar a afegir dependències ni executar `firebase init`: els fitxers corresponents ja existeixen. No sobreescriguis `firestore.rules` amb unes regles de prova obertes.

`google-services.json` és configuració de client que s'ha de compartir pel repositori amb Matias. No hi afegeixis un JSON de compte de servei. No necessiteu compartir el teu compte de Google.

## 8 Publicar les regles i provar contra Firebase real

Després que les proves del pas 4 hagin passat:

```powershell
npx.cmd --no-install firebase login
```

Completa tu mateix l'inici de sessió que s'obri al navegador.

Substitueix **ID_REAL_DEL_PROJECTE** pel valor anotat al pas anterior:

```powershell
npx.cmd --no-install firebase deploy --project ID_REAL_DEL_PROJECTE --only firestore
```

El `--project` és intencionat: `.firebaserc` conserva el projecte demo per defecte per a les proves locals. Pujar els fitxers a GitHub no desplega les regles.

Després:

1. Torna a sincronitzar Gradle perquè detecti el JSON afegit.
2. Selecciona **liveDebug**.
3. Executa l'app.
4. Comprova que no apareix la franja d'emulador.
5. Crea un compte real de prova.
6. Repeteix el CRUD de llistes, categories i productes.
7. Comprova a Firebase Console que les dades hi són.

També executa:

```powershell
.\gradlew.bat testLiveDebugUnitTest
```

```powershell
.\gradlew.bat lintLiveDebug
```

```powershell
.\gradlew.bat assembleLiveDebug
```

## 9 Completar les proves i captures de Biel

Segueix la taula de `docs/PROVES.md`. Marca només les proves que realment hagis executat.

Desa a `docs/captures/`:
- Login.
- Selector amb dues llistes.
- Categories i productes.
- Producte comprat que continua visible.
- Perfil amb el codi, sense mostrar contrasenyes.

Afegeix les imatges al README amb rutes relatives. No s'han generat captures fictícies.

## 10 Crear GitHub i afegir Matias

1. Entra a GitHub amb el teu compte.
2. Crea el repositori **CompraCompartida**, inicialment privat.
3. No hi afegeixis README, llicència ni gitignore des del formulari: ja hi ha fitxers locals.
4. Copia l'adreça HTTPS real del repositori.
5. A **Settings → Collaborators**, afegeix el nom de compte exacte de Matias.
6. Matias accepta la invitació des del seu compte.

Encara no s'ha creat cap repositori remot i no coneixem el compte exacte de Matias.

## 11 Desar tots els canvis i fer la primera pujada

Ja existeix un repositori Git local amb un commit inicial a `main` i una branca `biel/base-app`. La resta de fitxers i correccions estan al disc, però encara no s'han pogut afegir a un commit final.

A la terminal del projecte:

```powershell
git status
```

```powershell
git branch --show-current
```

El resultat esperat és `biel/base-app`. Si no hi ets, revisa els canvis abans de canviar de branca; no descartis fitxers.

```powershell
git add .
```

```powershell
git diff --cached --stat
```

Revisa que no hi hagi keystores, contrasenyes, comptes de servei ni `local.properties`. El JSON de configuració del client Firebase sí que és necessari en aquest flux.

```powershell
git commit -m "Completo la base de Biel i la documentacio"
```

Consulta els remots:

```powershell
git remote -v
```

Si no hi ha `origin`, executa la següent comanda substituint **URL_HTTPS_REAL** per l'adreça que has copiat de GitHub:

```powershell
git remote add origin URL_HTTPS_REAL
```

Si ja hi ha un remot, comprova que sigui el del projecte; no n'afegeixis un segon amb el mateix nom.

```powershell
git push -u origin main
```

```powershell
git push -u origin biel/base-app
```

Completa tu mateix l'autenticació de GitHub si es demana. No posis contrasenyes ni tokens en aquestes comandes.

## 12 Integrar i traspassar

1. A GitHub crea una pull request de `biel/base-app` cap a `main`.
2. Enllaça les proves executades i les captures.
3. Si encara falla la compilació o una prova, mantén la pull request en esborrany.
4. Quan totes les comprovacions de Biel passin, revisa i integra la pull request.
5. Crea una Issue **Traspàs de Biel a Matias** i enllaça-hi `docs/TRASPAS.md`.
6. Matias clona el repositori i crea la seva branca des de `main`.

L'APK signada i la Release final corresponen a Matias. Aquesta base no s'ha de presentar com si ja fos tot el DevChallenge2 acabat.
