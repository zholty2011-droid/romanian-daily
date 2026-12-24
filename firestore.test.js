const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');

const PROJECT_ID = 'gen-lang-client-0169725532';
const RULES = fs.readFileSync('firestore.rules', 'utf8');

const [EMU_HOST, EMU_PORT_STR] = (process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8085').split(':');
const EMU_PORT = Number(EMU_PORT_STR || '8085');

function ts(msOffset = 0) {
  return new Date(Date.now() + msOffset);
}

function makeProfile(uid, code = 'ABC123', overrides = {}) {
  return {
    userId: uid,
    displayName: `User ${uid}`,
    friendCode: code,
    currentDay: 1,
    learnedWordsCount: 10,
    streak: 1,
    petName: 'Bruma',
    petEmoji: '🦊',
    petLevel: 1,
    lastActiveDate: '2026-12-22',
    createdAt: ts(-5000),
    updatedAt: ts(-5000),
    ...overrides,
  };
}

function makeCodeDoc(uid, code = 'ABC123', overrides = {}) {
  return {
    userId: uid,
    friendCode: code,
    displayName: `User ${uid}`,
    createdAt: ts(-5000),
    ...overrides,
  };
}

function makeBuddy(ownerUid, buddyUid, code, status, shareNotifications = true, overrides = {}) {
  return {
    ownerUid,
    buddyUid,
    displayName: `User ${buddyUid}`,
    friendCode: code,
    status,
    shareNotifications,
    createdAt: ts(-5000),
    updatedAt: ts(-5000),
    ...overrides,
  };
}

function makeNotif(recipientUid, senderUid, kind, overrides = {}) {
  return {
    recipientUid,
    senderUid,
    senderName: `User ${senderUid}`,
    kind,
    message: 'Привет! Пора на урок румынского.',
    seen: false,
    createdAt: ts(-5000),
    ...overrides,
  };
}

let testEnv;

test.before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: RULES,
      host: EMU_HOST,
      port: EMU_PORT,
    },
  });
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

test.after(async () => {
  if (testEnv) await testEnv.cleanup();
});

test('unauthenticated users are denied everywhere', async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection('public_profiles').doc('alice').get());
  await assertFails(unauth.collection('friend_codes').doc('ABC123').get());
  await assertFails(unauth.collection('users').doc('alice').collection('buddies').doc('bob').get());
  await assertFails(unauth.collection('users').doc('alice').collection('notifications').doc('n1').get());
  await assertFails(unauth.collection('public_profiles').doc('alice').set(makeProfile('alice')));
});

test('public_profiles: owner CRUD, no list scraping, accepted buddy read only', async () => {
  const aliceDb = testEnv.authenticatedContext('alice').firestore();
  const bobDb = testEnv.authenticatedContext('bob').firestore();
  const strangerDb = testEnv.authenticatedContext('stranger').firestore();

  // Owner create & read
  await assertSucceeds(aliceDb.collection('public_profiles').doc('alice').set(makeProfile('alice', 'ALICE1')));
  await assertSucceeds(aliceDb.collection('public_profiles').doc('alice').get());

  // Stranger cannot read or list
  await assertFails(strangerDb.collection('public_profiles').doc('alice').get());
  await assertFails(bobDb.collection('public_profiles').doc('alice').get());
  await assertFails(aliceDb.collection('public_profiles').get());

  // Future timestamp rejected
  await assertFails(
    bobDb.collection('public_profiles').doc('bob').set(makeProfile('bob', 'BOB123', { updatedAt: ts(60_000) }))
  );

  // Oversized displayName rejected
  await assertFails(
    bobDb.collection('public_profiles').doc('bob').set(makeProfile('bob', 'BOB123', { displayName: 'A'.repeat(51) }))
  );

  // Seed accepted buddy relationship on Alice's side
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection('users').doc('alice').collection('buddies').doc('bob')
      .set(makeBuddy('alice', 'bob', 'BOB123', 'ACCEPTED', true));
  });

  // Now Bob can read Alice's profile, stranger still cannot
  await assertSucceeds(bobDb.collection('public_profiles').doc('alice').get());
  await assertFails(strangerDb.collection('public_profiles').doc('alice').get());

  // Owner update allowed fields succeeds; changing immutable friendCode fails
  await assertSucceeds(
    aliceDb.collection('public_profiles').doc('alice').update({
      currentDay: 2,
      learnedWordsCount: 25,
      updatedAt: ts(-1000),
    })
  );
  await assertFails(
    aliceDb.collection('public_profiles').doc('alice').update({
      friendCode: 'ZZZZZZ',
      updatedAt: ts(-500),
    })
  );
});

test('friend_codes: exact lookup allowed, list denied, invalid code rejected', async () => {
  const aliceDb = testEnv.authenticatedContext('alice').firestore();
  const bobDb = testEnv.authenticatedContext('bob').firestore();

  await assertSucceeds(aliceDb.collection('friend_codes').doc('ALICE1').set(makeCodeDoc('alice', 'ALICE1')));
  await assertSucceeds(bobDb.collection('friend_codes').doc('ALICE1').get());
  await assertFails(bobDb.collection('friend_codes').get());
  await assertFails(bobDb.collection('friend_codes').doc('bad').get());
  await assertFails(bobDb.collection('friend_codes').doc('ALICE1').update({ displayName: 'Hacked' }));
  await assertSucceeds(aliceDb.collection('friend_codes').doc('ALICE1').update({ displayName: 'Alice M.' }));
});

test('buddies: request, accept, notification toggle, decline, remove', async () => {
  const aliceDb = testEnv.authenticatedContext('alice').firestore();
  const bobDb = testEnv.authenticatedContext('bob').firestore();
  const eveDb = testEnv.authenticatedContext('eve').firestore();

  // Alice sends friend request to Bob
  await assertSucceeds(
    aliceDb.collection('users').doc('alice').collection('buddies').doc('bob')
      .set(makeBuddy('alice', 'bob', 'BOB123', 'PENDING_OUT', true))
  );
  await assertSucceeds(
    aliceDb.collection('users').doc('bob').collection('buddies').doc('alice')
      .set(makeBuddy('bob', 'alice', 'ALICE1', 'PENDING_IN', true))
  );

  // Eve cannot read Bob's buddies or inject ACCEPTED directly
  await assertFails(eveDb.collection('users').doc('bob').collection('buddies').get());
  await assertFails(
    eveDb.collection('users').doc('bob').collection('buddies').doc('eve')
      .set(makeBuddy('bob', 'eve', 'EVE123', 'ACCEPTED', true))
  );

  // Bob accepts request on both docs
  await assertSucceeds(
    bobDb.collection('users').doc('bob').collection('buddies').doc('alice')
      .update({ status: 'ACCEPTED', updatedAt: ts(-1000) })
  );
  await assertSucceeds(
    bobDb.collection('users').doc('alice').collection('buddies').doc('bob')
      .update({ status: 'ACCEPTED', displayName: 'Bob', updatedAt: ts(-1000) })
  );

  // Bob can toggle shareNotifications on his own doc; Alice cannot modify Bob's toggle
  await assertSucceeds(
    bobDb.collection('users').doc('bob').collection('buddies').doc('alice')
      .update({ shareNotifications: false, updatedAt: ts(-500) })
  );
  await assertFails(
    aliceDb.collection('users').doc('bob').collection('buddies').doc('alice')
      .update({ shareNotifications: true, updatedAt: ts(-400) })
  );

  // A stranger cannot break a friendship; either friend can remove both entries
  await assertFails(
    eveDb.collection('users').doc('bob').collection('buddies').doc('alice').delete()
  );
  await assertSucceeds(
    aliceDb.collection('users').doc('bob').collection('buddies').doc('alice').delete()
  );
  await assertSucceeds(
    aliceDb.collection('users').doc('alice').collection('buddies').doc('bob').delete()
  );

  // Deleting an entry that is already gone is allowed, and the friend can be added again
  await assertSucceeds(
    aliceDb.collection('users').doc('bob').collection('buddies').doc('alice').delete()
  );
  await assertSucceeds(
    aliceDb.collection('users').doc('bob').collection('buddies').doc('alice')
      .set(makeBuddy('bob', 'alice', 'ALICE1', 'PENDING_IN', true))
  );
});

test('notifications: gated by ACCEPTED + shareNotifications and recipient-only seen update', async () => {
  const aliceDb = testEnv.authenticatedContext('alice').firestore();
  const bobDb = testEnv.authenticatedContext('bob').firestore();
  const eveDb = testEnv.authenticatedContext('eve').firestore();

  // Stranger can send FRIEND_REQUEST, cannot send NUDGE
  await assertSucceeds(
    aliceDb.collection('users').doc('bob').collection('notifications').doc('req1')
      .set(makeNotif('bob', 'alice', 'FRIEND_REQUEST'))
  );
  await assertFails(
    aliceDb.collection('users').doc('bob').collection('notifications').doc('nudge_blocked')
      .set(makeNotif('bob', 'alice', 'NUDGE'))
  );

  // Self-notification rejected
  await assertFails(
    aliceDb.collection('users').doc('alice').collection('notifications').doc('self')
      .set(makeNotif('alice', 'alice', 'NUDGE'))
  );

  // Seed accepted buddy WITH notifications disabled
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection('users').doc('bob').collection('buddies').doc('alice')
      .set(makeBuddy('bob', 'alice', 'ALICE1', 'ACCEPTED', false));
  });

  // Still blocked while shareNotifications == false
  await assertFails(
    aliceDb.collection('users').doc('bob').collection('notifications').doc('nudge_off')
      .set(makeNotif('bob', 'alice', 'NUDGE'))
  );

  // Enable shareNotifications on Bob's doc
  await assertSucceeds(
    bobDb.collection('users').doc('bob').collection('buddies').doc('alice')
      .update({ shareNotifications: true, updatedAt: ts(-1000) })
  );

  // Now NUDGE and DAY_DONE succeed
  await assertSucceeds(
    aliceDb.collection('users').doc('bob').collection('notifications').doc('nudge_ok')
      .set(makeNotif('bob', 'alice', 'NUDGE'))
  );
  await assertSucceeds(
    aliceDb.collection('users').doc('bob').collection('notifications').doc('done_ok')
      .set(makeNotif('bob', 'alice', 'DAY_DONE'))
  );

  // Oversized message rejected
  await assertFails(
    aliceDb.collection('users').doc('bob').collection('notifications').doc('too_long')
      .set(makeNotif('bob', 'alice', 'CHEER', { message: 'x'.repeat(201) }))
  );

  // Only Bob can mark seen; changing message is forbidden; Eve cannot read
  await assertSucceeds(
    bobDb.collection('users').doc('bob').collection('notifications').doc('nudge_ok')
      .update({ seen: true })
  );
  await assertFails(
    bobDb.collection('users').doc('bob').collection('notifications').doc('nudge_ok')
      .update({ message: 'tampered' })
  );
  await assertFails(
    eveDb.collection('users').doc('bob').collection('notifications').doc('nudge_ok').get()
  );
});
