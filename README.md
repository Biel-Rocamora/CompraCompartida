# CompraCompartida

**CompraCompartida** és una aplicació Android per organitzar llistes de la compra i compartir-les amb altres persones. Permet gestionar productes i categories de manera col·laborativa, marcar articles com a comprats i organitzar-los amb etiquetes.

Projecte desenvolupat per **Biel i Matias** per al **DevChallenge2**.

## Funcionalitats

- **Llistes múltiples:** cada usuari pot crear les seves pròpies llistes i consultar les que altres persones li han compartit.
- **Compartició de llistes:** el propietari pot convidar altres usuaris mitjançant el seu codi d'usuari (UID). Els membres autoritzats treballen sobre la mateixa llista.
- **Gestió de membres:** el propietari pot consultar i retirar membres; els editors poden abandonar una llista compartida.
- **Categories:** creació, visualització, edició i eliminació de categories.
- **Productes:** creació, visualització, edició i eliminació de productes.
- **Estat de compra:** els productes es poden marcar com a comprats i tornar a marcar com a pendents sense eliminar-los.
- **Etiquetes:** possibilitat d'assignar etiquetes als productes i filtrar-los per etiqueta.
- **Sincronització:** dades emmagatzemades a Cloud Firestore perquè els usuaris amb accés puguin consultar els canvis de la llista.

## Funcionament

1. Inicia sessió a l'aplicació.
2. Crea una llista de la compra o selecciona'n una a la qual tinguis accés.
3. Afegeix categories i productes.
4. Marca els productes a mesura que els compris.
5. Per compartir una llista, introdueix el UID de la persona destinatària i confirma la invitació.
6. Utilitza les etiquetes per organitzar i filtrar els productes.

## Tecnologies

- **Kotlin** i **Jetpack Compose** per a l'aplicació Android.
- **Firebase Authentication** per identificar els usuaris.
- **Cloud Firestore** per emmagatzemar i sincronitzar les dades.
- **Gradle** per compilar el projecte i executar les proves.

## Estructura del projecte

| Ruta | Descripció |
| --- | --- |
| `app/src/main/java/.../data` | Models, connexió amb Firebase i repositoris de dades. |
| `app/src/main/java/.../domain` | Validacions i lògica de l'aplicació. |
| `app/src/main/java/.../ui` | Pantalles i components de la interfície. |
| `app/src/test` | Proves unitàries. |
| `firestore.rules` | Regles de seguretat de Cloud Firestore. |
| `tests` | Proves de les regles de Firestore. |
| `docs` | Documentació tècnica del projecte. |

## Execució en desenvolupament

1. Obre el projecte amb **Android Studio**.
2. Deixa que Gradle sincronitzi les dependències.
3. Selecciona la variant `liveDebug` per treballar amb Firebase o `emulatorDebug` per utilitzar els emuladors locals configurats al projecte.
4. Inicia un emulador o connecta un dispositiu Android compatible.
5. Executa l'aplicació des d'Android Studio.

La variant `liveDebug` necessita la configuració de Firebase corresponent. No s'han de publicar contrasenyes ni claus privades al repositori.

## Comprovacions

Des de la carpeta del projecte es poden executar les comprovacions d'Android:

```powershell
.\gradlew.bat testLiveDebugUnitTest
.\gradlew.bat lintLiveDebug
.\gradlew.bat assembleLiveDebug
```

La compilació, les proves unitàries i l'anàlisi Lint de `liveDebug` s'han executat satisfactòriament en l'entorn de desenvolupament. El funcionament col·laboratiu entre dos comptes s'ha de verificar també amb proves reals de Firebase.

## Autors

**Biel i Matias**.
