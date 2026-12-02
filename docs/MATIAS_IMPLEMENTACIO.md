# Part de Matias — compartició, membres i etiquetes

**Data:** 16 de novembre de 2026. Els fitxers s'han desenvolupat a partir del ZIP de la branca `biel/base-app` facilitat a la conversa. No és una confirmació que GitHub, Firebase ni Android Studio estiguin actualitzats.

## Què ha canviat

| Àrea | Fitxers |
|---|---|
| Compartició, cerca de UID i pertinença | `data/repository/SharingRepository.kt` (nou) |
| Pantalla de compartició i membres | `ui/sharing/SharingScreen.kt` (nou) |
| Editor d'etiquetes | `ui/tags/TagEditorDialog.kt` (nou) |
| Estat i accions | `ui/AppViewModel.kt`, `ui/CompraApp.kt` |
| Firebase i productes | `data/FirebaseContainer.kt`, `data/repository/ProductRepository.kt` |
| Validació i filtres | `domain/Validation.kt`, `domain/ShoppingLogic.kt`, `ui/shopping/ShoppingScreen.kt` |
| Proves | `ValidationTest.kt`, `ShoppingLogicTest.kt` |

Els models de Firestore i les regles d'accés originals no s'han modificat. No s'ha creat cap Firebase alternatiu, i tots els usuaris comparteixen el mateix document sota `lists/{listId}`.

## Flux d'ús previst

1. Entrar amb dos comptes amb perfil creat i copiar el UID des de **Perfil** del destinatari.
2. El propietari obre la seva llista i prem **Compartir**.
3. Introdueix el UID, prem **Comprovar usuari**, veu el nom i prem **Confirmar i compartir**. Cal connexió al servidor.
4. El destinatari veu la mateixa llista al seu selector, perquè la consulta filtra `memberIds`.
5. A **Compartir/Membres**, el propietari pot retirar un editor; l'editor pot sortir de la llista, sempre després de confirmar.
6. A **Opcions** d'un producte, **Editar etiquetes** permet afegir o retirar etiquetes. Es desen a Firestore amb la marca horària del servidor.
7. A la part superior de la llista, les etiquetes serveixen per filtrar pendents i completats. **Totes** desactiva el filtre. El progrés sempre indica tota la llista.

## Incorporar els fitxers al repositori compartit

1. A Windows, obre PowerShell i clona **la branca actual de Biel** (o actualitza-la si ja la tens):

   ```powershell
   git clone --branch biel/base-app https://github.com/Biel-Rocamora/CompraCompartida.git
   cd CompraCompartida
   git switch -c matias/comparticio-extres
   ```

2. Descomprimeix `CompraCompartida-canvis-Matias.zip` i copia el contingut **dins de la carpeta CompraCompartida**, conservant les subcarpetes. Només conté fitxers afegits o modificats; no sobreescriu `google-services.json` ni `firestore.rules`.
3. Abans de pujar, sincronitza a Android Studio i executa les proves. Les comandes previstes a Windows són:

   ```powershell
   .\gradlew.bat testLiveDebugUnitTest
   .\gradlew.bat lintLiveDebug
   .\gradlew.bat assembleLiveDebug
   npm.cmd ci
   npm.cmd run check:structure
   npm.cmd run test:rules:emulator
   ```

4. Si Gradle o Firebase fallen, revisa primer la configuració real compartida, el JDK/SDK, el SHA-1 del certificat de debug i el desplegament de `firestore.rules` a Firebase. No es pot donar per validat el login fins que s'hagi provat en un dispositiu Google Play.
5. Després de corregir errors i revisar els fitxers:

   ```powershell
   git status
   git add README.md docs app/src/main/java app/src/test/java
   git diff --cached --stat
   git commit -m "Afegeixo comparticio membres etiquetes i filtres"
   git push -u origin matias/comparticio-extres
   ```

6. Obre una pull request amb **base** `biel/base-app` i **compare** `matias/comparticio-extres`. No treballis directament a la branca de Biel.

## Comprovacions reals que encara s'han de fer

- Login amb Google en ambdós comptes i comprovació de dos perfils `users/{uid}`.
- A comparteix amb B, B conserva la seva llista pròpia, i tots dos poden afegir/completar productes.
- B no pot afegir altres membres ni retirar-ne un altre. El propietari es manté sempre.
- A retira B: B deixa de veure la llista i se li tanca el detall.
- B surt voluntàriament i la llista desapareix del seu selector.
- Validació de UID, membres duplicats, límit de 10 i errors de permisos.
- Etiquetes amb màxim 5, fins a 30 caràcters, normalització de duplicats, actualització en l'altre dispositiu.
- Filtre amb productes completats i pendents, selecció de Totes i pantalla de Sense resultats.
- Sense connexió, canvi de compte, tema fosc, font gran i noms llargs.
- APK de `liveRelease` signada, instal·lada i provada en un segon dispositiu; release i accés per al professor.

Les comprovacions en dispositiu i el desplegament de Firebase **requereixen accions al vostre entorn**. Registra els resultats reals a `docs/PROVES.md` abans de presentar el projecte.
