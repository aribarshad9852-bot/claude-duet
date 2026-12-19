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

test("Unauthenticated user cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(db.doc(`users/${ALICE_UID}`).get());
  await assertFails(db.collection(`users/${ALICE_UID}/tasks`).get());
  await assertFails(
    db.doc(`users/${ALICE_UID}/tasks/t1`).set({
      userId: ALICE_UID,
      title: "Nope",
      detail: "Blocked",
      status: "WORKING",
      channelId: "main",
      suggested: false,
      upNext: false,
      resolved: false,
      priorityScore: 1,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Owner can create, update, and list tasks; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/tasks/task_1`).set({
      userId: ALICE_UID,
      title: "Triage investor inbox",
      detail: "Draft replies for urgent items",
      status: "NEEDS_INPUT",
      channelId: "inbox",
      timestampLabel: "now",
      suggested: false,
      upNext: false,
      resolved: false,
      priorityScore: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/tasks`).get());
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/tasks/task_1`).update({
      resolved: true,
      status: "RESOLVED",
      updatedAt: updated,
    })
  );

  // Reject cross-user access
  await assertFails(bobDb.doc(`users/${ALICE_UID}/tasks/task_1`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/tasks`).get());
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}/tasks/task_1`).update({
      title: "Hijacked",
      updatedAt: updated,
    })
  );

  // Reject immutable createdAt tamper
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/tasks/task_1`).update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Reject unexpected @DocumentId 'id' field
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/tasks/task_2`).set({
      id: "task_2",
      userId: ALICE_UID,
      title: "Bad ID key",
      detail: "Should fail",
      status: "WORKING",
      channelId: "inbox",
      suggested: false,
      upNext: false,
      resolved: false,
      priorityScore: 2,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/tasks/task_3`).set({
      userId: ALICE_UID,
      title: "Future timestamp",
      detail: "Should fail",
      status: "WORKING",
      channelId: "inbox",
      suggested: false,
      upNext: false,
      resolved: false,
      priorityScore: 2,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("User profile, memories, connectors, routines, messages, and actionLogs enforce schema & isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}`).set({
      userId: ALICE_UID,
      displayName: "Arib",
      email: "aribarshad9852@gmail.com",
      darkTheme: true,
      autonomyDefault: "DRAFT_STAGE",
      onboardingDone: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(aliceDb.collection("users").get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}`).get());

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/memories/mem_1`).set({
      userId: ALICE_UID,
      fact: "Keep emails concise and warm.",
      category: "Style",
      enabled: true,
      pinned: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/connectors/con_gmail`).set({
      userId: ALICE_UID,
      name: "Gmail",
      description: "Read, summarize, and draft emails",
      category: "GOOGLE",
      connected: true,
      autonomyRung: "DRAFT_STAGE",
      syncedSummary: "Synced just now",
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/connectors/con_bad`).set({
      userId: ALICE_UID,
      name: "Bad",
      description: "Bad rung",
      category: "GOOGLE",
      connected: true,
      autonomyRung: "UNLIMITED_ROOT",
      syncedSummary: "Nope",
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/routines/rt_1`).set({
      userId: ALICE_UID,
      name: "Morning brief",
      prompt: "Summarize urgent emails and today's calendar.",
      scheduleLabel: "Daily · 8:00 AM",
      intervalMinutes: 1440,
      enabled: true,
      autonomyRung: "DRAFT_STAGE",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/messages/msg_1`).set({
      userId: ALICE_UID,
      channelId: "meeting_prep",
      role: "USER",
      text: "Check my morning schedule",
      createdAt: now,
    })
  );
  // Messages are immutable (no update)
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/messages/msg_1`).update({ text: "Tampered" })
  );

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/actionLogs/log_1`).set({
      userId: ALICE_UID,
      toolName: "set_alarm",
      connector: "Phone",
      riskLevel: "LOW",
      status: "DONE",
      inputSummary: "7:30 AM weekday alarm",
      outputSummary: "Alarm intent opened",
      reversible: true,
      reverted: false,
      latencyMs: 120,
      executedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/actionLogs/log_1`).update({
      status: "REVERTED",
      reverted: true,
    })
  );
  await assertFails(bobDb.collection(`users/${ALICE_UID}/actionLogs`).get());
});
