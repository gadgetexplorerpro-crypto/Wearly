const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated user: cannot read, create, update, or delete user accounts or records", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("data_records").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      acceptedPrivacyVersion: "1.0",
      acceptedTermsVersion: "1.0",
      wardrobeItemCount: 0,
      outfitCount: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner: can create, read, update, and delete own UserAccount and UserDataRecord", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 10000);

  // Create account document (without @DocumentId `id` field, omitting optional null keys)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Elena Vance",
      email: "elena@example.com",
      acceptedPrivacyVersion: "1.0",
      acceptedTermsVersion: "1.0",
      wardrobeItemCount: 12,
      outfitCount: 4,
      githubLegalBaseUrl: "https://wearly-wardrobe.github.io/wearly",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Read own account document
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update on mutable fields succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      wardrobeItemCount: 15,
      outfitCount: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Create subcollection data record
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("data_records").doc("wardrobe_summary").set({
      userId: ALICE_UID,
      recordType: "WARDROBE_SUMMARY",
      title: "Wardrobe Cloud Sync",
      itemCount: 15,
      outfitCount: 5,
      createdAt: past,
      updatedAt: past,
    })
  );

  // List own data_records subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("data_records").get()
  );

  // Delete data record (Delete Data Only flow)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("data_records").doc("wardrobe_summary").delete()
  );

  // Delete account root document (Delete Account flow)
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());
});

test("Cross-user isolation: Bob cannot read, list, create, update, or delete Alice's account or data", async () => {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      acceptedPrivacyVersion: "1.0",
      acceptedTermsVersion: "1.0",
      wardrobeItemCount: 5,
      outfitCount: 2,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("users").doc(ALICE_UID).collection("data_records").doc("rec_1").set({
      userId: ALICE_UID,
      recordType: "LEGAL_CONSENT",
      title: "Legal Acceptance",
      itemCount: 5,
      outfitCount: 2,
      createdAt: past,
      updatedAt: past,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Pwned", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("data_records").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("data_records").doc("rec_1").delete());
});

test("Security bounds: reject shadow ghost fields, immutable createdAt changes, future timestamps, and invalid recordType", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 10000);

  // Ghost field rejected on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      acceptedPrivacyVersion: "1.0",
      acceptedTermsVersion: "1.0",
      wardrobeItemCount: 0,
      outfitCount: 0,
      isAdmin: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      acceptedPrivacyVersion: "1.0",
      acceptedTermsVersion: "1.0",
      wardrobeItemCount: 0,
      outfitCount: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: past,
    })
  );

  // Valid create followed by invalid immutable createdAt update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      acceptedPrivacyVersion: "1.0",
      acceptedTermsVersion: "1.0",
      wardrobeItemCount: 0,
      outfitCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid recordType rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("data_records").doc("bad_rec").set({
      userId: ALICE_UID,
      recordType: "ADMIN_OVERRIDE",
      title: "Bad",
      itemCount: 0,
      outfitCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
});
