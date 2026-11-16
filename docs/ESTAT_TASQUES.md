# Estat de la fase de Biel

Actualitzat el 3 de novembre de 2026. Aquesta taula diferencia el codi escrit de les accions executades i de la verificació pendent.

| Pas acordat | Estat | Què queda |
|---|---|---|
| B1 Eines | Git, Node i Java detectats | Revisar SDK i preparar un AVD a Android Studio |
| B2 Projecte | Fitxers Android creats a la carpeta autoritzada | Obrir, sincronitzar i compilar |
| B3 GitHub | Pendent | Crear remot i convidar el compte exacte de Matias |
| B4 Fitxers compartits | Creats | Afegir configuració Firebase real i captures quan existeixin |
| B5 Primera pujada | Git local inicialitzat, commit inicial i branca creats | Commit dels canvis restants i push |
| B6 Firebase real | Codi preparat, projecte remot no creat | Crear projecte, Auth, Firestore i descarregar JSON |
| B7 Regles i emuladors | Fitxers i scripts creats | Instal·lar dependències, executar emuladors i desplegar |
| B8 Model de dades | Escrit al codi i documentat | Respectar-lo en la fase de Matias |
| B9 Estructura | Models, repositoris, lògica i UI creats; verificador estàtic superat | Validar compilació |
| B10 Autenticació | Codi escrit | Provar registre, recuperació i sessió |
| B11 Llistes | Codi escrit | Provar dues llistes i persistència |
| B12 Categories | Codi escrit | Provar CRUD i productes sense categoria |
| B13 Productes | Codi escrit | Provar CRUD i completar sense eliminar |
| B14 Sincronització | Listeners, estat i tractament d'errors escrits | Verificar xarxa i diversos clients |
| B15 Seguretat | Regles i suite de proves escrites | Executar totes les proves abans de desplegar |
| B16 Mode local | Variant emulatorDebug configurada | Compilar i executar en un AVD |
| B17 Traspàs | Documents preparats | Superar comprovacions, integrar PR i avisar Matias a GitHub |

## Bloquejos observats

- La primera crida de control visual es va rebutjar per la política d'aprovacions d'aquella sessió.
- No hi havia accés operatiu a la carpeta actual de l'SDK Android.
- La compilació d'ahir va fallar amb AccessDeniedException sobre un JAR de la distribució Gradle.
- npm no va poder descarregar dependències: EACCES en accedir a registry.npmjs.org.
- Git no va poder connectar a github.com.
- Els plugins GitHub i Firebase figuraven com a no disponibles en la sessió consultada.
- En reprendre el dia 3, la terminal també ha fallat en preparar el sandbox: helper_sandbox_lock_failed. S'ha pogut continuar llegint i editant els fitxers autoritzats amb l'eina de JavaScript, sense modificar permisos del sistema.

No s'ha generat una APK ni s'han publicat dades o regles. Les instruccions exactes per completar aquestes accions són a PASSOS_PENDENTS_BIEL.md.
