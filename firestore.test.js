const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    displayName: "Alex Blockson",
    studentCode: "EP-48291A",
    learningTrack: "Voxel Engineering",
    xp: 120,
    epCoins: 150,
    questsCompleted: 2,
    avatarSkin: "peach",
    avatarHair: "classic_cap",
    avatarOutfit: "varsity_hoodie",
    avatarAccessory: "none",
    avatarAccent: "periwinkle",
    avatarExpression: "happy",
    ownedItems: ["classic_cap", "varsity_hoodie", "peach", "periwinkle", "none"],
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write profiles or quest logs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("quest_logs").get());
});

test("Authenticated owner can create, read, and update profile via allowed action branches", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(userRef.set(validProfile(ALICE_UID)));
  await assertSucceeds(userRef.get());

  // Action: Update Student ID Display Name & Learning Track
  await assertSucceeds(
    userRef.update({
      displayName: "Alex Voxel",
      learningTrack: "Cosmic Math",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action: Customize 3D Blocky Avatar
  await assertSucceeds(
    userRef.update({
      avatarSkin: "mint_bot",
      avatarHair: "classic_cap",
      avatarOutfit: "varsity_hoodie",
      avatarAccessory: "none",
      avatarAccent: "mint",
      avatarExpression: "excited",
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Action: Record Quest Reward
  await assertSucceeds(
    userRef.update({
      xp: 220,
      epCoins: 200,
      questsCompleted: 3,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Action: Purchase Boutique Item
  await assertSucceeds(
    userRef.update({
      epCoins: 100,
      ownedItems: ["classic_cap", "varsity_hoodie", "peach", "periwinkle", "none", "wizard_hat"],
      updatedAt: new Date(Date.now() - 700),
    })
  );
});

test("Security rules reject ghost fields, @DocumentId id key, future timestamps, and reward tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const userRef = aliceDb.collection("users").doc(ALICE_UID);

  // Reject extra ghost field / @DocumentId id key on create
  await assertFails(
    userRef.set({
      ...validProfile(ALICE_UID),
      id: ALICE_UID,
    })
  );

  // Reject future timestamp
  await assertFails(
    userRef.set(validProfile(ALICE_UID, new Date(Date.now() + 60000)))
  );

  await assertSucceeds(userRef.set(validProfile(ALICE_UID)));

  // Reject tampered coin increase during purchase action
  await assertFails(
    userRef.update({
      epCoins: 9999,
      ownedItems: ["classic_cap", "varsity_hoodie", "peach", "periwinkle", "none", "wizard_hat"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject excessive quest reward (> +500 XP)
  await assertFails(
    userRef.update({
      xp: 5000,
      epCoins: 200,
      questsCompleted: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable studentCode or createdAt tampering
  await assertFails(
    userRef.update({
      studentCode: "EP-HACKED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's profile or quest logs", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID));
    await ctx
      .firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("quest_logs")
      .doc("log_1")
      .set({
        userId: ALICE_UID,
        zoneId: "logic_blocks",
        zoneTitle: "Logic Blocks",
        score: 100,
        xpEarned: 80,
        coinsEarned: 50,
        createdAt: new Date(Date.now() - 2000),
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("quest_logs").get()
  );
});

test("Owner can create and list immutable quest logs with Kotlin-aligned query", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const logsCol = aliceDb.collection("users").doc(ALICE_UID).collection("quest_logs");

  // Empty list query must succeed (no existing() inspection on subcollection allow list)
  await assertSucceeds(logsCol.orderBy("createdAt", "desc").get());

  await assertSucceeds(
    logsCol.doc("log_abc1").set({
      userId: ALICE_UID,
      zoneId: "code_grid",
      zoneTitle: "Code Grid",
      score: 100,
      xpEarned: 100,
      coinsEarned: 60,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Ordered query succeeds
  await assertSucceeds(logsCol.orderBy("createdAt", "desc").limit(20).get());

  // Quest logs are immutable (update rejected)
  await assertFails(logsCol.doc("log_abc1").update({ score: 50 }));

  // Invalid zoneId rejected
  await assertFails(
    logsCol.doc("log_bad").set({
      userId: ALICE_UID,
      zoneId: "invalid_zone",
      zoneTitle: "Bad",
      score: 100,
      xpEarned: 50,
      coinsEarned: 50,
      createdAt: new Date(Date.now() - 1000),
    })
  );
});
