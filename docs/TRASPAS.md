# Traspàs de Biel a Matias

## Condició prèvia

Matias comença quan la branca de Biel estigui integrada a main i les comprovacions de Biel hagin passat. A 3 de novembre de 2026 encara falten la compilació, les proves d'execució, el Firebase real, les captures i la publicació a GitHub. El codi local no s'ha de confondre amb un traspàs ja verificat.

## Què trobaràs al repositori

- Projecte Compose amb variants liveDebug i emulatorDebug.
- Registre, login, recuperació de contrasenya i perfil.
- Selector de llistes i detall de categories/productes.
- CRUD, estat comprat i conservació de productes en eliminar categories.
- Repositoris i models separats.
- Regles de propietari/editor i proves de seguretat.
- Documents de configuració i proves.

## 1 Preparar el segon ordinador

1. Instal·la Android Studio i Git.
2. Accepta la invitació de GitHub amb el teu propi compte.
3. Configura el teu nom i correu de Git.
4. Clona el repositori amb Get from Version Control.
5. Obre la carpeta amb settings.gradle.kts.
6. Instal·la l'SDK que demani el projecte i sincronitza Gradle.
7. Llegeix CONFIGURACIO.md.
8. Executa la base abans de modificar-la.

No creïs un altre projecte Android ni un altre Firebase. El google-services.json real ha d'arribar amb el repositori quan Biel hagi completat la seva configuració. No necessites el compte de Google de Biel.

Per provar localment, instal·la les dependències Node amb `npm ci` si ja hi ha package-lock.json. Sense lockfile, `npm install`, revisa el fitxer generat i afegeix-lo al repositori.

## 2 Crear la branca

Des de main actualitzat i amb l'arbre de treball net:

```powershell
git switch main
git pull --ff-only origin main
git switch -c matias/comparticio-extres
```

## 3 Afegir la compartició

Crea SharingRepository i la pantalla corresponent:

1. El propietari introdueix el UID d'un altre compte.
2. Consulta el perfil concret users/{uid}.
3. Comprova que existeix, que no és el mateix propietari i que encara no és membre.
4. Mostra el nom del destinatari abans de confirmar.
5. Actualitza memberIds amb arrayUnion i updatedAt amb serverTimestamp.
6. Mostra èxit només després de la confirmació remota.
7. La llista apareix al selector del destinatari perquè ja es consulta per pertinença.

Les regles permeten al propietari concedir accés a UID amb format vàlid; no fan una cerca global d'usuaris. La comprovació d'existència i de destinatari a la interfície forma part d'aquesta tasca.

## 4 Afegir gestió de membres

- El propietari pot retirar altres membres amb arrayRemove.
- El propietari sempre es conserva.
- Un editor pot sortir retirant només el seu UID.
- Un editor no pot afegir tercers, retirar altres persones ni canviar el propietari.
- Mostra el rol i els errors de permís.
- Prova-ho amb dos comptes i confirma que el tercer usuari queda fora.

## 5 Afegir etiquetes i filtres

1. Afegeix el formulari d'etiquetes al producte.
2. Utilitza Validation.tags.
3. Desa només tags i updatedAt en aquella operació.
4. Permet modificar i eliminar etiquetes.
5. Filtra els productes carregats per etiqueta.
6. Afegeix l'opció Totes i l'estat Sense resultats.
7. Comprova sincronització entre els dos comptes.

Aquesta és la característica extra prevista. L'autoclassificació queda com a ampliació opcional després de superar totes les proves.

## 6 Proves compartides i correccions

Executa la suite de regles i les proves Android. Prova també:
- Dues llistes a un compte, una pròpia i una compartida.
- Canvis en temps real entre dos dispositius.
- Eliminació d'una categoria mentre l'altre usuari la visualitza.
- Revocació amb el detall obert.
- Talls de xarxa i canvis pendents.
- Canvi de compte al mateix mòbil.
- Tema clar/fosc, font ampliada i noms llargs.

Si canvies regles, fes una pull request i demana el desplegament a Biel a la mateixa pull request. Només donar el canvi per publicat després que Biel n'indiqui el commit desplegat.

## 7 Captures i lliurament

1. Completa docs/PROVES.md amb els resultats reals.
2. Afegeix captures reals a docs/captures i al README.
3. Integra el codi a main mitjançant pull request.
4. Fixa versionName 1.0.0 i un versionCode superior a l'anterior.
5. Genera una APK liveRelease signada.
6. Conserva el keystore i la contrasenya fora del repositori.
7. Instal·la aquesta mateixa APK en un altre dispositiu.
8. Publica una GitHub Release v1.0.0 del commit exacte amb l'APK adjunta.
9. Enllaça la Release al README.
10. Assegura't que el professor tingui accés al repositori privat o al canal públic de lliurament acordat.

No publiquis una APK emulatorDebug ni un AAB com si fos un APK instal·lable directament.
