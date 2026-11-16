# Verificació local de Biel

Data: 3 de novembre de 2026.

## Resultats executats

| Comprovació | Resultat |
|---|---|
| Execució de scripts/check-structure.mjs amb Node | Correcta |
| Fitxers obligatoris, manifest i separació de variants | Correctes segons el verificador estàtic |
| Lectura i anàlisi JSON de .firebaserc, firebase.json, firestore.indexes.json i package.json | 4 fitxers vàlids |
| Destinacions dels enllaços Markdown locals existents en el moment de revisar-los | 9 enllaços comprovats, cap destinació absent |
| Inventari Kotlin | 21 fitxers de producció i 2 fitxers de proves |
| Recompte de proves Kotlin | 16 anotacions @Test; no executades |
| Accés als documents de configuració i traspàs | Confirmat |

El verificador s'ha executat important el seu mòdul amb Node. No ha calgut iniciar cap procés de terminal ni modificar permisos. El resultat comprova fitxers i valors concrets; no compila Kotlin ni avalua Firestore Rules.

## Correccions revisades

- La variant d'emuladors no processa el JSON de l'aplicació real.
- La reparació del perfil espera que acabi l'operació d'autenticació en curs.
- Editar el nom d'un producte conserva la categoria seleccionada encara que el listener de categories no l'hagi carregada. La selecció explícita de Sense categoria desa null.
- Si la categoria no es troba, el formulari mostra Categoria no disponible. La vista de productes continua agrupant les referències inexistents a Sense categoria.
- La guia configura JAVA_HOME i el PATH només a la terminal actual quan Java no es troba.

Aquestes correccions són canvis de codi revisats; encara cal validar-les en executar Android.

## Comprovacions que no s'han pogut executar

| Acció | Situació |
|---|---|
| Gradle, compilació, lint i JUnit | La terminal falla en preparar el sandbox amb helper_sandbox_lock_failed i Accés denegat. L'intent anterior de Gradle també havia fallat en llegir un JAR de la distribució. |
| Instal·lació npm i proves Firestore | L'intent anterior retornava EACCES en contactar amb el registre. No hi ha instal·lació ni proves completades. |
| Execució en Android i captures | Pendents; no hi ha cap APK generada i verificada. |
| Firebase real i desplegament | Pendents; falta el projecte real i el seu google-services.json. |
| Commit final, push i GitHub remot | Pendents; no s'ha utilitzat cap mètode alternatiu per modificar metadades Git. |

No es declara cap prova Android o de seguretat com a superada. Els canvis locals encara s'han de guardar en un commit i publicar.

## Continuació

Segueix [Passos pendents de Biel](PASSOS_PENDENTS_BIEL.md), de l'1 al 12. Anota els resultats reals a [Proves](PROVES.md). La fase posterior de Matias és a [Traspàs](TRASPAS.md).
