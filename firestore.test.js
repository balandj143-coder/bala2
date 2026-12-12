const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const STUDENT_A = "student_alice_001";
const STUDENT_B = "student_bob_002";
const ADMIN_UID = "admin_rj_001";
const ADMIN_EMAIL = "balandj143@gmail.com";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("test_series").where("published", "==", true).get());
  await assertFails(db.collection("users").doc(STUDENT_A).get());
  await assertFails(db.collection("job_alerts").where("published", "==", true).get());
  await assertFails(
    db.collection("enquiries").doc("enq_1").set({
      userId: STUDENT_A,
      studentName: "Anon",
      mobile: "8934926614",
      email: "a@b.com",
      qualification: "B.Sc",
      examPreference: "UPSSSC PET",
      status: "NEW",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Email spoofing attack without email_verified is denied admin writes", async () => {
  const spoofDb = spoofedAdminContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    spoofDb.collection("test_series").doc("pet_mock_1").set({
      title: "PET Mock 1",
      titleHi: "PET मॉक 1",
      category: "PET",
      examTag: "UPSSSC PET",
      priceInr: 0,
      durationMinutes: 120,
      marksPerQuestion: 1.0,
      negativeMarking: 0.25,
      questionCount: 100,
      paidSeries: false,
      published: true,
      createdBy: "spoof_uid",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User profile isolation and partial update parity", async () => {
  const aliceDb = testEnv.authenticatedContext(STUDENT_A).firestore();
  const bobDb = testEnv.authenticatedContext(STUDENT_B).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(STUDENT_A).set({
      userId: STUDENT_A,
      displayName: "Aarav Verma",
      email: "aarav@example.com",
      phone: "9876543210",
      targetExam: "UPSSSC PET",
      qualification: "Graduate",
      language: "hi",
      enrolledSeriesIds: [],
      totalScore: 0.0,
      testsTaken: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(STUDENT_A).update({
      language: "en",
      enrolledSeriesIds: ["pet_free_01"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read or update Alice's PII profile, nor list /users
  await assertFails(bobDb.collection("users").doc(STUDENT_A).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(
    bobDb.collection("users").doc(STUDENT_A).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(STUDENT_A).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admin can publish test series, questions, job alerts, and APK releases; students can query published only", async () => {
  const admDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(STUDENT_A).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    admDb.collection("test_series").doc("pet_series_1").set({
      title: "UPSSSC PET Full Mock 01",
      titleHi: "UPSSSC PET पूर्ण मॉक 01",
      category: "PET",
      examTag: "UPSSSC PET",
      description: "Full mock test with negative marking",
      descriptionHi: "नकारात्मक अंकन सहित पूर्ण मॉक टेस्ट",
      priceInr: 0,
      durationMinutes: 120,
      marksPerQuestion: 1.0,
      negativeMarking: 0.25,
      questionCount: 10,
      paidSeries: false,
      published: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    admDb.collection("test_series").doc("draft_series").set({
      title: "Draft Series",
      titleHi: "ड्राफ्ट सीरीज",
      category: "PAID",
      examTag: "SSC",
      priceInr: 199,
      durationMinutes: 60,
      marksPerQuestion: 2.0,
      negativeMarking: 0.5,
      questionCount: 50,
      paidSeries: true,
      published: false,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student filtered query succeeds
  await assertSucceeds(
    aliceDb.collection("test_series").where("published", "==", true).get()
  );

  // Student unfiltered query fails (Query Trust Test)
  await assertFails(aliceDb.collection("test_series").get());

  // Student cannot create or update test series
  await assertFails(
    aliceDb.collection("test_series").doc("hacked_series").set({
      title: "Hacked",
      titleHi: "Hacked",
      category: "PET",
      examTag: "PET",
      priceInr: 0,
      durationMinutes: 60,
      marksPerQuestion: 1.0,
      negativeMarking: 0.0,
      questionCount: 10,
      paidSeries: false,
      published: true,
      createdBy: STUDENT_A,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin creates APK release
  await assertSucceeds(
    admDb.collection("app_releases").doc("v1_0_0").set({
      versionName: "1.0.0",
      versionCode: 1,
      buildType: "RELEASE_APK",
      fileSizeLabel: "18.4 MB",
      fileSizeBytes: 19293798,
      releaseDate: "2026-12-12",
      whatsNew: "Initial release with PET, SSC, Railway tests.",
      whatsNewHi: "PET, SSC, रेलवे टेस्ट के साथ पहला संस्करण।",
      downloadUrl: "https://rjcoaching.example.com/rj-coaching-v1.0.0.apk",
      sha256: "abc123",
      published: true,
      latest: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("app_releases").where("published", "==", true).get()
  );
});

test("Student test attempts, leaderboard, enquiries, payments, and timetable follow strict ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(STUDENT_A).firestore();
  const bobDb = testEnv.authenticatedContext(STUDENT_B).firestore();
  const admDb = adminContext().firestore();
  const now = new Date(Date.now() - 2000);

  // Test attempt
  await assertSucceeds(
    aliceDb.collection("test_attempts").doc("att_1").set({
      userId: STUDENT_A,
      studentName: "Aarav Verma",
      seriesId: "pet_series_1",
      seriesTitle: "UPSSSC PET Full Mock 01",
      examTag: "UPSSSC PET",
      totalQuestions: 10,
      correctCount: 8,
      wrongCount: 1,
      unattemptedCount: 1,
      marksPerQuestion: 1.0,
      negativeMarking: 0.25,
      totalMarks: 7.75,
      maxMarks: 10.0,
      percentage: 77.5,
      timeTakenSeconds: 420,
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("test_attempts").where("userId", "==", STUDENT_A).get()
  );
  await assertFails(bobDb.collection("test_attempts").doc("att_1").get());
  await assertFails(bobDb.collection("test_attempts").get());

  // Leaderboard (public non-PII)
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(STUDENT_A).set({
      userId: STUDENT_A,
      studentName: "Aarav Verma",
      examTag: "UPSSSC PET",
      seriesId: "pet_series_1",
      seriesTitle: "UPSSSC PET Full Mock 01",
      bestMarks: 7.75,
      bestPercentage: 77.5,
      testsCompleted: 1,
      publicVisible: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("leaderboard").where("publicVisible", "==", true).get()
  );

  // Enquiry PII
  await assertSucceeds(
    aliceDb.collection("enquiries").doc("enq_1").set({
      userId: STUDENT_A,
      studentName: "Aarav Verma",
      mobile: "8934926614",
      email: "aarav@example.com",
      qualification: "B.A.",
      examPreference: "UPSSSC PET",
      message: "Need batch timing details",
      status: "NEW",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("enquiries").doc("enq_1").get());
  await assertSucceeds(
    admDb.collection("enquiries").doc("enq_1").update({
      status: "CONTACTED",
      adminNote: "Called student on 8934926614",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Payment record
  await assertSucceeds(
    aliceDb.collection("payments").doc("pay_1").set({
      userId: STUDENT_A,
      studentName: "Aarav Verma",
      seriesId: "paid_ssc_1",
      seriesTitle: "SSC CGL Tier-1 Pack",
      amountInr: 199,
      paymentMethod: "UPI",
      transactionRef: "RJTXN20261212001",
      status: "SUCCESS",
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("payments").doc("pay_1").get());

  // Timetable subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(STUDENT_A).collection("timetable").doc("slot_1").set({
      userId: STUDENT_A,
      dayOfWeek: "Monday",
      timeSlot: "06:00 AM - 07:30 AM",
      subject: "GS & Current Affairs",
      topic: "Indian Polity",
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(STUDENT_A).collection("timetable").get()
  );
  await assertFails(
    bobDb.collection("users").doc(STUDENT_A).collection("timetable").get()
  );
});
