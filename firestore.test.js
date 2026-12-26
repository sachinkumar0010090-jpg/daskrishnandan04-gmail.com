const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_bursar";
const BOB_UID = "bob_other";
const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validStudent(ts) {
  return {
    rollId: "SX-2081-042",
    fullName: "Aarav Kumar Sah",
    gradeSection: "Grade 8-A",
    guardianName: "Ram Babu Sah",
    guardianPhone: "98440-12890",
    busRoute: "Badaharwa-05",
    attendancePercent: 96,
    termAverage: 88.4,
    tuitionFeeNpr: 2400,
    labFeeNpr: 350,
    busFeeNpr: 650,
    feeStatus: "Paid",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validBill(studentId, ts) {
  return {
    billNumber: "BILL-2081-042-MG",
    studentId,
    studentName: "Aarav Kumar Sah",
    rollId: "SX-2081-042",
    gradeSection: "Grade 8-A",
    billingMonth: "Mangsir BS 2081",
    tuitionFeeNpr: 2400,
    labFeeNpr: 350,
    busFeeNpr: 650,
    totalAmountNpr: 3400,
    paidAmountNpr: 0,
    status: "Pending",
    dueDateLabel: "Mangsir 30, 2081",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validPayment(studentId, ts) {
  return {
    receiptNumber: "RCP-2081-1042",
    studentId,
    studentName: "Aarav Kumar Sah",
    rollId: "SX-2081-042",
    gradeSection: "Grade 8-A",
    billingMonth: "Mangsir BS 2081",
    amountNpr: 3400,
    paymentMethod: "eSewa",
    referenceNote: "Cleared Mangsir fee",
    paidDateLabel: "Mangsir 12, 2081",
    createdAt: ts,
    updatedAt: ts,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/students`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/students`).doc("s1").set(validStudent(ts)));
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/bills`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/payments`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/settings`).doc("portal").get());
});

test("Owner can list empty collections and perform full student lifecycle", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 10000);
  const studentsRef = aliceDb.collection(`users/${ALICE_UID}/students`);

  await assertSucceeds(studentsRef.get());
  await assertSucceeds(studentsRef.doc("stu_042").set(validStudent(ts)));
  await assertSucceeds(
    studentsRef.doc("stu_042").update({
      feeStatus: "Overdue",
      attendancePercent: 92,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / @DocumentId id key
  await assertFails(
    studentsRef.doc("stu_ghost").set({ ...validStudent(ts), id: "stu_ghost" })
  );
  // Reject future timestamp
  await assertFails(
    studentsRef.doc("stu_future").set(validStudent(new Date(Date.now() + 60000)))
  );
  // Reject immutable createdAt change
  await assertFails(
    studentsRef.doc("stu_042").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject invalid feeStatus enum
  await assertFails(
    studentsRef.doc("stu_042").update({
      feeStatus: "Free",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(studentsRef.doc("stu_042").delete());
});

test("Cross-user isolation blocks reading or mutating another user's records", async () => {
  const ts = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection(`users/${BOB_UID}/students`).doc("bob_s1").set(validStudent(ts));
    await db.collection(`users/${BOB_UID}/bills`).doc("bob_b1").set(validBill("bob_s1", ts));
    await db.collection(`users/${BOB_UID}/payments`).doc("bob_p1").set(validPayment("bob_s1", ts));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection(`users/${BOB_UID}/students`).get());
  await assertFails(aliceDb.collection(`users/${BOB_UID}/students`).doc("bob_s1").get());
  await assertFails(aliceDb.collection(`users/${BOB_UID}/students`).doc("bob_s1").update({
    feeStatus: "Paid",
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(aliceDb.collection(`users/${BOB_UID}/bills`).doc("bob_b1").get());
  await assertFails(aliceDb.collection(`users/${BOB_UID}/payments`).doc("bob_p1").get());
});

test("Bills, Payments, and Settings enforce strict schema and immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 10000);
  const billsRef = aliceDb.collection(`users/${ALICE_UID}/bills`);
  const paymentsRef = aliceDb.collection(`users/${ALICE_UID}/payments`);
  const settingsRef = aliceDb.collection(`users/${ALICE_UID}/settings`);

  await assertSucceeds(billsRef.doc("bill_1").set(validBill("stu_042", ts)));
  await assertSucceeds(
    billsRef.doc("bill_1").update({
      paidAmountNpr: 3400,
      status: "Paid",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Cannot reassign bill to another student
  await assertFails(
    billsRef.doc("bill_1").update({
      studentId: "stu_999",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Payment with optional billId omitted works
  await assertSucceeds(paymentsRef.doc("pay_1").set(validPayment("stu_042", ts)));
  // Payment with valid billId works
  await assertSucceeds(
    paymentsRef.doc("pay_2").set({ ...validPayment("stu_042", ts), billId: "bill_1" })
  );
  // Zero amount payment rejected
  await assertFails(
    paymentsRef.doc("pay_zero").set({ ...validPayment("stu_042", ts), amountNpr: 0 })
  );
  // Invalid payment method rejected
  await assertFails(
    paymentsRef.doc("pay_bad").set({ ...validPayment("stu_042", ts), paymentMethod: "Crypto" })
  );

  // Settings create and update
  await assertSucceeds(
    settingsRef.doc("portal").set({
      activeRole: "admin",
      currentMonth: "Mangsir",
      sampleSeeded: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    settingsRef.doc("portal").update({
      activeRole: "teacher",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    settingsRef.doc("portal").update({
      activeRole: "superadmin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
