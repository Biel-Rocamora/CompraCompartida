import { readFile } from 'node:fs/promises';
import { after, before, beforeEach, test } from 'node:test';
import assert from 'node:assert/strict';
import { initializeTestEnvironment, assertFails, assertSucceeds } from '@firebase/rules-unit-testing';
import {
  doc, collection, getDoc, getDocs, setDoc, updateDoc, deleteDoc,
  query, where, serverTimestamp, Timestamp, arrayUnion, arrayRemove, writeBatch
} from 'firebase/firestore';

const projectId = 'demo-compracompartida';
let environment;
const date = Timestamp.fromMillis(1000);
const fixtureList = { name: 'Compra de casa', ownerId: 'biel', memberIds: ['biel', 'matias'], createdAt: date, updatedAt: date };
const fixtureProduct = { name: 'Llet', categoryId: 'lactics', completed: false, tags: [], createdBy: 'biel', createdAt: date, updatedAt: date };
const db = (uid = 'biel') => uid ? environment.authenticatedContext(uid).firestore() : environment.unauthenticatedContext().firestore();
const list = (database) => doc(database, 'lists/casa');
const product = (database) => doc(database, 'lists/casa/products/llet');
const category = (database) => doc(database, 'lists/casa/categories/lactics');
const newList = (ownerId = 'biel') => ({ name: 'Setmana', ownerId, memberIds: [ownerId], createdAt: serverTimestamp(), updatedAt: serverTimestamp() });
const newProduct = (uid = 'biel') => ({ ...fixtureProduct, createdBy: uid, createdAt: serverTimestamp(), updatedAt: serverTimestamp() });
const changed = (fields) => ({ ...fields, updatedAt: serverTimestamp() });

before(async () => {
  environment = await initializeTestEnvironment({
    projectId,
    firestore: { host: '127.0.0.1', port: 8080, rules: await readFile(new URL('../firestore.rules', import.meta.url), 'utf8') }
  });
});
beforeEach(async () => {
  await environment.clearFirestore();
  await environment.withSecurityRulesDisabled(async context => {
    const database = context.firestore();
    const batch = writeBatch(database);
    for (const uid of ['biel', 'matias', 'extern']) {
      batch.set(doc(database, 'users', uid), { displayName: uid, createdAt: date });
    }
    batch.set(list(database), fixtureList);
    batch.set(category(database), { name: 'Làctics', createdAt: date, updatedAt: date });
    batch.set(product(database), fixtureProduct);
    batch.set(doc(database, 'lists/privada'), { ...fixtureList, memberIds: ['extern'], ownerId: 'extern' });
    await batch.commit();
  });
});
after(async () => { await environment?.cleanup(); });

test('La llista nova és personal i del creador', async () => {
  await assertSucceeds(setDoc(doc(db(), 'lists/nova'), newList()));
});
test('No es pot crear una llista en nom d’una altra persona', async () => {
  await assertFails(setDoc(doc(db(), 'lists/nova'), newList('extern')));
});
test('La creació no incorpora altres membres', async () => {
  await assertFails(setDoc(doc(db(), 'lists/nova'), { ...newList(), memberIds: ['biel', 'matias'] }));
});
for (const uid of ['biel', 'matias']) {
  test(`${uid} pot llegir la llista i els productes`, async () => {
    const database = db(uid);
    await assertSucceeds(getDoc(list(database)));
    await assertSucceeds(getDocs(collection(database, 'lists/casa/products')));
  });
  test(`${uid} pot fer tot el CRUD de categories`, async () => {
    const reference = doc(db(uid), 'lists/casa/categories/pa');
    await assertSucceeds(setDoc(reference, { name: 'Fleca', createdAt: serverTimestamp(), updatedAt: serverTimestamp() }));
    await assertSucceeds(updateDoc(reference, changed({ name: 'Pa i fleca' })));
    await assertSucceeds(getDoc(reference));
    await assertSucceeds(deleteDoc(reference));
  });
  test(`${uid} pot fer tot el CRUD de productes`, async () => {
    const reference = doc(db(uid), 'lists/casa/products/pa');
    await assertSucceeds(setDoc(reference, { ...newProduct(uid), name: 'Pa' }));
    await assertSucceeds(updateDoc(reference, changed({ name: 'Pa integral' })));
    await assertSucceeds(getDoc(reference));
    await assertSucceeds(deleteDoc(reference));
  });
}
for (const uid of ['extern', null]) {
  test(`${uid ?? 'Anònim'} no pot accedir a la llista ni als fills`, async () => {
    const database = db(uid);
    await assertFails(getDoc(list(database)));
    await assertFails(getDoc(product(database)));
    await assertFails(updateDoc(product(database), changed({ completed: true })));
    await assertFails(deleteDoc(category(database)));
    await assertFails(setDoc(doc(database, 'lists/casa/products/nou'), newProduct(uid ?? 'anonim')));
  });
}
test('La consulta de pertinença només retorna les llistes pròpies i compartides', async () => {
  const result = await assertSucceeds(getDocs(query(collection(db('matias'), 'lists'), where('memberIds', 'array-contains', 'matias'))));
  assert.deepEqual(result.docs.map(item => item.id), ['casa']);
});
test('No es poden descarregar totes les llistes', async () => {
  await assertFails(getDocs(collection(db(), 'lists')));
});
test('El propietari pot afegir i retirar un membre', async () => {
  const reference = list(db());
  await assertSucceeds(updateDoc(reference, changed({ memberIds: arrayUnion('extern') })));
  await assertSucceeds(getDoc(list(db('extern'))));
  await assertSucceeds(updateDoc(reference, changed({ memberIds: arrayRemove('extern') })));
  await assertFails(getDoc(list(db('extern'))));
});
test('El propietari pot canviar el nom', async () => {
  await assertSucceeds(updateDoc(list(db()), changed({ name: 'Dissabte' })));
});
test('L’editor no pot canviar el nom de la llista', async () => {
  await assertFails(updateDoc(list(db('matias')), changed({ name: 'Canvi indegut' })));
});
test('L’editor no pot convidar ni retirar altres membres', async () => {
  await assertFails(updateDoc(list(db('matias')), changed({ memberIds: arrayUnion('extern') })));
  await assertFails(updateDoc(list(db('matias')), changed({ memberIds: ['matias'] })));
});
test('L’editor pot sortir i després perd accés als productes', async () => {
  await assertSucceeds(updateDoc(list(db('matias')), changed({ memberIds: arrayRemove('matias') })));
  await assertFails(getDoc(product(db('matias'))));
});
test('Sortir no permet canviar el nom alhora', async () => {
  await assertFails(updateDoc(list(db('matias')), changed({ memberIds: ['biel'], name: 'Intrusió' })));
});
test('El propietari no es pot retirar', async () => {
  await assertFails(updateDoc(list(db()), changed({ memberIds: ['matias'] })));
});
test('Ningú no pot transferir la propietat', async () => {
  for (const uid of ['biel', 'matias']) await assertFails(updateDoc(list(db(uid)), changed({ ownerId: 'matias' })));
});
test('No s’admeten membres duplicats ni de tipus incorrecte', async () => {
  await assertFails(updateDoc(list(db()), changed({ memberIds: ['biel', 'matias', 'matias'] })));
  await assertFails(updateDoc(list(db()), changed({ memberIds: ['biel', 42] })));
});
test('El límit és de deu membres', async () => {
  await assertFails(updateDoc(list(db()), changed({ memberIds: ['biel', ...Array.from({length: 10}, (_, i) => `u${i}`)] })));
});
for (const name of ['', '   ', '\t', ' Llet', 'Llet\nPa']) {
  test(`Es rebutja un nom invàlid ${JSON.stringify(name)}`, async () => {
    await assertFails(updateDoc(product(db()), changed({ name })));
  });
}
test('Es validen les longituds dels noms', async () => {
  await assertFails(updateDoc(product(db()), changed({ name: 'a'.repeat(101) })));
  await assertFails(updateDoc(category(db()), changed({ name: 'a'.repeat(41) })));
  await assertFails(updateDoc(list(db()), changed({ name: 'a'.repeat(61) })));
});
test('Completar i desmarcar conserva el producte', async () => {
  const reference = product(db('matias'));
  await assertSucceeds(updateDoc(reference, changed({ completed: true })));
  assert.equal((await getDoc(reference)).data().completed, true);
  await assertSucceeds(updateDoc(reference, changed({ completed: false })));
  assert.equal((await getDoc(reference)).exists(), true);
});
test('Editar el nom no desfà un canvi de completat', async () => {
  await updateDoc(product(db('biel')), changed({ completed: true }));
  await updateDoc(product(db('matias')), changed({ name: 'Llet sencera' }));
  const result = (await getDoc(product(db()))).data();
  assert.equal(result.completed, true);
  assert.equal(result.name, 'Llet sencera');
});
test('Eliminar una categoria conserva productes que encara es poden editar', async () => {
  await assertSucceeds(deleteDoc(category(db('matias'))));
  assert.equal((await getDoc(product(db()))).exists(), true);
  await assertSucceeds(updateDoc(product(db()), changed({ completed: true })));
  await assertSucceeds(updateDoc(product(db()), changed({ categoryId: null })));
});
test('No s’accepten camps extra ni tipus incorrectes', async () => {
  await assertFails(updateDoc(product(db()), changed({ admin: true })));
  await assertFails(updateDoc(product(db()), changed({ completed: 'true' })));
  await assertFails(updateDoc(product(db()), changed({ categoryId: '../privada' })));
});
test('No es pot falsificar autoria ni dates', async () => {
  await assertFails(updateDoc(product(db('matias')), changed({ createdBy: 'matias' })));
  await assertFails(updateDoc(product(db()), changed({ createdAt: serverTimestamp() })));
  await assertFails(updateDoc(product(db()), { name: 'Pa', updatedAt: date }));
});
test('Un editor pot desar etiquetes vàlides', async () => {
  await assertSucceeds(updateDoc(product(db('matias')), changed({ tags: ['Bonpreu-Esclat', 'Oferta'] })));
});
for (const tags of [[42], [''], ['a', 'a'], ['a'.repeat(31)], ['a', 'b', 'c', 'd', 'e', 'f']]) {
  test(`Es rebutgen etiquetes invàlides ${JSON.stringify(tags)}`, async () => {
    await assertFails(updateDoc(product(db()), changed({ tags })));
  });
}
test('No es poden crear fills d’una llista inexistent', async () => {
  await assertFails(setDoc(doc(db(), 'lists/inexistent/products/pa'), newProduct()));
});
test('No es pot eliminar només el pare i deixar fills orfes', async () => {
  await assertFails(deleteDoc(list(db())));
});
test('Els perfils es poden consultar pel codi però no enumerar', async () => {
  await assertSucceeds(getDoc(doc(db('matias'), 'users/biel')));
  await assertFails(getDocs(collection(db(), 'users')));
  await assertFails(getDoc(doc(db(null), 'users/biel')));
});
test('Només es pot crear i editar el perfil propi amb els camps permesos', async () => {
  await assertSucceeds(setDoc(doc(db('nou'), 'users/nou'), { displayName: 'Nou', createdAt: serverTimestamp() }));
  await assertSucceeds(updateDoc(doc(db('nou'), 'users/nou'), { displayName: 'Nom nou' }));
  await assertFails(updateDoc(doc(db('matias'), 'users/biel'), { displayName: 'Canvi' }));
  await assertFails(updateDoc(doc(db(), 'users/biel'), { email: 'privat@example.com' }));
});
