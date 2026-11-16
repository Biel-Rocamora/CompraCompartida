# CompraCompartida

Aplicació Android de llista de compra compartida per al DevChallenge2 de Biel i Matias.

**Estat a 3 de novembre de 2026:** la base de Biel està escrita. La compilació Android, l'execució dels tests de Kotlin i Firestore i les proves visuals encara no estan validades. Firebase real i GitHub encara s'han de configurar. No hi ha cap APK final publicada.

## Comença aquí

1. Obre aquesta carpeta a Android Studio.
2. Segueix [els passos pendents de Biel](docs/PASSOS_PENDENTS_BIEL.md).
3. Executa les comprovacions indicades a [Proves](docs/PROVES.md).
4. Quan passin, segueix el [traspàs a Matias](docs/TRASPAS.md).

No cal tornar a crear la plantilla, els fitxers Kotlin ni les regles de Firestore.

## Base implementada

- Registre amb correu i contrasenya, login, recuperació i tancament de sessió.
- Perfil mínim i codi d'usuari copiable.
- Creació i selecció de múltiples llistes.
- Identificació de llistes pròpies i compartides a partir de la pertinença.
- Categories i productes amb creació, lectura, edició i eliminació.
- Productes comprats que continuen existint i es poden desmarcar.
- Productes conservats a «Sense categoria» quan desapareix la categoria.
- Observació de canvis de Firestore i indicació de dades locals i canvis pendents.
- Separació de comptes i cancel·lació d'observadors en sortir.
- Regles preparades per al propietari, els editors, la sortida voluntària i les etiquetes.
- 16 proves unitàries Kotlin i una suite de casos de seguretat Firestore, pendents d'executar.

«Implementada» vol dir que el codi està escrit; no equival a una prova superada en un dispositiu.

## Part reservada a Matias

La base no inclou encara la pantalla per convidar o retirar membres ni l'editor i el filtre d'etiquetes. Matias completarà aquestes funcions, la verificació amb diversos dispositius, les captures finals i la publicació de l'APK.

## Dos ordinadors independents

Biel i Matias treballen amb còpies locals diferents del mateix repositori. GitHub és el canal per al codi, la documentació, les incidències i els lliuraments. Firebase és el backend compartit de l'aplicació.

Biel administra Firebase. Matias rep el codi i, quan Biel l'hagi afegit, `app/google-services.json`. No rep contrasenyes de Google ni credencials administratives.

## Variants Android

| Variant | Identificador | Backend | Configuració real necessària |
|---|---|---|---|
| `emulatorDebug` | `cat.bielmatias.compracompartida.emulator` | Authentication i Firestore locals | No |
| `liveDebug` | `cat.bielmatias.compracompartida` | Projecte Firebase real | Sí |
| `liveRelease` | `cat.bielmatias.compracompartida` | Projecte Firebase real | Sí, més signatura |

La variant `emulatorRelease` està desactivada. El projecte demo és `demo-compracompartida`. No és un projecte real creat al núvol.

## Estructura

| Carpeta o fitxer | Responsabilitat |
|---|---|
| `app/src/main/java/.../data/model` | Models |
| `app/src/main/java/.../data/repository` | Authentication, consultes i escriptures |
| `app/src/main/java/.../domain` | Validacions i agrupació de productes |
| `app/src/main/java/.../ui` | Estat, pantalles i components Compose |
| `app/src/test` | Proves unitàries Kotlin |
| `firestore.rules` | Autorització i esquema |
| `tests/firestore.rules.test.mjs` | Proves de regles |
| `scripts` | Comprovacions i desplegament |
| `docs` | Configuració, passos i traspàs |

## Documentació

- [Configuració i versions](docs/CONFIGURACIO.md)
- [Model de dades i permisos](docs/MODEL_DADES.md)
- [Proves i límits de la verificació](docs/PROVES.md)
- [Resultats de la comprovació local](docs/VERIFICACIO_LOCAL.md)
- [Estat dels passos B1–B17](docs/ESTAT_TASQUES.md)
- [Tasques de Matias](docs/TRASPAS.md)
- [Captures pendents](docs/captures/README.md)

## Límits actuals

- No es transfereix la propietat ni s'elimina tota una llista.
- Els noms de categories poden repetir-se; els identificadors les diferencien.
- No hi ha fusió de conflictes sobre el mateix camp: preval la darrera escriptura acceptada.
- La retirada d'accés no esborra informació ja descarregada en un dispositiu desconnectat.
- Les dades dels emuladors no es conserven entre reinicis amb les comandes bàsiques de la guia.
- No s'ha generat `package-lock.json`: el primer `npm install` l'ha de generar i després s'ha de versionar.

## Fonts tècniques

- [Firebase a Android](https://firebase.google.com/docs/android/setup)
- [Authentication amb correu i contrasenya](https://firebase.google.com/docs/auth/android/password-auth)
- [Consultes i regles Firestore](https://firebase.google.com/docs/firestore/security/rules-query)
- [Validació de camps](https://firebase.google.com/docs/firestore/security/rules-fields)
- [Proves de regles](https://firebase.google.com/docs/rules/unit-tests)
- [Emuladors](https://firebase.google.com/docs/emulator-suite/install_and_configure)
- [Arquitectura Android](https://developer.android.com/topic/architecture/recommendations)
- [Signatura Android](https://developer.android.com/studio/publish/app-signing)
- [GitHub Releases](https://docs.github.com/en/repositories/releasing-projects-on-github/about-releases)
