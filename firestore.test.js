const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_kigali_01";
const BOB_UID = "bob_huye_02";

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

function buildValidAddress(uid, ts) {
  return {
    userId: uid,
    label: "Home",
    city: "Kigali",
    sector: "Kimironko",
    streetLandmark: "KG 11 Ave, near Kimironko Market Gate 2",
    phoneNumber: "+250788123456",
    deliveryNote: "Green gate beside pharmacy",
    primaryAddress: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function buildValidOrder(uid, ts) {
  return {
    userId: uid,
    orderNumber: "ISK-4821",
    storeId: "kgl_kimironko",
    storeName: "Kimironko Fresh Market",
    city: "Kigali",
    deliveryAddressText: "Kimironko, KG 11 Ave, Kigali",
    recipientPhone: "+250788123456",
    paymentMethod: "MTN_MOMO",
    deliveryMode: "GROUPED",
    status: "PLACED",
    subtotalRwf: 12500,
    deliveryFeeRwf: 700,
    deliveryDiscountRwf: 800,
    totalRwf: 13200,
    itemCount: 4,
    itemsSummary: ["2x Ripe Avocados (1kg) — 3,000 RWF", "2x Irish Potatoes (5kg) — 9,500 RWF"],
    riderName: "Jean-Paul Habimana",
    etaMinutes: 42,
    deliveryNote: "Call on arrival",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write addresses or orders", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection(`users/${ALICE_UID}/addresses`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/orders`).get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/addresses/addr_1`).set(buildValidAddress(ALICE_UID, ts)));
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/orders/ord_1`).set(buildValidOrder(ALICE_UID, ts)));
});

test("Authenticated owner: valid address create, list, partial update, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/addresses/addr_1`).set(buildValidAddress(ALICE_UID, created)));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/addresses`).get());

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/addresses/addr_1`).update({
      sector: "Kacyiru",
      primaryAddress: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  const withId = { ...buildValidAddress(ALICE_UID, created), id: "addr_2" };
  await assertFails(aliceDb.doc(`users/${ALICE_UID}/addresses/addr_2`).set(withId));

  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/addresses/addr_1`).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/addresses/addr_1`).delete());
});

test("Authenticated owner: order lifecycle, one-time post-delivery rating, and terminal lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Reject creating an order with ratingStars pre-filled
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/orders/ord_prerated`).set({
      ...buildValidOrder(ALICE_UID, created),
      ratingStars: 5,
    })
  );

  // Valid create with GROUPED delivery mode
  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/orders/ord_1`).set(buildValidOrder(ALICE_UID, created)));

  // Rating before DELIVERED must fail
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/orders/ord_1`).update({
      ratingStars: 5,
      reviewComment: "Too early",
      updatedAt: new Date(Date.now() - 4000),
    })
  );

  // Advance PLACED -> PACKING -> ON_THE_WAY -> DELIVERED
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/orders/ord_1`).update({
      status: "PACKING",
      etaMinutes: 22,
      updatedAt: new Date(Date.now() - 3000),
    })
  );
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/orders/ord_1`).update({
      status: "ON_THE_WAY",
      etaMinutes: 11,
      updatedAt: new Date(Date.now() - 2000),
    })
  );
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/orders/ord_1`).update({
      status: "DELIVERED",
      etaMinutes: 0,
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // One-time rating after DELIVERED succeeds
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/orders/ord_1`).update({
      ratingStars: 5,
      reviewComment: "Fresh Kinigi potatoes and quick rider!",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Second rating or status change after rating must fail
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/orders/ord_1`).update({
      ratingStars: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/orders/ord_1`).update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation: Alice cannot read or write Bob's addresses or orders", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.doc(`users/${BOB_UID}/addresses/bob_addr`).set(buildValidAddress(BOB_UID, created));
    await adminDb.doc(`users/${BOB_UID}/orders/bob_ord`).set(buildValidOrder(BOB_UID, created));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.doc(`users/${BOB_UID}/addresses/bob_addr`).get());
  await assertFails(aliceDb.doc(`users/${BOB_UID}/orders/bob_ord`).get());
  await assertFails(
    aliceDb.doc(`users/${BOB_UID}/orders/bob_ord`).update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
