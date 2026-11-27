const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const SHAKILLA_UID = "shakilla_uid_123";
const OTHER_UID = "other_uid_456";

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

test("Unauthenticated user cannot read or write any user profile, friends, or droneChats", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(SHAKILLA_UID).get());
  await assertFails(unauthDb.collection("users").doc(SHAKILLA_UID).collection("friends").get());
  await assertFails(unauthDb.collection("users").doc(SHAKILLA_UID).collection("droneChats").get());
  await assertFails(
    unauthDb.collection("users").doc(SHAKILLA_UID).set({
      userId: SHAKILLA_UID,
      displayName: "Hacker",
      screenTheme: "TERANG",
      brioRgbIndex: 0,
      droneModeIndex: 0,
      loveCounter: 1,
      masteredSurahs: [1, 2],
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner can create and partially update UserProfile including screenTheme", async () => {
  const db = testEnv.authenticatedContext(SHAKILLA_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    db.collection("users").doc(SHAKILLA_UID).set({
      userId: SHAKILLA_UID,
      displayName: "Ketua Shakilla",
      email: "shakilla@example.com",
      bioNickname: "Ketua Shakilla Azzahra",
      bioSchool: "Kelas 2A MI Nurul Islam",
      bioHobbies: "Juminocore & Frutiger Aero",
      bioFavoriteColors: "Pink, Hijau, Biru",
      bioDevice: "Samsung A05s",
      bioFoodDrink: "Sushi & Matcha",
      bioMotto: "VALID 100%!",
      screenTheme: "FRUTIG_JUMINOCORE",
      brioRgbIndex: 0,
      droneModeIndex: 0,
      loveCounter: 38,
      masteredSurahs: [1, 2, 23, 24],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Partial update theme to GELAP
  await assertSucceeds(
    db.collection("users").doc(SHAKILLA_UID).update({
      screenTheme: "GELAP",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid screenTheme enum
  await assertFails(
    db.collection("users").doc(SHAKILLA_UID).update({
      screenTheme: "NEON_INVALID",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    db.collection("users").doc(SHAKILLA_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field shadow update
  await assertFails(
    db.collection("users").doc(SHAKILLA_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation: another user cannot read or write Shakilla's profile, friends, or chats", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    const ts = new Date(Date.now() - 5000);
    await adminDb.collection("users").doc(SHAKILLA_UID).set({
      userId: SHAKILLA_UID,
      displayName: "Ketua Shakilla",
      email: "private@example.com",
      screenTheme: "FRUTIG_JUMINOCORE",
      brioRgbIndex: 0,
      droneModeIndex: 0,
      loveCounter: 38,
      masteredSurahs: [1],
      createdAt: ts,
      updatedAt: ts,
    });
    await adminDb.collection("users").doc(SHAKILLA_UID).collection("friends").doc("friend_1").set({
      userId: SHAKILLA_UID,
      name: "Muna",
      emoji: "🍄",
      createdAt: ts,
      updatedAt: ts,
    });
    await adminDb.collection("users").doc(SHAKILLA_UID).collection("droneChats").doc("msg_1").set({
      userId: SHAKILLA_UID,
      sender: "user",
      text: "Halo Drone Tikar!",
      createdAt: ts,
    });
  });

  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  await assertFails(otherDb.collection("users").doc(SHAKILLA_UID).get());
  await assertFails(otherDb.collection("users").doc(SHAKILLA_UID).collection("friends").get());
  await assertFails(otherDb.collection("users").doc(SHAKILLA_UID).collection("droneChats").get());
  await assertFails(
    otherDb.collection("users").doc(SHAKILLA_UID).collection("friends").doc("hack").set({
      userId: OTHER_UID,
      name: "Hijack",
      emoji: "😈",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner can CRUD friends and create/list/delete droneChats", async () => {
  const db = testEnv.authenticatedContext(SHAKILLA_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  await assertSucceeds(
    db.collection("users").doc(SHAKILLA_UID).collection("friends").doc("f_muna").set({
      userId: SHAKILLA_UID,
      name: "Muna Bestie",
      emoji: "🍄",
      roleTag: "Tim Drone Tikar",
      note: "Ulang tahun 14 Des",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(SHAKILLA_UID).collection("friends").get()
  );

  await assertSucceeds(
    db.collection("users").doc(SHAKILLA_UID).collection("friends").doc("f_muna").update({
      note: "Bestie selamanya!",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    db.collection("users").doc(SHAKILLA_UID).collection("friends").doc("f_muna").delete()
  );

  await assertSucceeds(
    db.collection("users").doc(SHAKILLA_UID).collection("droneChats").doc("c_1").set({
      userId: SHAKILLA_UID,
      sender: "user",
      text: "Drone Tikar, ayo terbang!",
      droneMode: "4 Tikar Terbang",
      createdAt: ts,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(SHAKILLA_UID).collection("droneChats").orderBy("createdAt", "asc").get()
  );

  // Reject mutating existing chat message
  await assertFails(
    db.collection("users").doc(SHAKILLA_UID).collection("droneChats").doc("c_1").update({
      text: "Edited",
    })
  );
});
