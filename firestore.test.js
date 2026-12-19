const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_001";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const SELLER_UID = "seller_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowPast() {
  return new Date(Date.now() - 2000);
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

test("Unauthenticated users cannot read or write marketplace data", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("products").get());
  await assertFails(unauth.collection("categories").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("orders").get());
});

test("User profile isolation and anti-escalation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = nowPast();

  // Valid self-create as USER / NONE
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Yilmaz",
      email: "alice@example.com",
      roleLabel: "USER",
      sellerStatus: "NONE",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cannot read another user's profile (PII protection)
  await assertFails(bob.collection("users").doc(ALICE_UID).get());

  // Cannot self-escalate roleLabel to ADMIN
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      roleLabel: "ADMIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cannot inject extra id field
  await assertFails(
    bob.collection("users").doc(BOB_UID).set({
      id: BOB_UID,
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      roleLabel: "USER",
      sellerStatus: "NONE",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Verified admin email can manage categories, while unverified spoof fails", async () => {
  const spoofAdmin = testEnv.authenticatedContext(BOB_UID, {
    email: "hamsitava5361@gmail.com",
    email_verified: false,
  }).firestore();
  const realAdmin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "hamsitava5361@gmail.com",
    email_verified: true,
  }).firestore();
  const ts = nowPast();

  const catPayload = {
    name: "Elektronik",
    iconKey: "devices",
    sortOrder: 0,
    active: true,
    createdAt: ts,
    updatedAt: ts,
  };

  await assertFails(spoofAdmin.collection("categories").doc("elektronik").set(catPayload));
  await assertSucceeds(realAdmin.collection("categories").doc("elektronik").set(catPayload));
  await assertFails(
    testEnv.authenticatedContext(ALICE_UID).firestore().collection("categories").doc("elektronik").delete()
  );
});

test("Store application, approval gate, and product CRUD rules", async () => {
  const seller = testEnv.authenticatedContext(SELLER_UID).firestore();
  const admin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "hamsitava5361@gmail.com",
    email_verified: true,
  }).firestore();
  const ts = nowPast();

  // Admin can seed an APPROVED store with a seed ownerId
  await assertSucceeds(
    admin.collection("stores").doc("store_novatech").set({
      ownerId: "seed_seller_tech",
      name: "NovaTech TR",
      description: "Orijinal garantili kulaklık ve akıllı saat mağazası",
      category: "Elektronik",
      city: "İstanbul",
      rating: 4.9,
      followerCount: 18420,
      commissionRate: 10.0,
      status: "APPROVED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Seller cannot self-approve a store
  await assertFails(
    seller.collection("stores").doc("store_1").set({
      ownerId: SELLER_UID,
      name: "Nova Tech",
      description: "Teknoloji ve aksesuar magazasi",
      category: "Elektronik",
      city: "Istanbul",
      rating: 5.0,
      followerCount: 0,
      commissionRate: 12.0,
      status: "APPROVED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid PENDING application
  await assertSucceeds(
    seller.collection("stores").doc("store_1").set({
      ownerId: SELLER_UID,
      name: "Nova Tech",
      description: "Teknoloji ve aksesuar magazasi",
      category: "Elektronik",
      city: "Istanbul",
      rating: 5.0,
      followerCount: 0,
      commissionRate: 12.0,
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  const productPayload = {
    sellerId: SELLER_UID,
    storeId: "store_1",
    storeName: "Nova Tech",
    title: "Kablosuz Kulaklik Pro",
    description: "Aktif gurultu engelleme ozellikli kulaklik",
    categoryId: "elektronik",
    categoryName: "Elektronik",
    price: 2499.0,
    oldPrice: 3199.0,
    stock: 25,
    rating: 4.8,
    reviewCount: 12,
    imageKey: "img_banner_deals",
    shippingInfo: "Bugun Kargoda",
    freeShipping: true,
    bestSeller: true,
    newArrival: false,
    flashDeal: true,
    status: "ACTIVE",
    tags: ["kulaklik", "bluetooth"],
    createdAt: ts,
    updatedAt: ts,
  };

  // Pending store cannot create products
  await assertFails(seller.collection("products").doc("prod_1").set(productPayload));

  // Admin approves store
  await assertSucceeds(
    admin.collection("stores").doc("store_1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Approved seller can create & update product
  await assertSucceeds(seller.collection("products").doc("prod_1").set(productPayload));
  await assertSucceeds(
    seller.collection("products").doc("prod_1").update({
      price: 2299.0,
      stock: 20,
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Cart, favorites, addresses subcollection isolation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("cart").doc("prod_1").set({
      productId: "prod_1",
      title: "Kablosuz Kulaklik Pro",
      sellerId: SELLER_UID,
      storeName: "Nova Tech",
      unitPrice: 2499.0,
      oldPrice: 3199.0,
      quantity: 1,
      imageKey: "img_banner_deals",
      freeShipping: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("cart").doc("prod_1").delete());
});

test("Orders: buyer, seller, admin query alignment and status transitions", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const seller = testEnv.authenticatedContext(SELLER_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast();

  await assertSucceeds(
    alice.collection("orders").doc("order_1").set({
      userId: ALICE_UID,
      customerName: "Alice Yilmaz",
      sellerIds: [SELLER_UID],
      items: [{ productId: "prod_1", title: "Kulaklik", quantity: 1, unitPrice: 2499.0, sellerId: SELLER_UID }],
      subtotal: 2499.0,
      shippingFee: 0.0,
      discountAmount: 0.0,
      totalAmount: 2499.0,
      paymentMethod: "CARD_TEST",
      paymentRef: "TEST-12345",
      cardLast4: "4242",
      shippingAddressText: "Ataturk Mah. No:10 Kadikoy Istanbul",
      status: "PENDING",
      trackingCode: "EZY100200",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Scoped queries succeed
  await assertSucceeds(alice.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertSucceeds(seller.collection("orders").where("sellerIds", "array-contains", SELLER_UID).get());

  // Unfiltered query rejected for non-admin
  await assertFails(bob.collection("orders").get());
  await assertFails(bob.collection("orders").doc("order_1").get());

  // Seller updates order status
  await assertSucceeds(
    seller.collection("orders").doc("order_1").update({
      status: "SHIPPED",
      trackingCode: "EZY999888",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Buyer cannot jump a SHIPPED order back to PENDING
  await assertFails(
    alice.collection("orders").doc("order_1").update({
      status: "PENDING",
      updatedAt: new Date(Date.now() - 300),
    })
  );
});
