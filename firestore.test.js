const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_moz_123";
const BOB_UID = "bob_moz_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, timestamp = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    displayName: "Nelson",
    moneyMzn: 2500,
    reputation: 0,
    activeProvinceId: "maputo",
    activeVehicleId: "chapa_100",
    ownedVehicles: ["chapa_100"],
    ownedBusinesses: [],
    completedMissionIds: [],
    unlockedProvinces: ["maputo"],
    missionsCompletedCount: 0,
    totalEarningsMzn: 0,
    createdAt: timestamp,
    updatedAt: timestamp,
  };
}

function validMissionLogPayload(uid, timestamp = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    missionId: "maputo_01",
    missionTitle: "Regresso à Baixa",
    provinceId: "maputo",
    rewardMzn: 1500,
    reputationGained: 25,
    createdAt: timestamp,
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

test("Unauthenticated user: cannot read or write profiles or missionLogs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("missionLogs").get()
  );
});

test("Authenticated owner: valid Kotlin profile create & partial update succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      moneyMzn: 4000,
      reputation: 25,
      completedMissionIds: ["maputo_01"],
      missionsCompletedCount: 1,
      totalEarningsMzn: 1500,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: rejects ghost fields, negative money, invalid province, and createdAt mutation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Ghost field 'id' or 'isAdmin'
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfilePayload(ALICE_UID, created),
      id: ALICE_UID,
    })
  );

  // Negative money
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfilePayload(ALICE_UID, created),
      moneyMzn: -500,
    })
  );

  // Invalid province ID
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfilePayload(ALICE_UID, created),
      activeProvinceId: "lisboa",
    })
  );

  // Future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      validProfilePayload(ALICE_UID, new Date(Date.now() + 60000))
    )
  );

  // Create valid, then attempt immutable createdAt update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation: Alice cannot read or write Bob's profile or missionLogs", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    await adminDb.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID));
    await adminDb
      .collection("users")
      .doc(BOB_UID)
      .collection("missionLogs")
      .doc("log_1")
      .set(validMissionLogPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      moneyMzn: 999999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("missionLogs").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("missionLogs")
      .doc("log_2")
      .set(validMissionLogPayload(ALICE_UID))
  );
});

test("MissionLogs subcollection: owner can list and create valid log, cannot update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Empty collection list succeeds (no existing() access in allow list)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("missionLogs").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("missionLogs")
      .doc("log_maputo_01")
      .set(validMissionLogPayload(ALICE_UID))
  );

  // Append-only: update must fail
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("missionLogs")
      .doc("log_maputo_01")
      .update({ rewardMzn: 999999 })
  );
});
