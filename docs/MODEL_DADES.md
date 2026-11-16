# Model de dades i contracte de continuació

## Identitat i propietat

Firebase Authentication identifica cada persona amb un UID. Una llista és un únic document compartit, amb un únic propietari immutable. No es creen còpies de la llista per als diferents membres.

## Col·leccions

### users/{uid}

| Camp | Tipus | Condicions |
|---|---|---|
| displayName | string | Nom no buit, màxim 40 |
| createdAt | timestamp | Servidor en crear; immutable |

Cada usuari crea i modifica només el seu perfil. Qualsevol usuari autenticat pot fer un get d'un perfil pel seu UID. Enumerar la col·lecció està denegat. No s'hi han de guardar contrasenyes, correus ni altres dades privades: aquest perfil mínim serveix per confirmar el destinatari d'una futura compartició.

### lists/{listId}

| Camp | Tipus | Condicions |
|---|---|---|
| name | string | Nom no buit, màxim 60 |
| ownerId | string | UID del creador; immutable |
| memberIds | list de string | D'1 a 10 UID diferents; sempre inclou el propietari |
| createdAt | timestamp | Servidor en crear; immutable |
| updatedAt | timestamp | Servidor a cada modificació |

En crear, memberIds només inclou el creador. Només el propietari canvia el nom i afegeix o retira altres membres. Un editor pot eliminar exclusivament el seu UID sense canviar altres camps. No es permet eliminar el document pare ni transferir la propietat en aquesta versió.

Consulta del selector: `whereArrayContains("memberIds", uid)`. Les ordenacions es fan al client sobre les llistes autoritzades. No hi ha índexs compostos necessaris per a les consultes actuals.

### lists/{listId}/categories/{categoryId}

| Camp | Tipus | Condicions |
|---|---|---|
| name | string | Nom no buit, màxim 40 |
| createdAt | timestamp | Servidor en crear; immutable |
| updatedAt | timestamp | Servidor en modificar |

Tots els membres poden llegir, crear, editar i eliminar categories. Els noms no són identificadors i poden repetir-se.

### lists/{listId}/products/{productId}

| Camp | Tipus | Condicions |
|---|---|---|
| name | string | Nom no buit, màxim 100 |
| categoryId | string o null | Identificador sense barres, màxim 128, o sense categoria |
| completed | boolean | Estat de compra |
| tags | list de string | De 0 a 5 etiquetes de màxim 30 caràcters |
| createdBy | string | UID del creador; immutable |
| createdAt | timestamp | Servidor en crear; immutable |
| updatedAt | timestamp | Servidor en modificar |

En crear, l'autoria ha de coincidir amb l'usuari que escriu. Els altres membres sí que poden editar o eliminar el producte després.

Les regles rebutgen etiquetes idèntiques repetides. La normalització sense distingir majúscules es fa amb `Validation.tags` al client; Matias l'ha d'utilitzar en implementar el formulari.

## Eliminació de categories

Categories i productes són col·leccions germanes. Eliminar una categoria no elimina ni reescriu massivament productes.

Si categoryId és nul o ja no existeix entre les categories rebudes, el producte apareix a «Sense categoria». La referència antiga pot romandre a Firestore fins a editar el producte. Per tant, les regles no exigeixen que el document de categoria existeixi. Això permet continuar marcant productes quan la categoria s'ha eliminat.

No reutilitzeu identificadors de categoria eliminats. Utilitzeu identificadors automàtics.

## Escriptures i sincronització

Els repositoris de productes utilitzen update de camps concrets. Completar només modifica completed i updatedAt; editar el formulari modifica name, categoryId i updatedAt. Es conserven els camps d'etiquetes que pugui incorporar Matias.

L'actualització local pot aparèixer abans de la confirmació remota. La interfície mostra «Canvis pendents de sincronitzar»; no afirma que s'hagin desat al servidor abans de rebre'n la confirmació. Si l'escriptura falla, s'informa de l'error i es restaura el formulari quan la mateixa pantalla encara és oberta i no hi ha un altre formulari.

Hi ha un listener del document pare, a més dels listeners de categories i productes. La revocació o desaparició detectada tanca el detall. Una revocació no pot esborrar dades que un dispositiu desconnectat ja tenia.

## Validacions

El client elimina espais externs, rebutja noms buits i caràcters de control i aplica els màxims. Les regles comproven esquema, tipus, noms, límits i permisos. Els camps desconeguts són rebutjats.

Cada camp timestamp de nova creació o modificació ha d'utilitzar serverTimestamp. No s'han d'enviar dates del rellotge del mòbil.

## Superfície per a Matias

- `AppViewModel.openList` i `ListRepository.observeLists` ja gestionen llistes compartides si el UID és membre.
- `ProfileScreen` ja mostra i copia el codi.
- `Product.tags` ja existeix i les files mostren etiquetes que arribin de Firestore.
- `Validation.tags` normalitza i limita l'entrada.
- Les operacions d'invitació, retirada, sortida i edició de tags encara no tenen pantalla ni repositori específic.
- No s'han de canviar les rutes ni el nom dels camps en afegir aquestes funcions.
