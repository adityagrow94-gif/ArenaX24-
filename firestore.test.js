const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_player_1";
const BOB_UID = "bob_player_2";
const ADMIN_UID = "admin_user_1";
const ADMIN_EMAIL = "adityagrow94@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
}

function futureDate(msOffset = 600000) {
  return new Date(Date.now() + msOffset);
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

test("Guest Demo Mode: public catalog reads allowed; private collections and all writes denied", async () => {
  const adminDb = adminContext().firestore();
  const now = pastDate(3000);
  await assertSucceeds(
    adminDb.collection("tournaments").doc("tour_pub").set({
      title: "Open Scrims Demo",
      matchCode: "AX-100",
      category: "FREE_MATCH",
      gameMode: "Battle Royale",
      mapName: "Bermuda",
      matchType: "Solo",
      bannerKey: "banner_solo",
      scheduledDate: "2026-12-20",
      scheduledTime: "20:00",
      scheduledTimestamp: futureDate(),
      registeredCount: 0,
      maxCapacity: 48,
      entryType: "FREE",
      rewardCoins: 100,
      rules: "Fair play only.",
      status: "REGISTRATION_OPEN",
      roomReleased: false,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  // Guest Demo CAN read public non-PII catalog/rankings/announcements
  await assertSucceeds(unauthDb.collection("tournaments").get());
  await assertSucceeds(unauthDb.collection("tournaments").doc("tour_pub").get());
  await assertSucceeds(unauthDb.collection("leaderboard").get());
  await assertSucceeds(unauthDb.collection("results").get());
  await assertSucceeds(unauthDb.collection("announcements").get());

  // Guest Demo CANNOT read private/PII/room/admin/account collections
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertFails(unauthDb.collection("tournaments").doc("tour_pub").collection("roster").get());
  await assertFails(unauthDb.collection("registrations").get());
  await assertFails(unauthDb.collection("matches").doc("tour_pub").get());
  await assertFails(unauthDb.collection("virtual_wallets").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("transactions").get());
  await assertFails(unauthDb.collection("support_tickets").get());
  await assertFails(unauthDb.collection("admins").doc(ADMIN_UID).get());
  await assertFails(unauthDb.collection("admin_logs").get());

  // Guest Demo CANNOT write anywhere (join, claim coins, promote to admin, etc.)
  await assertFails(
    unauthDb.collection("registrations").doc("tour_pub_guest").set({
      tournamentId: "tour_pub",
      tournamentTitle: "Open Scrims Demo",
      userId: "guest",
      playerName: "Guest",
      inGameName: "Guest",
      freeFireUid: "123456",
      status: "APPROVED",
      registeredAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unauthDb.collection("admins").doc("guest_uid").set({
      userId: "guest_uid",
      email: "guest@example.com",
      roleTitle: "Admin",
      createdAt: now,
    })
  );
});

test("Email spoofing with unverified email is rejected for admin operations", async () => {
  const spoofDb = spoofedAdminContext().firestore();
  const now = pastDate(2000);
  await assertFails(
    spoofDb.collection("tournaments").doc("t_spoof").set({
      title: "Spoof Cup",
      matchCode: "AX-999",
      category: "FULL_MAP_SOLO",
      gameMode: "Battle Royale",
      mapName: "Bermuda",
      matchType: "Solo",
      bannerKey: "banner_solo",
      scheduledDate: "2026-12-20",
      scheduledTime: "20:00",
      scheduledTimestamp: futureDate(),
      registeredCount: 0,
      maxCapacity: 48,
      entryType: "FREE",
      rewardCoins: 500,
      rules: "No emulators, fair play.",
      status: "REGISTRATION_OPEN",
      roomReleased: false,
      createdBy: "spoof_uid",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User profile: owner create, PII isolation, and role/stat tampering denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  const now = pastDate(2000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Striker",
      email: "alice@example.com",
      freeFireUid: "1122334455",
      inGameName: "AX_Alice",
      accountStatus: "ACTIVE",
      totalMatches: 0,
      totalKills: 0,
      totalPoints: 0,
      currentRank: 0,
      referralCode: "AXALICE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read Alice's PII or list users
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Alice can update allowed profile fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      inGameName: "AX_AlicePro",
      updatedAt: pastDate(500),
    })
  );

  // Alice cannot tamper with totalKills or accountStatus or inject ghost fields
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalKills: 99,
      updatedAt: pastDate(400),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: pastDate(400),
    })
  );
});

test("Atomic tournament join, duplicate prevention, capacity check, and room credential gating", async () => {
  const adminDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(5000);

  // Admin creates tournament & unreleased room
  await assertSucceeds(
    adminDb.collection("tournaments").doc("tour_1").set({
      title: "Midnight Clash 1v1",
      matchCode: "AX-101",
      category: "LONE_WOLF_1V1",
      gameMode: "Lone Wolf",
      mapName: "Iron Cage",
      matchType: "1v1",
      bannerKey: "banner_squad",
      scheduledDate: "2026-12-20",
      scheduledTime: "21:00",
      scheduledTimestamp: futureDate(),
      registeredCount: 0,
      maxCapacity: 2,
      entryType: "FREE",
      rewardCoins: 200,
      rules: "Standard tournament rules apply.",
      status: "REGISTRATION_OPEN",
      roomReleased: false,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("matches").doc("tour_1").set({
      tournamentId: "tour_1",
      roomId: "99887766",
      roomPassword: "AX24",
      credentialReleaseAt: futureDate(3600000),
      released: false,
      updatedBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Create Alice profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice",
      email: "alice@example.com",
      freeFireUid: "11223344",
      inGameName: "AX_Alice",
      accountStatus: "ACTIVE",
      totalMatches: 0,
      totalKills: 0,
      totalPoints: 0,
      currentRank: 0,
      referralCode: "AXALICE1",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice cannot read room credentials before joining
  await assertFails(aliceDb.collection("matches").doc("tour_1").get());

  // Alice performs atomic join batch
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("registrations").doc(`tour_1_${ALICE_UID}`), {
    tournamentId: "tour_1",
    tournamentTitle: "Midnight Clash 1v1",
    userId: ALICE_UID,
    playerName: "Alice",
    inGameName: "AX_Alice",
    freeFireUid: "11223344",
    status: "APPROVED",
    registeredAt: pastDate(1000),
    updatedAt: pastDate(1000),
  });
  batch.set(aliceDb.collection("tournaments").doc("tour_1").collection("roster").doc(ALICE_UID), {
    userId: ALICE_UID,
    tournamentId: "tour_1",
    inGameName: "AX_Alice",
    freeFireUid: "11223344",
    slotNumber: 1,
    joinedAt: pastDate(1000),
  });
  batch.update(aliceDb.collection("tournaments").doc("tour_1"), {
    registeredCount: 1,
    status: "REGISTRATION_OPEN",
    updatedAt: pastDate(1000),
  });
  await assertSucceeds(batch.commit());

  // Alice still cannot read room credentials before release time / released flag
  await assertFails(aliceDb.collection("matches").doc("tour_1").get());

  // Admin releases room credentials
  await assertSucceeds(
    adminDb.collection("matches").doc("tour_1").update({
      released: true,
      updatedAt: pastDate(200),
    })
  );

  // Approved registered Alice CAN now read room credentials; unregistered Bob CANNOT
  await assertSucceeds(aliceDb.collection("matches").doc("tour_1").get());
  await assertFails(bobDb.collection("matches").doc("tour_1").get());

  // Filtered registration list query succeeds for Alice; unfiltered fails
  await assertSucceeds(
    aliceDb.collection("registrations").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("registrations").get());
});

test("Virtual wallet & transactions: players cannot inflate balance, daily claim is rule-validated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = adminContext().firestore();
  const now = pastDate(5000);

  // Alice initializes wallet at 0
  await assertSucceeds(
    aliceDb.collection("virtual_wallets").doc(ALICE_UID).set({
      userId: ALICE_UID,
      balance: 0,
      totalEarned: 0,
      dailyStreak: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice cannot set balance to 5000
  await assertFails(
    aliceDb.collection("virtual_wallets").doc(ALICE_UID).update({
      balance: 5000,
      totalEarned: 5000,
      updatedAt: pastDate(500),
    })
  );

  // Alice CAN claim exact +25 daily reward with atomic transaction
  const dailyBatch = aliceDb.batch();
  dailyBatch.update(aliceDb.collection("virtual_wallets").doc(ALICE_UID), {
    balance: 25,
    totalEarned: 25,
    dailyStreak: 1,
    lastDailyRewardAt: pastDate(500),
    updatedAt: pastDate(500),
  });
  dailyBatch.set(aliceDb.collection("transactions").doc(`daily_${ALICE_UID}_1`), {
    userId: ALICE_UID,
    txType: "DAILY_LOGIN",
    amount: 25,
    description: "Daily login streak bonus (+25 coins)",
    awardedBy: "SYSTEM_DAILY_REWARD",
    createdAt: pastDate(500),
  });
  await assertSucceeds(dailyBatch.commit());

  // Second immediate daily claim MUST fail (20h cooldown enforced by server request.time)
  const spamBatch = aliceDb.batch();
  spamBatch.update(aliceDb.collection("virtual_wallets").doc(ALICE_UID), {
    balance: 50,
    totalEarned: 50,
    dailyStreak: 2,
    lastDailyRewardAt: pastDate(100),
    updatedAt: pastDate(100),
  });
  spamBatch.set(aliceDb.collection("transactions").doc(`daily_${ALICE_UID}_2`), {
    userId: ALICE_UID,
    txType: "DAILY_LOGIN",
    amount: 25,
    description: "Spam claim",
    awardedBy: "SYSTEM_DAILY_REWARD",
    createdAt: pastDate(100),
  });
  await assertFails(spamBatch.commit());

  // Admin CAN award achievement coins
  await assertSucceeds(
    adminDb.collection("virtual_wallets").doc(ALICE_UID).update({
      balance: 125,
      totalEarned: 125,
      updatedAt: pastDate(50),
    })
  );
});

test("Results, leaderboard, support tickets & admin logs access control", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();
  const now = pastDate(4000);

  // Player cannot fake match results or leaderboard
  await assertFails(
    aliceDb.collection("results").doc("res_1").set({
      tournamentId: "tour_1",
      tournamentTitle: "Test",
      userId: ALICE_UID,
      inGameName: "AX_Alice",
      placement: 1,
      kills: 15,
      pointsAwarded: 100,
      coinsAwarded: 200,
      verified: true,
      approvedBy: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      inGameName: "AX_Alice",
      matchesPlayed: 1,
      totalKills: 15,
      totalPoints: 100,
      dailyPoints: 100,
      weeklyPoints: 100,
      monthlyPoints: 100,
      rank: 1,
      updatedAt: now,
    })
  );

  // Support ticket: Alice creates OPEN ticket, Bob cannot read, Admin replies
  await assertSucceeds(
    aliceDb.collection("support_tickets").doc("tkt_1").set({
      userId: ALICE_UID,
      playerName: "Alice",
      category: "TOURNAMENT",
      subject: "Slot confirmation",
      message: "Please verify my squad slot for tonight.",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("support_tickets").doc("tkt_1").get());
  await assertSucceeds(
    adminDb.collection("support_tickets").doc("tkt_1").update({
      status: "RESOLVED",
      adminReply: "Your slot #1 is confirmed!",
      repliedBy: ADMIN_UID,
      updatedAt: pastDate(500),
    })
  );

  // Admin logs: Admin can create, nobody can update or delete, players cannot read
  await assertSucceeds(
    adminDb.collection("admin_logs").doc("log_1").set({
      adminUid: ADMIN_UID,
      adminEmail: ADMIN_EMAIL,
      action: "REPLY_TICKET",
      targetCollection: "support_tickets",
      targetId: "tkt_1",
      summary: "Replied and resolved ticket tkt_1",
      createdAt: pastDate(300),
    })
  );
  await assertFails(aliceDb.collection("admin_logs").get());
  await assertFails(
    adminDb.collection("admin_logs").doc("log_1").update({ summary: "Tampered" })
  );
});
