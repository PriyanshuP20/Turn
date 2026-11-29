// Firestore rules-unit tests (Task 8 / P0-7, P2-4/5, FX-64, FX-87).
//
// Run against the local emulator (no production project is touched):
//   firebase emulators:exec --project demo-turn --only firestore \
//     -- 'npm --prefix rules-tests test'
//
// Negative cases are paired with honest positive paths so a denial cannot
// pass by accident. Leaderboard day paths are derived from the wall clock
// because the rules now bind them to the server clock.

import test, { after, before, beforeEach } from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import {
  assertFails,
  assertSucceeds,
  initializeTestEnvironment,
} from '@firebase/rules-unit-testing';
import {
  Timestamp,
  deleteDoc,
  doc,
  getDoc,
  increment,
  runTransaction,
  serverTimestamp,
  setDoc,
  updateDoc,
} from 'firebase/firestore';

const RULES_PATH = fileURLToPath(new URL('../firestore.rules', import.meta.url));
const PROJECT_ID = 'demo-turn';

let testEnv;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules: readFileSync(RULES_PATH, 'utf8') },
  });
});

after(async () => {
  await testEnv?.cleanup();
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

function firestoreAs(uid, claims = {}) {
  return uid
    ? testEnv.authenticatedContext(uid, claims).firestore()
    : testEnv.unauthenticatedContext().firestore();
}

/** Seed data with rules disabled — represents a document already in the DB. */
async function seed(path, data) {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await setDoc(context.firestore().doc(path), data);
  });
}

function seededLevel(authorUid) {
  return {
    id: 'L1',
    name: 'Original',
    authorName: 'Author',
    authorUid,
    levelJson: '{}',
    likes: 0,
    difficulty: 0,
    ratingSum: 0,
    ratingCount: 0,
    uploadedAt: Timestamp.fromMillis(1000),
  };
}

const today = () => Math.floor(Date.now() / 86400000);

/** Exactly the shape written by LeaderboardRepository.submitScore. */
function score(uid, moves, stars, day, overrides = {}) {
  return {
    uid,
    displayName: 'Bob',
    anonymous: false,
    moves,
    stars,
    epochDay: day,
    submittedAt: serverTimestamp(),
    ...overrides,
  };
}

function scoreRef(db, day, uid) {
  return doc(db, `daily_scores/${day}/scores/${uid}`);
}

// 1. Unauthenticated community read is denied.
test('unauthenticated community read denied', async () => {
  await seed('community_levels/L1', seededLevel('alice'));
  await assertFails(getDoc(doc(firestoreAs(null), 'community_levels/L1')));
});

// 2. A signed-in user cannot write another user's subtree.
test('uid A writing users/B/... denied', async () => {
  const alice = firestoreAs('alice');
  await assertFails(setDoc(doc(alice, 'users/B'), { anything: true }));
  await assertFails(setDoc(doc(alice, 'users/B/stores/x'), { anything: true }));
  // Positive counterpart: own subtree is writable.
  await assertSucceeds(setDoc(doc(alice, 'users/alice/stores/x'), { moves: 1 }));
});

// 3. A fabricated zero-move leaderboard score is rejected.
test('leaderboard moves=0 rejected', async () => {
  const bob = firestoreAs('bob');
  await assertFails(setDoc(scoreRef(bob, today(), 'bob'), score('bob', 0, 3, today())));
});

// 4. submittedAt must be the server time, not a client-supplied value.
test('leaderboard submittedAt != request.time rejected', async () => {
  const bob = firestoreAs('bob');
  const day = today();
  await assertFails(
    setDoc(scoreRef(bob, day, 'bob'), score('bob', 5, 3, day, { submittedAt: Timestamp.fromMillis(0) })),
  );
  // Positive counterpart: a server timestamp is accepted.
  await assertSucceeds(setDoc(scoreRef(bob, day, 'bob'), score('bob', 5, 3, day)));
});

// 5. A non-author cannot edit level content.
test('non-author changing level name denied', async () => {
  await seed('community_levels/L1', seededLevel('alice'));
  const bob = firestoreAs('bob');
  await assertFails(updateDoc(doc(bob, 'community_levels/L1'), { name: 'hacked' }));
  // Positive counterpart: the author may edit content.
  await assertSucceeds(
    updateDoc(doc(firestoreAs('alice'), 'community_levels/L1'), { name: 'Renamed' }),
  );
});

// 6. A like counter cannot be decremented without removing the like doc.
test('like decrement without like doc denied', async () => {
  await seed('community_levels/L1', { ...seededLevel('alice'), likes: 1 });
  await seed('community_levels/L1/likes/bob', {
    uid: 'bob',
    likedAt: Timestamp.fromMillis(1000),
  });
  const bob = firestoreAs('bob');
  await assertFails(updateDoc(doc(bob, 'community_levels/L1'), { likes: 0 }));
  // Positive counterpart: an atomic toggle (like doc removed + counter down).
  await assertSucceeds(
    runTransaction(bob, async (tx) => {
      tx.delete(doc(bob, 'community_levels/L1/likes/bob'));
      tx.update(doc(bob, 'community_levels/L1'), { likes: 0 });
    }),
  );
});

// 7. Ratings outside 0..5 are rejected.
test('rating outside 0-5 denied', async () => {
  await seed('community_levels/L1', seededLevel('alice'));
  const bob = firestoreAs('bob');
  await assertFails(
    setDoc(doc(bob, 'community_levels/L1/ratings/bob'), { uid: 'bob', rating: 6 }),
  );
  // Positive counterpart: a valid rating is accepted through the honest
  // transaction that also updates the parent aggregate.
  await assertSucceeds(
    runTransaction(bob, async (tx) => {
      tx.set(doc(bob, 'community_levels/L1/ratings/bob'), { uid: 'bob', rating: 5 });
      tx.update(doc(bob, 'community_levels/L1'), {
        ratingSum: increment(5),
        ratingCount: increment(1),
        difficulty: 5,
      });
    }),
  );
});

// Positive path: the exact transaction shape used by CommunityRepository.
test('like increment requires creating the like doc atomically', async () => {
  await seed('community_levels/L1', seededLevel('alice'));
  const bob = firestoreAs('bob');
  const levelRef = doc(bob, 'community_levels/L1');
  const likeRef = doc(bob, 'community_levels/L1/likes/bob');

  await assertFails(updateDoc(levelRef, { likes: 1 }));
  await assertSucceeds(
    runTransaction(bob, async (tx) => {
      tx.set(likeRef, { uid: 'bob', likedAt: serverTimestamp() });
      tx.update(levelRef, { likes: increment(1) });
    }),
  );
  // Already liked: a second increment cannot be manufactured.
  await assertFails(updateDoc(levelRef, { likes: 2 }));
});

// Positive path: the exact sum/count transaction used by CommunityRepository.
test('rating sum/count transaction accepted; forged average rejected', async () => {
  await seed('community_levels/L1', seededLevel('alice'));
  const bob = firestoreAs('bob');
  const levelRef = doc(bob, 'community_levels/L1');
  const ratingRef = doc(bob, 'community_levels/L1/ratings/bob');

  async function rate(rating) {
    await assertSucceeds(
      runTransaction(bob, async (tx) => {
        const levelSnap = await tx.get(levelRef);
        const prevSnap = await tx.get(ratingRef);
        const sum = levelSnap.get('ratingSum') ?? 0;
        const count = levelSnap.get('ratingCount') ?? 0;
        const prev = prevSnap.exists() ? prevSnap.get('rating') : 0;
        const delta = rating - prev;
        const newCount = count + (prevSnap.exists() ? 0 : 1);
        tx.set(ratingRef, { uid: 'bob', rating });
        tx.update(levelRef, {
          ratingSum: increment(delta),
          ratingCount: increment(prevSnap.exists() ? 0 : 1),
          difficulty: newCount > 0 ? (sum + delta) / newCount : 0,
        });
      }),
    );
  }

  await rate(4);
  await rate(2); // change an existing rating
  await assertFails(
    updateDoc(levelRef, { ratingSum: 99, ratingCount: 1, difficulty: 99 }),
  );
});

// Positive path: levels created before rating counters existed stay rateable.
test('rating a legacy level without rating counters is accepted', async () => {
  const legacy = seededLevel('alice');
  delete legacy.ratingSum;
  delete legacy.ratingCount;
  await seed('community_levels/L1', legacy);
  const bob = firestoreAs('bob');
  const levelRef = doc(bob, 'community_levels/L1');
  const ratingRef = doc(bob, 'community_levels/L1/ratings/bob');
  await assertSucceeds(
    runTransaction(bob, async (tx) => {
      tx.set(ratingRef, { uid: 'bob', rating: 3 });
      tx.update(levelRef, {
        ratingSum: increment(3),
        ratingCount: increment(1),
        difficulty: 3,
      });
    }),
  );
});

// Positive path: create defaults and server clock are required.
test('community create requires safe defaults and server timestamp', async () => {
  const alice = firestoreAs('alice');
  await assertSucceeds(
    setDoc(doc(alice, 'community_levels/L9'), {
      ...seededLevel('alice'),
      id: 'L9',
      uploadedAt: serverTimestamp(),
    }),
  );
  await assertFails(
    setDoc(doc(alice, 'community_levels/L10'), {
      ...seededLevel('alice'),
      id: 'L10',
      likes: 99,
      uploadedAt: serverTimestamp(),
    }),
  );
  await assertFails(
    setDoc(doc(alice, 'community_levels/L11'), {
      ...seededLevel('alice'),
      id: 'L11',
      name: '',
      uploadedAt: serverTimestamp(),
    }),
  );
});

// Exploit: a direct rating-doc write followed by a legitimate change would
// inflate ratingSum while leaving ratingCount untouched.
test('direct rating doc write cannot inflate ratingSum', async () => {
  await seed('community_levels/L1', seededLevel('alice'));
  const bob = firestoreAs('bob');
  const levelRef = doc(bob, 'community_levels/L1');
  const ratingRef = doc(bob, 'community_levels/L1/ratings/bob');

  await assertFails(setDoc(ratingRef, { uid: 'bob', rating: 0 }));

  // The honest transaction path still works from the untouched before-state.
  await assertSucceeds(
    runTransaction(bob, async (tx) => {
      tx.set(ratingRef, { uid: 'bob', rating: 5 });
      tx.update(levelRef, {
        ratingSum: increment(5),
        ratingCount: increment(1),
        difficulty: 5,
      });
    }),
  );
  await assertFails(setDoc(ratingRef, { uid: 'bob', rating: 1 }));

  let after;
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    after = await getDoc(ctx.firestore().doc('community_levels/L1'));
  });
  assert.equal(after.get('ratingSum'), 5);
  assert.equal(after.get('ratingCount'), 1);
});

// Exploit: a direct like-doc create then an "unlike" would drive likes below
// zero. Only the atomic toggle may create/delete the like doc.
test('direct like doc create cannot drive likes below zero', async () => {
  await seed('community_levels/L1', seededLevel('alice'));
  const bob = firestoreAs('bob');
  const levelRef = doc(bob, 'community_levels/L1');
  const likeRef = doc(bob, 'community_levels/L1/likes/bob');

  await assertFails(setDoc(likeRef, { uid: 'bob', likedAt: serverTimestamp() }));

  await assertSucceeds(
    runTransaction(bob, async (tx) => {
      tx.set(likeRef, { uid: 'bob', likedAt: serverTimestamp() });
      tx.update(levelRef, { likes: increment(1) });
    }),
  );
  await assertFails(deleteDoc(likeRef));

  let after;
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    after = await getDoc(ctx.firestore().doc('community_levels/L1'));
  });
  assert.equal(after.get('likes'), 1);
});

// Positive path: only improvements are accepted for a leaderboard score.
test('leaderboard improvement accepted, repeated score rejected', async () => {
  const bob = firestoreAs('bob');
  const day = today();
  const ref = scoreRef(bob, day, 'bob');
  await assertSucceeds(setDoc(ref, score('bob', 10, 2, day)));
  await assertFails(setDoc(ref, score('bob', 10, 2, day)));
  await assertSucceeds(setDoc(ref, score('bob', 8, 2, day)));
});

// FX-64 negative: a future day cannot be pre-seeded, even with a valid score.
test('future leaderboard day rejected', async () => {
  const bob = firestoreAs('bob');
  const future = today() + 1;
  await assertFails(setDoc(scoreRef(bob, future, 'bob'), score('bob', 1, 3, future)));
  // Today is still accepted (positive counterpart).
  await assertSucceeds(setDoc(scoreRef(bob, today(), 'bob'), score('bob', 5, 3, today())));
});

// FX-64 negative: an arbitrary past day is rejected.
test('past leaderboard day rejected', async () => {
  const bob = firestoreAs('bob');
  const past = today() - 2;
  await assertFails(setDoc(scoreRef(bob, past, 'bob'), score('bob', 1, 3, past)));
});

// FX-64 negative: the epochDay field must match the day in the path.
test('leaderboard epochDay mismatch rejected', async () => {
  const bob = firestoreAs('bob');
  const day = today();
  await assertFails(setDoc(scoreRef(bob, day, 'bob'), score('bob', 4, 2, day, { epochDay: day + 1 })));
});

// FX-64 negative: a score cannot be posted to another uid's document.
test('leaderboard write to another uid rejected', async () => {
  const bob = firestoreAs('bob');
  const day = today();
  await assertFails(setDoc(scoreRef(bob, day, 'alice'), score('alice', 4, 2, day)));
  await assertFails(setDoc(scoreRef(bob, day, 'alice'), score('bob', 4, 2, day)));
});

// FX-64 negative: leaderboard reads require authentication.
test('unauthenticated leaderboard read denied', async () => {
  const anonymous = firestoreAs(null);
  await assertFails(getDoc(scoreRef(anonymous, today(), 'bob')));
});

// FX-64 negative: the closed field set and display-name bounds are enforced.
test('malformed leaderboard score shape rejected', async () => {
  const bob = firestoreAs('bob');
  const day = today();
  await assertFails(setDoc(scoreRef(bob, day, 'bob'), score('bob', 4, 2, day, { extra: true })));
  await assertFails(setDoc(scoreRef(bob, day, 'bob'), score('bob', 4, 2, day, { displayName: 'x'.repeat(41) })));
  await assertFails(setDoc(scoreRef(bob, day, 'bob'), score('bob', 4, 2, day, { anonymous: true })));
  await assertFails(setDoc(scoreRef(bob, day, 'bob'), score('bob', 201, 2, day)));
  await assertFails(setDoc(scoreRef(bob, day, 'bob'), score('bob', 4, 4, day)));
  // Honest anonymous entry (empty display name) is accepted.
  await assertSucceeds(
    setDoc(scoreRef(bob, day, 'bob'), score('bob', 4, 2, day, { anonymous: true, displayName: '' })),
  );
});

// FX-87 negative: authorName/levelJson caps and the closed field set.
test('community content caps reject oversized payloads and extra fields', async () => {
  const alice = firestoreAs('alice');
  await assertFails(
    setDoc(doc(alice, 'community_levels/L20'), {
      ...seededLevel('alice'),
      id: 'L20',
      authorName: 'A'.repeat(41),
      uploadedAt: serverTimestamp(),
    }),
  );
  await assertFails(
    setDoc(doc(alice, 'community_levels/L21'), {
      ...seededLevel('alice'),
      id: 'L21',
      levelJson: 'x'.repeat(64001),
      uploadedAt: serverTimestamp(),
    }),
  );
  await assertFails(
    setDoc(doc(alice, 'community_levels/L22'), {
      ...seededLevel('alice'),
      id: 'L22',
      injected: true,
      uploadedAt: serverTimestamp(),
    }),
  );
  await assertSucceeds(
    setDoc(doc(alice, 'community_levels/L23'), {
      ...seededLevel('alice'),
      id: 'L23',
      uploadedAt: serverTimestamp(),
    }),
  );
});

// FX-87: reports have a reporter read path and a moderator-claim read path.
test('reports readable by reporter and moderator only', async () => {
  const bob = firestoreAs('bob');
  const reportRef = doc(bob, 'community_levels/L1/reports/R1');
  const validReport = {
    levelId: 'L1',
    reporterUid: 'bob',
    reason: 'spam',
    createdAt: serverTimestamp(),
  };
  await assertSucceeds(setDoc(reportRef, validReport));
  await assertFails(setDoc(doc(bob, 'community_levels/L1/reports/R2'), { ...validReport, reporterUid: 'alice' }));
  await assertFails(setDoc(doc(bob, 'community_levels/L1/reports/R3'), { ...validReport, extra: 1 }));
  await assertSucceeds(getDoc(reportRef));
  await assertFails(getDoc(doc(firestoreAs('alice'), 'community_levels/L1/reports/R1')));
  await assertSucceeds(getDoc(doc(firestoreAs('mod', { moderator: true }), 'community_levels/L1/reports/R1')));
  await assertFails(updateDoc(reportRef, { reason: 'edited' }));
});
