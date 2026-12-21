// Testes automatizados das regras do Firestore (roadmap S2 / requisitos SEC-01 a SEC-10).
// Rodam no emulador do Firebase — nunca tocam nos dados reais.
// Como rodar (na raiz do projeto):
//   firebase emulators:exec --only firestore "npm --prefix firebase/tests test"

import { readFileSync } from 'node:fs';
import { after, before, beforeEach, describe, test } from 'node:test';
import {
  assertFails,
  assertSucceeds,
  initializeTestEnvironment,
} from '@firebase/rules-unit-testing';
import {
  addDoc, arrayRemove, arrayUnion, collection, deleteDoc, doc, getDoc, getDocs, query, where,
  increment, serverTimestamp, setDoc, setLogLevel, Timestamp, updateDoc, writeBatch,
} from 'firebase/firestore';

// As recusas esperadas não precisam aparecer como erro no terminal.
setLogLevel('silent');

const ALICE = 'alice';
const BOB = 'bob';
const CAROL = 'carol';

let env;

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-goodlink',
    firestore: { rules: readFileSync(new URL('../firestore.rules', import.meta.url), 'utf8') },
  });
});

after(async () => env.cleanup());

beforeEach(async () => {
  await env.clearFirestore();
  // Dados iniciais (gravados sem regras, como estão hoje no Firebase).
  await env.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await setDoc(doc(db, 'repository/postAlice'), post(ALICE, { commentsCount: 1 }));
    await setDoc(doc(db, 'userComments/c1'), {
      userId: ALICE, userName: 'Alice', userComment: 'Oi', repositoryId: 'postAlice',
      commentId: 'c1', likedBy: [], dislikedBy: [], date: '21/12/2026',
    });
    await setDoc(doc(db, 'users/alice'), { name: 'Alice', email: 'alice@exemplo.com' });
    await setDoc(doc(db, 'users/alice/userFavorites/postAlice'), { repositoryId: 'postAlice' });
    await setDoc(doc(db, 'publicProfiles/alice'), { name: 'Alice' });
    await setDoc(doc(db, 'reports/r1'), {
      reportText: 'Spam', repositoryId: 'postAlice', userName: 'Bob', userEmail: 'b@x.com', reporterId: BOB,
    });
  });
});

// ---------- Contextos ----------
const withAccount = (uid) =>
  env.authenticatedContext(uid, { firebase: { sign_in_provider: 'password' } }).firestore();
const anonymous = (uid = 'anon1') =>
  env.authenticatedContext(uid, { firebase: { sign_in_provider: 'anonymous' } }).firestore();
const loggedOut = () => env.unauthenticatedContext().firestore();

function post(owner, extra = {}) {
  return {
    titulo: 'Tetris e a matemática', descricao: 'Descrição', nomeCanal: 'Wikipédia',
    iframe: 'https://pt.wikipedia.org/wiki/Tetris', urlCanal: '', categoria: 'Matemática',
    nomeUsuario: owner, dataPub: '21/12/2026', ...extra,
  };
}

function comment(uid, id, extra = {}) {
  return {
    userId: uid, userName: 'Bob', userComment: 'Muito bom', repositoryId: 'postAlice',
    commentId: id, likedBy: [], dislikedBy: [], date: '21/12/2026', ...extra,
  };
}

// Como o app comenta (S8 + SEC-10): no mesmo lote, cria o comentário, soma 1 no commentsCount do
// post e marca a hora do comentário em rateLimits/{uid}.
function addComment(db, uid, id, extra = {}, bump = {}) {
  const batch = writeBatch(db);
  batch.set(doc(db, `userComments/${id}`), comment(uid, id, extra));
  batch.update(doc(db, `repository/${extra.repositoryId || 'postAlice'}`), { commentsCount: increment(1), lastCommentId: id, ...bump });
  batch.set(doc(db, `rateLimits/${uid}`), { lastCommentAt: serverTimestamp() });
  return batch.commit();
}

// Como o app apaga um comentário de um post que continua existindo: -1 no commentsCount junto.
function deleteComment(db, id, postId = 'postAlice', newCount = 0) {
  const batch = writeBatch(db);
  batch.delete(doc(db, `userComments/${id}`));
  batch.update(doc(db, `repository/${postId}`), { commentsCount: newCount, lastCommentId: id });
  return batch.commit();
}

// ---------- SEC-01: negar por padrão ----------
describe('SEC-01 · negar tudo que não foi liberado', () => {
  test('coleção desconhecida é negada', async () => {
    await assertFails(setDoc(doc(withAccount(ALICE), 'qualquer/coisa'), { a: 1 }));
    await assertFails(getDoc(doc(withAccount(ALICE), 'repositories/x')));
  });
  test('sem login não lê nada', async () => {
    await assertFails(getDoc(doc(loggedOut(), 'repository/postAlice')));
    await assertFails(getDoc(doc(loggedOut(), 'userComments/c1')));
  });
});

// ---------- Publicações ----------
describe('Publicações (repository)', () => {
  test('logado (inclusive anônimo) lê o feed', async () => {
    await assertSucceeds(getDocs(collection(withAccount(BOB), 'repository')));
    await assertSucceeds(getDocs(collection(anonymous(), 'repository')));
  });
  test('com conta cria publicação própria', async () => {
    await assertSucceeds(addDoc(collection(withAccount(BOB), 'repository'), post(BOB)));
  });
  test('links vazios são aceitos (link do conteúdo e do criador opcionais)', async () => {
    await assertSucceeds(addDoc(collection(withAccount(BOB), 'repository'), post(BOB, { iframe: '', urlCanal: '' })));
  });
  test('SEC-04 · não cria publicação em nome de outro', async () => {
    await assertFails(addDoc(collection(withAccount(BOB), 'repository'), post(ALICE)));
  });
  test('SEC-07 · anônimo não publica', async () => {
    await assertFails(addDoc(collection(anonymous('anon1'), 'repository'), post('anon1')));
  });
  test('SEC-06 · título vazio, campo extra, texto gigante e link perigoso são recusados', async () => {
    const db = withAccount(BOB);
    await assertFails(addDoc(collection(db, 'repository'), post(BOB, { titulo: '   ' })));
    await assertFails(addDoc(collection(db, 'repository'), post(BOB, { likesCount: 999 })));
    await assertFails(addDoc(collection(db, 'repository'), post(BOB, { descricao: 'x'.repeat(2001) })));
    await assertFails(addDoc(collection(db, 'repository'), post(BOB, { iframe: 'javascript:alert(1)' })));
    await assertFails(addDoc(collection(db, 'repository'), post(BOB, { urlCanal: 'intent://abrir' })));
  });
  test('dono edita o conteúdo; outro usuário não', async () => {
    await assertSucceeds(updateDoc(doc(withAccount(ALICE), 'repository/postAlice'), { titulo: 'Novo título' }));
    await assertFails(updateDoc(doc(withAccount(BOB), 'repository/postAlice'), { titulo: 'Hackeado' }));
  });
  test('SEC-04 · ninguém troca o dono', async () => {
    await assertFails(updateDoc(doc(withAccount(ALICE), 'repository/postAlice'), { nomeUsuario: BOB }));
  });
  test('só o dono apaga', async () => {
    await assertFails(deleteDoc(doc(withAccount(BOB), 'repository/postAlice')));
    await assertSucceeds(deleteDoc(doc(withAccount(ALICE), 'repository/postAlice')));
  });
});

// ---------- SEC-05: curtidas ----------
describe('SEC-05 · curtir publicação', () => {
  test('curtir e descurtir com o próprio id (como o app faz)', async () => {
    const ref = doc(withAccount(BOB), 'repository/postAlice');
    await assertSucceeds(updateDoc(ref, { likedBy: arrayUnion(BOB), likesCount: 1 }));
    await assertSucceeds(updateDoc(ref, { likedBy: arrayRemove(BOB), likesCount: 0 }));
  });
  test('não soma várias curtidas de uma vez', async () => {
    await assertFails(updateDoc(doc(withAccount(BOB), 'repository/postAlice'), { likedBy: arrayUnion(BOB), likesCount: 10 }));
  });
  test('não curte em nome de outro', async () => {
    await assertFails(updateDoc(doc(withAccount(BOB), 'repository/postAlice'), { likedBy: arrayUnion('carol'), likesCount: 1 }));
  });
  test('não deixa o contador negativo', async () => {
    await assertFails(updateDoc(doc(withAccount(BOB), 'repository/postAlice'), { likesCount: -1 }));
  });
  test('curtir junto com mudança de conteúdo é recusado', async () => {
    await assertFails(updateDoc(doc(withAccount(BOB), 'repository/postAlice'), { likedBy: arrayUnion(BOB), likesCount: 1, titulo: 'x' }));
  });
  test('SEC-07 · anônimo não curte', async () => {
    await assertFails(updateDoc(doc(anonymous('anon1'), 'repository/postAlice'), { likedBy: arrayUnion('anon1'), likesCount: 1 }));
  });
  test('o antigo campo global "favorited" não pode mais ser alterado por outros', async () => {
    await assertFails(updateDoc(doc(withAccount(BOB), 'repository/postAlice'), { favorited: true }));
  });
});

// ---------- Comentários ----------
describe('Comentários (userComments)', () => {
  test('com conta comenta em nome próprio', async () => {
    await assertSucceeds(addComment(withAccount(BOB), BOB, 'c2'));
  });
  test('SEC-04 · não comenta em nome de outro', async () => {
    await assertFails(addComment(withAccount(BOB), ALICE, 'c2'));
  });
  test('SEC-07 · anônimo não comenta', async () => {
    await assertFails(addComment(anonymous('anon1'), 'anon1', 'c2'));
  });
  test('SEC-06/SEC-10 · comentário vazio, gigante ou já com curtidas é recusado', async () => {
    const db = withAccount(BOB);
    await assertFails(addComment(db, BOB, 'c2', { userComment: '  ' }));
    await assertFails(addComment(db, BOB, 'c3', { userComment: 'x'.repeat(1001) }));
    await assertFails(addComment(db, BOB, 'c4', { likedBy: [BOB, 'carol'] }));
  });
  test('reagir (like/dislike) com o próprio id, como o app faz', async () => {
    const ref = doc(withAccount(BOB), 'userComments/c1');
    await assertSucceeds(updateDoc(ref, { likedBy: arrayUnion(BOB), likesCount: 1 }));
    await assertSucceeds(updateDoc(ref, {
      likedBy: arrayRemove(BOB), likesCount: 0, dislikedBy: arrayUnion(BOB), dislikesCount: 1,
    }));
  });
  test('não apaga reações dos outros nem edita o texto alheio', async () => {
    await env.withSecurityRulesDisabled((ctx) => updateDoc(doc(ctx.firestore(), 'userComments/c1'), { likedBy: ['carol'], likesCount: 1 }));
    await assertFails(updateDoc(doc(withAccount(BOB), 'userComments/c1'), { likedBy: [], likesCount: 0 }));
    await assertFails(updateDoc(doc(withAccount(BOB), 'userComments/c1'), { userComment: 'editado' }));
  });
  test('só o autor apaga o próprio comentário (com -1 no contador do post)', async () => {
    await assertFails(deleteComment(withAccount(BOB), 'c1'));
    await assertFails(deleteDoc(doc(withAccount(ALICE), 'userComments/c1')));
    await assertSucceeds(deleteComment(withAccount(ALICE), 'c1'));
  });
});

// ---------- S8: contador de comentários no post ----------
describe('S8 · commentsCount da publicação', () => {
  test('comentar soma 1 no post, e o total confere', async () => {
    await assertSucceeds(addComment(withAccount(BOB), BOB, 'c2'));
    await assertSucceeds(addComment(withAccount(CAROL), CAROL, 'c3'));
    const snap = await getDoc(doc(withAccount(BOB), 'repository/postAlice'));
    if (snap.data().commentsCount !== 3) throw new Error(`esperado 3, veio ${snap.data().commentsCount}`);
  });
  test('comentário sem o +1 no post é recusado', async () => {
    await assertFails(setDoc(doc(withAccount(BOB), 'userComments/c2'), comment(BOB, 'c2')));
  });
  test('+1 no post sem criar comentário é recusado', async () => {
    const ref = doc(withAccount(BOB), 'repository/postAlice');
    await assertFails(updateDoc(ref, { commentsCount: increment(1), lastCommentId: 'nao-existe' }));
    await assertFails(updateDoc(ref, { commentsCount: increment(1), lastCommentId: 'c1' }));
  });
  test('não soma mais de 1 nem mexe em outro campo junto', async () => {
    const db = withAccount(BOB);
    await assertFails(addComment(db, BOB, 'c2', {}, { commentsCount: increment(5) }));
    await assertFails(addComment(db, BOB, 'c3', {}, { titulo: 'trocado' }));
  });
  test('o +1 tem que ser no post do comentário', async () => {
    await env.withSecurityRulesDisabled((ctx) => setDoc(doc(ctx.firestore(), 'repository/postBob'), post(BOB)));
    const db = withAccount(BOB);
    const batch = writeBatch(db);
    batch.set(doc(db, 'userComments/c2'), comment(BOB, 'c2', { repositoryId: 'postBob' }));
    batch.update(doc(db, 'repository/postAlice'), { commentsCount: increment(1), lastCommentId: 'c2' });
    batch.set(doc(db, 'rateLimits/bob'), { lastCommentAt: serverTimestamp() });
    await assertFails(batch.commit());
  });
});

// ---------- Usuários ----------
describe('Dados dos usuários', () => {
  test('cada um lê e grava só os próprios dados (e-mail, token, favoritos)', async () => {
    await assertSucceeds(getDoc(doc(withAccount(ALICE), 'users/alice')));
    await assertFails(getDoc(doc(withAccount(BOB), 'users/alice')));
    await assertFails(getDocs(collection(withAccount(BOB), 'users')));
    await assertFails(setDoc(doc(withAccount(BOB), 'users/alice'), { name: 'x' }));
    await assertSucceeds(getDoc(doc(withAccount(ALICE), 'users/alice/userFavorites/postAlice')));
    await assertFails(getDoc(doc(withAccount(BOB), 'users/alice/userFavorites/postAlice')));
    await assertSucceeds(setDoc(doc(withAccount(BOB), 'users/bob/userFavorites/postAlice'), { repositoryId: 'postAlice' }));
  });
  test('perfil público: todos leem o nome; só o dono grava, e só o nome', async () => {
    await assertSucceeds(getDocs(collection(withAccount(BOB), 'publicProfiles')));
    await assertFails(setDoc(doc(withAccount(BOB), 'publicProfiles/alice'), { name: 'Hackeado' }));
    await assertSucceeds(setDoc(doc(withAccount(BOB), 'publicProfiles/bob'), { name: 'Bob' }));
    await assertFails(setDoc(doc(withAccount(BOB), 'publicProfiles/bob'), { name: 'Bob', email: 'b@x.com' }));
  });
});

// ---------- SEC-08: denúncias ----------
describe('SEC-08 · denúncias (reports)', () => {
  const report = { reportText: 'Spam', repositoryId: 'postAlice', userName: 'Bob', userEmail: 'b@x.com', reporterId: BOB };
  test('com conta denuncia em nome próprio', async () => {
    await assertSucceeds(addDoc(collection(withAccount(BOB), 'reports'), report));
  });
  test('não denuncia em nome de outro', async () => {
    await assertFails(addDoc(collection(withAccount(ALICE), 'reports'), report));
  });
  test('ninguém lê nem apaga denúncias dos outros; ninguém edita', async () => {
    await assertFails(getDoc(doc(withAccount(ALICE), 'reports/r1')));
    await assertFails(getDocs(collection(withAccount(BOB), 'reports')));
    await assertFails(updateDoc(doc(withAccount(BOB), 'reports/r1'), { reportText: 'x' }));
    await assertFails(deleteDoc(doc(withAccount(ALICE), 'reports/r1')));
  });
  test('SEC-40 · quem denunciou lê e apaga as próprias denúncias (têm o e-mail dele)', async () => {
    const db = withAccount(BOB);
    await assertSucceeds(getDoc(doc(db, 'reports/r1')));
    await assertSucceeds(getDocs(query(collection(db, 'reports'), where('reporterId', '==', BOB))));
    await assertSucceeds(deleteDoc(doc(db, 'reports/r1')));
  });
});

// ---------- SEC-10: limite de comentários por tempo ----------
describe('SEC-10 · limite de 1 comentário a cada 10 s', () => {
  test('segundo comentário seguido do mesmo usuário é recusado; de outro usuário passa', async () => {
    await assertSucceeds(addComment(withAccount(BOB), BOB, 'c2'));
    await assertFails(addComment(withAccount(BOB), BOB, 'c3'));
    await assertSucceeds(addComment(withAccount(CAROL), CAROL, 'c4'));
  });
  test('comentário sem a marca de tempo é recusado', async () => {
    const db = withAccount(BOB);
    const batch = writeBatch(db);
    batch.set(doc(db, 'userComments/c2'), comment(BOB, 'c2'));
    batch.update(doc(db, 'repository/postAlice'), { commentsCount: increment(1), lastCommentId: 'c2' });
    await assertFails(batch.commit());
  });
  test('a marca só aceita a hora do servidor e não pode ser apagada', async () => {
    const ref = doc(withAccount(BOB), 'rateLimits/bob');
    await assertFails(setDoc(ref, { lastCommentAt: Timestamp.fromMillis(0) }));
    await assertSucceeds(setDoc(ref, { lastCommentAt: serverTimestamp() }));
    await assertFails(deleteDoc(ref));
    await assertFails(getDoc(doc(withAccount(ALICE), 'rateLimits/bob')));
  });
});

// ---------- SEC-40: excluir conta apaga os dados ----------
describe('SEC-40 · excluir conta', () => {
  test('dono apaga o próprio post junto com os comentários dos outros nele', async () => {
    await env.withSecurityRulesDisabled((ctx) => setDoc(doc(ctx.firestore(), 'userComments/c9'),
      comment(BOB, 'c9')));
    const db = withAccount(ALICE);
    const batch = writeBatch(db);
    batch.delete(doc(db, 'userComments/c9'));
    batch.delete(doc(db, 'userComments/c1'));
    batch.delete(doc(db, 'repository/postAlice'));
    await assertSucceeds(batch.commit());
  });
  test('não apaga comentário dos outros em post que não é seu', async () => {
    await env.withSecurityRulesDisabled(async (ctx) => {
      await setDoc(doc(ctx.firestore(), 'repository/postBob'), post(BOB, { commentsCount: 1 }));
      await setDoc(doc(ctx.firestore(), 'userComments/c8'), comment(CAROL, 'c8', { repositoryId: 'postBob' }));
    });
    await assertFails(deleteComment(withAccount(ALICE), 'c8', 'postBob', 0));
  });
  test('contador não desce sem apagar o comentário, nem desce 2', async () => {
    const ref = doc(withAccount(ALICE), 'repository/postAlice');
    await assertFails(updateDoc(ref, { commentsCount: 0, lastCommentId: 'c1' }));
    await env.withSecurityRulesDisabled((ctx) => updateDoc(doc(ctx.firestore(), 'repository/postAlice'), { commentsCount: 3 }));
    await assertFails(deleteComment(withAccount(ALICE), 'c1', 'postAlice', 1));
  });
  test('tira as próprias curtidas e apaga perfil, perfil público e favoritos', async () => {
    await env.withSecurityRulesDisabled((ctx) => updateDoc(doc(ctx.firestore(), 'repository/postAlice'),
      { likedBy: [BOB], likesCount: 1 }));
    const db = withAccount(BOB);
    await assertSucceeds(updateDoc(doc(db, 'repository/postAlice'), { likedBy: arrayRemove(BOB), likesCount: 0 }));
    await assertSucceeds(deleteDoc(doc(withAccount(ALICE), 'users/alice/userFavorites/postAlice')));
    await assertSucceeds(deleteDoc(doc(withAccount(ALICE), 'users/alice')));
    await assertSucceeds(deleteDoc(doc(withAccount(ALICE), 'publicProfiles/alice')));
  });
});
