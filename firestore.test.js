const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_10";
const BOB_UID = "bob_student_10";
const ADMIN_UID = "admin_dhaari_1";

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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("institutions").get());
  await assertFails(unauth.collection("reviews").where("status", "==", "APPROVED").get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice",
      board: "SSLC",
      goal: "HIGHER_STUDIES",
      language: "en",
      themeMode: "SYSTEM",
      streakDays: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile and goals subcollection enforce owner isolation and Kotlin payloads", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Aarav",
      board: "SSLC",
      goal: "HIGHER_STUDIES",
      language: "en",
      themeMode: "SYSTEM",
      bookmarkedPathIds: ["puc_pcmc"],
      completedSkillIds: ["skill_python_basics"],
      preparingExamIds: ["kcet"],
      shortlistedCollegeIds: ["rvce_blr"],
      checkedDocIds: ["doc_sslc_marks"],
      streakDays: 1,
      lastActiveDate: "2026-12-14",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds while preserving createdAt
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      language: "kn",
      streakDays: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read/write fails
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ name: "Hijack", updatedAt: new Date(Date.now() - 1000) }));

  // Shadow field injection fails
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Subcollection goals: create, list (unfiltered under userId), update, cross-user fail
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("goals").doc("goal_1").set({
      userId: ALICE_UID,
      title: "Solve KCET mock test",
      category: "EXAM_PREP",
      dueDate: "2026-12-20",
      completed: false,
      reminderEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("goals").get());
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("goals").doc("goal_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("goals").get());
});

test("Institutions are read-only for regular users and writable by admins", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admins").doc(ADMIN_UID).set({ role: "admin" });
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const admin = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const now = new Date(Date.now() - 5000);

  const instPayload = {
    name: "Government Polytechnic Bengaluru",
    state: "Karnataka",
    district: "Bengaluru Urban",
    city: "Bengaluru",
    type: "GOVERNMENT",
    level: "DIPLOMA",
    affiliation: "DTE Karnataka",
    establishedYear: 1946,
    minFeeInr: 4500,
    maxFeeInr: 7500,
    rating: 4.3,
    nirfRank: 0,
    hostelAvailable: true,
    medium: "English",
    source: "DTE Karnataka / AICTE",
    lastUpdated: "2026-11-01",
    website: "https://dtek.karnataka.gov.in",
    phone: "080-22220000",
    updatedAt: now,
  };

  await assertFails(alice.collection("institutions").doc("gpt_blr").set(instPayload));
  await assertSucceeds(admin.collection("institutions").doc("gpt_blr").set(instPayload));
  await assertSucceeds(alice.collection("institutions").get());
  await assertFails(alice.collection("institutions").doc("gpt_blr").update({ minFeeInr: 1, updatedAt: now }));
});

test("Reviews allow aligned approved queries, owner edits, and admin moderation", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admins").doc(ADMIN_UID).set({ role: "admin" });
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const admin = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    alice.collection("reviews").doc("rev_1").set({
      userId: ALICE_UID,
      authorName: "Aarav",
      institutionId: "gpt_blr",
      rating: 5,
      course: "Diploma CSE",
      year: 2025,
      text: "Great labs and very affordable government fees.",
      pros: "Low fees, supportive faculty",
      cons: "Old hostel block",
      helpfulCount: 0,
      status: "APPROVED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Aligned query succeeds, unfiltered fails
  await assertSucceeds(
    bob.collection("reviews").where("institutionId", "==", "gpt_blr").where("status", "==", "APPROVED").get()
  );
  await assertFails(bob.collection("reviews").get());

  // Bob cannot edit Alice's review
  await assertFails(bob.collection("reviews").doc("rev_1").update({ rating: 1, updatedAt: new Date(Date.now() - 1000) }));

  // Bob can report Alice's review
  await assertSucceeds(
    bob.collection("review_reports").doc("rep_1").set({
      reporterId: BOB_UID,
      reviewId: "rev_1",
      institutionId: "gpt_blr",
      reason: "Suspicious duplicate review",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin can moderate review to REMOVED
  await assertSucceeds(
    admin.collection("reviews").doc("rev_1").update({
      status: "REMOVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
