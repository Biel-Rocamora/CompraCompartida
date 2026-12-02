# Proves i verificació

## Resultats actuals

| Comprovació | Estat a 3 de novembre de 2026 |
|---|---|
| Revisió del codi i dels fluxos de sessió | Feta; corregida una cursa d'inicialització del perfil |
| Revisió de variants Firebase | Feta; separat el processament de google-services per a l'emulador |
| Compilació Android | Bloquejada per permisos de l'entorn; no validada |
| 16 proves unitàries Kotlin | Escrites, no executades |
| Suite de regles Firestore | Escrita, no executada |
| Proves visuals a Android | No executades |
| Firebase real | Encara no configurat |
| GitHub remot | Encara no creat ni sincronitzat |
| Comprovació de fitxers i JSON | Superada; vegeu [la verificació local](VERIFICACIO_LOCAL.md) |

La comprovació de fitxers no valida sintaxi Kotlin, comportament Compose, API Firebase ni les regles. No es pot usar com a substitut d'una compilació i d'Emulator Suite.

## Proves unitàries Kotlin

Fitxers:
- app/src/test/java/cat/bielmatias/compracompartida/ValidationTest.kt
- app/src/test/java/cat/bielmatias/compracompartida/ShoppingLogicTest.kt

Cobertura:
- Noms buits, només espais, controls, longituds i accents.
- Correu, contrasenyes i normalització d'etiquetes.
- Productes conservats quan desapareix una categoria.
- Productes sense categoria i categories buides.
- Productes completats exclosos de pendents sense esborrar l'origen.
- Separació per ID encara que els noms de categories coincideixin.
- Ordenació de noms.

Execució:

```powershell
.\gradlew.bat testEmulatorDebugUnitTest
```

Informe: app/build/reports/tests/testEmulatorDebugUnitTest/index.html.

## Proves de regles

Fitxer: tests/firestore.rules.test.mjs.

S'usen identitats simulades i clients subjectes a les regles. Només la preparació de dades utilitza el context de proves amb regles desactivades.

Cobertura:
- Creació personal i autoria.
- CRUD de propietari i editor.
- Denegació a externs i usuaris sense sessió.
- Consulta per pertinença i denegació d'enumeració global.
- Invitació, retirada i sortida voluntària.
- Immutabilitat de propietari, autor i dates.
- Límit i tipus de membres.
- Noms, esquema, tipus i etiquetes.
- Completar i desmarcar sense esborrar.
- Edicions de camps diferents que no sobreescriuen completed.
- Eliminació de categories sense eliminar productes.
- Perfils consultables pel codi i no enumerables.

Execució, amb npm install completat i Java preparat:

```powershell
npm.cmd run test:rules:emulator
```

No executar aquestes proves contra producció. El fitxer apunta expressament al projecte demo i al port 8080 local.

## Comprovacions manuals de Biel

| Cas | Passos | Resultat esperat | Resultat real |
|---|---|---|---|
| Registre | Crear compte vàlid | Entra i crea perfil | Pendent |
| Error de registre | Camps buits i confirmació diferent | Error entenedor, sense enviament indegut | Pendent |
| Login | Sortir i tornar a entrar | Mateixes llistes | Pendent |
| Recuperació | Demanar instruccions | Resposta neutra; en emulador consultar la sortida local | Pendent |
| Sessió | Reiniciar procés | Compte restaurat i selector | Pendent |
| Llistes | Crear dues llistes | Documents diferents sense dades barrejades | Pendent |
| Categories | Crear, editar i eliminar | Canvis persistents | Pendent |
| Càrrega parcial | Obrir i editar el nom abans que arribin les categories | Conserva categoryId; es pot triar Sense categoria explícitament | Pendent |
| Categoria amb productes | Eliminar-la | Productes a Sense categoria | Pendent |
| Productes | Crear, editar i eliminar | Nom i categoria correctes | Pendent |
| Completat | Marcar i desmarcar | Document conservat | Pendent |
| Sense xarxa | Editar dades ja carregades | Estat pendent i sincronització posterior | Pendent |
| Sortida pendent | Tancar sessió amb escriptura pendent | Avís i espera de sincronització | Pendent |
| Canvi de compte | Tancar sessió i entrar amb un altre | Sense dades de l'anterior a la UI | Pendent |
| Revocació | Retirar membre des del client de prova autoritzat | Tanca el detall quan es detecta | Pendent |
| Formulari rebutjat | Provocar rebuig de servidor | Error i recuperació del formulari si encara és pertinent | Pendent |
| Accessibilitat | Font gran, tema fosc i noms llargs | Controls visibles i textos llegibles | Pendent |
| JSON real existent | Compilar emulatorDebug amb el JSON live afegit | No intenta cercar el package emulator al JSON real | Pendent |

## Evidències

Per a cada prova executada, anota data, variant, dispositiu/API, resultat i incidència si falla. Les captures van a docs/captures. No presentis cap fila Pendent com a superada.

## Verificació abans del traspàs

1. Totes les proves de Biel passen.
2. La configuració real i les regles han estat publicades.
3. Un clon nou compila seguint CONFIGURACIO.md.
4. Les captures corresponen a aquella versió.
5. La pull request identifica el commit i les incidències conegudes.

## Ampliació de Matias — 16/11/2026

S'han incorporat comprovacions de `Validation.uid`, normalització de tags i filtre per etiquetes (inclosos els productes completats) als tests Kotlin.

| Verificació de la còpia preparada a partir del ZIP | Resultat |
|---|---|
| `npm run check:structure` | **Superat**, 16/11/2026, entorn Linux d'edició |
| Compilació aïllada de `Models.kt`, `Validation.kt` i `ShoppingLogic.kt` amb `kotlinc` | **Superada**, 16/11/2026 |
| Execució de comprovacions aïllades de UID, tags i filtres | **Superada**, 16/11/2026 |
| Compilació completa Gradle / lint / tests Android | **No executats**: manca distribució Gradle, SDK Android i descàrrega a l'entorn d'edició (`UnknownHostException` per `services.gradle.org`) |
| Proves de regles Firestore Emulator Suite | **No executades** en aquest entorn: dependències d'Emulator Suite no instal·lades |
| Compartició real entre dos comptes Google | **Pendent** |
| Proves visuals, APK signada i publicació | **Pendent** |

No s'ha fet cap canvi al projecte Firebase real, no s'han desplegat regles, ni s'ha fet cap commit al GitHub del grup. Les comprovacions parcials no substitueixen una compilació Android i proves reals.
