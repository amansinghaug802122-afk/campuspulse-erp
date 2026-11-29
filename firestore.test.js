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

test("Unauthenticated user: denied read and write on users and assignments", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauth",
      email: "unauth@gmail.com",
      preferredRole: "STUDENT",
      selectedChildId: "stu-1",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("assignments").get()
  );
});

test("Authenticated owner: valid UserProfile create and partial updates succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();
  const created = new Date(Date.now() - 10000);

  // Mirrors CampusCloudRepository.syncSignedInUser (no @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Sharma",
      email: "alice@gmail.com",
      photoUrl: "https://example.com/photo.jpg",
      preferredRole: "ADMIN",
      selectedChildId: "stu-1",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mirrors CampusCloudRepository.updateUserPreferences partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredRole: "PARENT",
      selectedChildId: "stu-6",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner get succeeds; collection list on /users is forbidden for PII isolation
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());
});

test("UserProfile security bounds: rejects cross-user access, ghost fields, invalid roles, and future timestamps", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob Verma",
      email: "bob@gmail.com",
      preferredRole: "TEACHER",
      selectedChildId: "stu-1",
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Cross-user isolation
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      preferredRole: "STUDENT",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field (Shadow Update)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@gmail.com",
      preferredRole: "ADMIN",
      selectedChildId: "stu-1",
      isSuperAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid role enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@gmail.com",
      preferredRole: "SUPERUSER",
      selectedChildId: "stu-1",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@gmail.com",
      preferredRole: "ADMIN",
      selectedChildId: "stu-1",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: created,
    })
  );
});

test("CampusAssignment subcollection: owner CRUD + list succeed and invalid payloads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const assignmentRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("assignments")
    .doc("asg-101");

  // Mirrors CampusCloudRepository.upsertAssignment create payload (NO `id` field)
  await assertSucceeds(
    assignmentRef.set({
      userId: ALICE_UID,
      courseId: "crs-1",
      gradeLevel: "Grade 10-A",
      title: "Calculus Worksheet 4",
      description: "Complete integration problems 1-10.",
      dueDate: "Dec 05, 2026",
      maxPoints: 100,
      attachmentName: "Calc_W4.pdf",
      sharedBy: "Prof. Ananya Verma",
      sharedAt: "Nov 28, 2026",
      submissionCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mirrors CampusCloudRepository.upsertAssignment partial update
  await assertSucceeds(
    assignmentRef.update({
      submissionCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner list succeeds on user-scoped subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("assignments").get()
  );

  // Cross-user read/list/write fails
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("assignments").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("assignments").doc("asg-101").get()
  );

  // Reject `@DocumentId` id key in payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("assignments")
      .doc("asg-bad-id")
      .set({
        id: "asg-bad-id",
        userId: ALICE_UID,
        courseId: "crs-1",
        gradeLevel: "Grade 10-A",
        title: "Invalid with id",
        description: "Should fail",
        dueDate: "Dec 05, 2026",
        maxPoints: 50,
        sharedBy: "Teacher",
        sharedAt: "Nov 28, 2026",
        submissionCount: 0,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject out-of-bounds maxPoints
  await assertFails(
    assignmentRef.update({
      maxPoints: 9999,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    assignmentRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner delete succeeds
  await assertSucceeds(assignmentRef.delete());
});
