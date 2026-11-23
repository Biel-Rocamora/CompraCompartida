# CompraCompartida

Aplicació Android de llista de compra compartida per al DevChallenge2 de Biel i Matias.

**Estat del codi a 16 de novembre de 2026:** a partir de la base de Biel s'han incorporat els mòduls de compartició, membres, etiquetes i filtres de Matias. Aquestes modificacions s'han preparat sobre un ZIP, **encara no s'han pujat ni integrat a GitHub**. La compilació completa Android, les proves reals amb dos comptes i les proves Firebase continuen pendents de validació. No hi ha cap APK final publicada.

## Comença aquí

1. Obre aquesta carpeta a Android Studio.
2. Segueix [els passos pendents de Biel](docs/PASSOS_PENDENTS_BIEL.md).
3. Executa les comprovacions indicades a [Proves](docs/PROVES.md).
4. Quan passin, segueix el [traspàs a Matias](docs/TRASPAS.md).

No cal tornar a crear la plantilla, els fitxers Kotlin ni les regles de Firestore.

## Base implementada

- Login amb Google a la variant `live`; registre/login amb correu i contrasenya a `emulatorDebug` per fer proves locals.
- Perfil mínim i codi d'usuari copiable.
- Creació i selecció de múltiples llistes.
- Identificació de llistes pròpies i compartides a partir de la pertinença.
- Categories i productes amb creació, lectura, edició i eliminació.
- Productes comprats que continuen existint i es poden desmarcar.
- Productes conservats a «Sense categoria» quan desapareix la categoria.
- Observació de canvis de Firestore i indicació de dades locals i canvis pendents.
- Separació de comptes i cancel·lació d'observadors en sortir.
- Regles preparades per al propietari, els editors, la sortida voluntària i les etiquetes.
- Tests unitaris Kotlin i suite de regles Firestore, pendents d'executar íntegrament a Android Studio i Emulator Suite.

«Implementada» vol dir que el codi està escrit; no equival a una prova superada en un dispositiu.

## Funcions incorporades en la part de Matias

- Compartició mitjançant UID amb cerca de perfil, confirmació del destinatari i límit de 10 membres.
- Gestió de membres: consultar nom/rol, retirar editors com a propietari i sortir voluntàriament com a editor. Sense transferència de propietat.
- Transaccions Firestore sobre el document de llista existent, amb verificacions contra membres duplicats i permisos. Les confirmacions d'èxit esperen resposta del servidor.
- Editor d'etiquetes de producte amb validació, eliminació i desament exclusiu de `tags` i `updatedAt`.
- Filtre d'etiquetes per a pendents i completats; progrés calculat sobre tota la llista.
- Noves proves unitàries de codis UID i lògica del filtre.

**Pendent:** compilació completa, proves de seguretat en emulador, verificació real amb dos comptes, captures, signatura i publicació de l'APK. Vegeu [guia de la part de Matias](docs/MATIAS_IMPLEMENTACIO.md).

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
- El repositori conté `package-lock.json`; instal·la les dependències de proves amb `npm ci`.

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
