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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validCharacterPayload(uid) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    name: "Kaelen Stormwind",
    race: "Half-Elf",
    charClass: "Monk",
    subclass: "Way of the Drunken Master",
    level: 5,
    background: "Outlander",
    alignment: "Chaotic Good",
    fightingStyles: ["Unarmed Fighting"],
    strength: 12,
    dexterity: 18,
    constitution: 14,
    intelligence: 10,
    wisdom: 16,
    charisma: 12,
    maxHp: 42,
    currentHp: 42,
    tempHp: 0,
    armorClass: 17,
    speed: 40,
    proficiencyBonus: 3,
    inspired: true,
    deathSaveSuccesses: 0,
    deathSaveFailures: 0,
    skillProficiencies: ["Acrobatics", "Perception", "Stealth"],
    savingThrowProficiencies: ["Strength", "Dexterity"],
    cantrips: [],
    preparedSpells: [],
    spellSlotsMax: 0,
    spellSlotsUsed: 0,
    wildShapesMax: 5,
    wildShapesUsed: 1,
    goldPieces: 150,
    equipment: ["Quarterstaff", "Explorer's Pack"],
    features: ["Flurry of Blows", "Drunken Technique"],
    notes: "Seeking the Sunken Vault.",
    portraitFileName: "",
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot read or write characters, homebrew, campaigns, or encounters", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/characters`).get());
  await assertFails(
    unauthDb.collection(`users/${ALICE_UID}/characters`).doc("char_1").set(validCharacterPayload(ALICE_UID))
  );
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/homebrew`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/campaigns`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/encounters`).get());
});

test("Owner can create, update, and list characters; cross-user and ghost-field writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/characters`).doc("char_1").set(validCharacterPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/characters`).get()
  );

  // Partial update on HP & spells succeeds
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/characters`).doc("char_1").update({
      currentHp: 31,
      preparedSpells: ["Bless"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/characters`).doc("char_1").update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Ghost field / @DocumentId `id` key fails
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/characters`).doc("char_2").set({
      ...validCharacterPayload(ALICE_UID),
      id: "char_2",
    })
  );

  // Cross-user read & write fails
  await assertFails(bobDb.collection(`users/${ALICE_UID}/characters`).doc("char_1").get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/characters`).doc("char_1").update({ currentHp: 1 }));
});

test("Homebrew, campaigns with terminal state locking, and encounters enforce schema and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/homebrew`).doc("hb_1").set({
      userId: ALICE_UID,
      entryType: "ITEM",
      name: "Emberblade",
      category: "Longsword",
      rarityOrLevel: "Rare",
      attunementRequired: true,
      tags: ["fire", "martial"],
      summary: "Deals extra 1d6 fire damage.",
      mechanics: "While attuned, speak command word to ignite.",
      damageOrBonus: "+1, 1d6 Fire",
      artFileName: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/campaigns`).doc("camp_1").set({
      userId: ALICE_UID,
      title: "The Sunken Vault",
      mode: "SOLO",
      setting: "Forgotten Coast",
      characterId: "char_1",
      characterName: "Kaelen Stormwind",
      summary: "Exploring ruins",
      turnCount: 1,
      questStatus: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/campaigns/camp_1/messages`).doc("msg_1").set({
      userId: ALICE_UID,
      campaignId: "camp_1",
      sender: "DM",
      content: "Torchlight flickers against damp flagstones.",
      suggestedCheck: "Perception DC 12",
      rollSummary: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Complete campaign (terminal state)
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/campaigns`).doc("camp_1").update({
      questStatus: "COMPLETED",
      summary: "Vault conquered!",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Subsequent updates or messages to COMPLETED campaign fail
  await assertFails(
    aliceDb.collection(`users/${ALICE_UID}/campaigns/camp_1/messages`).doc("msg_2").set({
      userId: ALICE_UID,
      campaignId: "camp_1",
      sender: "PLAYER",
      content: "Look around",
      suggestedCheck: "",
      rollSummary: "",
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/encounters`).doc("enc_1").set({
      userId: ALICE_UID,
      name: "Goblin Ambush",
      round: 1,
      activeIndex: 0,
      combatants: [
        { name: "Goblin Boss", initiative: 16, hp: 21, maxHp: 21, ac: 17, playerControlled: false, condition: "None" }
      ],
      createdAt: now,
      updatedAt: now,
    })
  );
});
