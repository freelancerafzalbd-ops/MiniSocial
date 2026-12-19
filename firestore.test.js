const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_EMAIL = "afzalbd181@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user: denied across private and public collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("posts").get());
  await assertFails(db.collection("earning_channels").get());
  await assertFails(
    db.collection("posts").doc("p1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      text: "Hello",
      mediaType: "NONE",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User account: owner create/update works, role escalation & cross-user read fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Carter",
      email: "alice@example.com",
      referralCode: "MSALICE1",
      accountLevel: 1,
      role: "USER",
      checkInStreak: 0,
      followersCount: 0,
      followingCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Role escalation blocked on create
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      referralCode: "MSBOB123",
      accountLevel: 1,
      role: "ADMIN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Role escalation blocked on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user PII read blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Owner bio partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Digital creator",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Wallet & immutable transaction ledger: owner isolation and no deletes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").set({
      userId: ALICE_UID,
      availableBalance: 2.5,
      pendingBalance: 0.5,
      totalEarnings: 3.0,
      todayEarnings: 0.5,
      totalWithdrawn: 0.0,
      updatedAt: now,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("wallet").doc("main").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      type: "CHECKIN",
      direction: "CREDIT",
      amount: 0.25,
      status: "COMPLETED",
      title: "Daily Check-In Day 1",
      createdAt: now,
    })
  );

  // Transactions cannot be mutated or deleted by user
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({ amount: 999 })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").delete()
  );
});

test("Daily check-in prevents duplicate claims for same dateKey", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const payload = {
    userId: ALICE_UID,
    dateKey: "2026-12-18",
    dayNumber: 1,
    rewardAmount: 0.1,
    createdAt: now,
  };
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("checkins").doc("2026-12-18").set(payload)
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("checkins").doc("2026-12-18").update({ rewardAmount: 5 })
  );
});

test("Social posts & stories: valid create, counter update, non-owner delete blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      text: "First MiniSocial post!",
      mediaUris: ["file:///sample.jpg"],
      mediaType: "IMAGE",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can like (update likesCount only)
  await assertSucceeds(
    bobDb.collection("posts").doc("post_1").update({
      likesCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot edit Alice's text or delete her post
  await assertFails(
    bobDb.collection("posts").doc("post_1").update({
      text: "Tampered",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("posts").doc("post_1").delete());

  // Future timestamp rejected
  await assertFails(
    bobDb.collection("posts").doc("post_future").set({
      authorId: BOB_UID,
      authorName: "Bob",
      text: "Future hack",
      mediaType: "NONE",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Admin RBAC: spoofed unverified email rejected; verified admin email succeeds", async () => {
  const spoofedDb = testEnv.authenticatedContext("spoof_1", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  const channelPayload = {
    title: "Micro Jobs",
    description: "Complete verified micro tasks",
    category: "TASKS",
    enabled: true,
    rewardAmount: 0.25,
    dailyLimit: 10,
    minLevel: 1,
    requiresApproval: true,
    sortOrder: 1,
    updatedAt: now,
  };

  await assertFails(
    spoofedDb.collection("earning_channels").doc("micro_jobs").set(channelPayload)
  );
  await assertSucceeds(
    adminDb.collection("earning_channels").doc("micro_jobs").set(channelPayload)
  );
});

test("Submissions & support tickets: scoped list succeeds; unfiltered non-admin list fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("submissions").doc("sub_1").set({
      userId: ALICE_UID,
      userName: "Alice",
      category: "MICRO_JOB",
      targetId: "job_1",
      targetTitle: "Review App",
      proofText: "Submitted screenshot",
      rewardAmount: 0.5,
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Scoped query matches rule
  await assertSucceeds(
    aliceDb.collection("submissions").where("userId", "==", ALICE_UID).get()
  );
  // Unfiltered query rejected for non-admin
  await assertFails(aliceDb.collection("submissions").get());
  // Admin can list all submissions
  await assertSucceeds(adminDb.collection("submissions").get());
});
