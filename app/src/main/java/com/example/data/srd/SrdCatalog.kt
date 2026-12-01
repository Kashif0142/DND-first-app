package com.example.data.srd

import com.example.data.model.Combatant

data class DndClassDef(
    val name: String,
    val hitDie: Int,
    val primaryAbility: String,
    val savingThrows: List<String>,
    val subclasses: List<String>,
    val fightingStyleLevel: Int? = null,
    val spellcastingAbility: String? = null,
    val wildShapeMaxBase: Int = 0,
    val resourceName: String = "Class Uses",
    val startingEquipment: List<String>,
    val baseFeatures: List<String>,
    val recommendedSkills: List<String>
)

data class FightingStyleDef(
    val name: String,
    val summary: String
)

data class RaceDef(
    val name: String,
    val speed: Int,
    val traits: List<String>,
    val abilityBonuses: String
)

data class SpellDef(
    val name: String,
    val level: Int, // 0 = Cantrip
    val school: String,
    val castingTime: String,
    val range: String,
    val duration: String,
    val components: String,
    val classes: List<String>,
    val tags: List<String>,
    val description: String,
    val ritual: Boolean = false,
    val concentration: Boolean = false
)

data class SoloQuestStarter(
    val title: String,
    val setting: String,
    val hook: String,
    val difficulty: String
)

data class MonsterPreset(
    val name: String,
    val cr: String,
    val maxHp: Int,
    val ac: Int,
    val initBonus: Int,
    val summary: String
)

object SrdCatalog {

    val skills: List<Pair<String, String>> = listOf(
        "Acrobatics" to "DEX",
        "Animal Handling" to "WIS",
        "Arcana" to "INT",
        "Athletics" to "STR",
        "Deception" to "CHA",
        "History" to "INT",
        "Insight" to "WIS",
        "Intimidation" to "CHA",
        "Investigation" to "INT",
        "Medicine" to "WIS",
        "Nature" to "INT",
        "Perception" to "WIS",
        "Performance" to "CHA",
        "Persuasion" to "CHA",
        "Religion" to "INT",
        "Sleight of Hand" to "DEX",
        "Stealth" to "DEX",
        "Survival" to "WIS"
    )

    val standardArray = listOf(15, 14, 13, 12, 10, 8)

    val alignments = listOf(
        "Lawful Good", "Neutral Good", "Chaotic Good",
        "Lawful Neutral", "True Neutral", "Chaotic Neutral",
        "Lawful Evil", "Neutral Evil", "Chaotic Evil"
    )

    val backgrounds = listOf(
        "Acolyte", "Criminal", "Folk Hero", "Guild Artisan",
        "Hermit", "Noble", "Outlander", "Sage", "Soldier", "Urchin"
    )

    val fightingStyles: List<FightingStyleDef> = listOf(
        FightingStyleDef("Archery", "+2 bonus to attack rolls you make with ranged weapons."),
        FightingStyleDef("Blind Fighting", "Blindsight out to 10 feet; perceive creatures without relying on sight."),
        FightingStyleDef("Defense", "+1 bonus to Armor Class while wearing armor."),
        FightingStyleDef("Dueling", "+2 bonus to damage rolls with a melee weapon wielded in one hand and no other weapon."),
        FightingStyleDef("Great Weapon Fighting", "Reroll 1s and 2s on damage dice for two-handed or versatile melee weapons."),
        FightingStyleDef("Interception", "Use reaction to reduce damage dealt to a nearby ally by 1d10 + proficiency bonus."),
        FightingStyleDef("Protection", "Use reaction with a shield to impose disadvantage on an attack against an adjacent ally."),
        FightingStyleDef("Thrown Weapon Fighting", "Draw thrown weapons as part of the attack and gain +2 to thrown damage rolls."),
        FightingStyleDef("Two-Weapon Fighting", "Add your ability modifier to the damage of your off-hand bonus attack."),
        FightingStyleDef("Unarmed Fighting", "Unarmed strikes deal 1d6 + STR (or 1d8 + STR with both hands free) bludgeoning damage.")
    )

    val races: List<RaceDef> = listOf(
        RaceDef("Human", 30, listOf("Versatile (+1 All Abilities)", "Bonus Language"), "+1 to All Scores"),
        RaceDef("Elf", 30, listOf("Darkvision 60 ft.", "Fey Ancestry", "Keen Senses", "Trance"), "+2 DEX"),
        RaceDef("Dwarf", 25, listOf("Darkvision 60 ft.", "Dwarven Resilience", "Stonecunning"), "+2 CON"),
        RaceDef("Halfling", 25, listOf("Lucky (reroll 1s)", "Brave", "Halfling Nimbleness"), "+2 DEX"),
        RaceDef("Dragonborn", 30, listOf("Draconic Ancestry", "Breath Weapon", "Damage Resistance"), "+2 STR, +1 CHA"),
        RaceDef("Gnome", 25, listOf("Darkvision 60 ft.", "Gnome Cunning"), "+2 INT"),
        RaceDef("Half-Elf", 30, listOf("Darkvision 60 ft.", "Fey Ancestry", "Skill Versatility"), "+2 CHA, +1 Two Others"),
        RaceDef("Half-Orc", 30, listOf("Darkvision 60 ft.", "Relentless Endurance", "Savage Attacks"), "+2 STR, +1 CON"),
        RaceDef("Tiefling", 30, listOf("Darkvision 60 ft.", "Hellish Resistance", "Infernal Legacy"), "+2 CHA, +1 INT")
    )

    val classes: List<DndClassDef> = listOf(
        DndClassDef(
            name = "Barbarian",
            hitDie = 12,
            primaryAbility = "STR",
            savingThrows = listOf("STR", "CON"),
            subclasses = listOf("Path of the Berserker", "Path of the Totem Warrior", "Path of the Zealot", "Path of the Storm Herald"),
            wildShapeMaxBase = 2,
            resourceName = "Rages",
            startingEquipment = listOf("Greataxe", "2 Handaxes", "Explorer's Pack", "4 Javelins"),
            baseFeatures = listOf("Rage", "Unarmored Defense", "Reckless Attack"),
            recommendedSkills = listOf("Athletics", "Intimidation", "Perception", "Survival")
        ),
        DndClassDef(
            name = "Bard",
            hitDie = 8,
            primaryAbility = "CHA",
            savingThrows = listOf("DEX", "CHA"),
            subclasses = listOf("College of Lore", "College of Valor", "College of Eloquence", "College of Glamour"),
            spellcastingAbility = "CHA",
            wildShapeMaxBase = 3,
            resourceName = "Bardic Inspiration",
            startingEquipment = listOf("Rapier", "Lute", "Leather Armor", "Dagger", "Diplomat's Pack"),
            baseFeatures = listOf("Bardic Inspiration", "Jack of All Trades", "Song of Rest"),
            recommendedSkills = listOf("Persuasion", "Performance", "Deception", "Insight")
        ),
        DndClassDef(
            name = "Cleric",
            hitDie = 8,
            primaryAbility = "WIS",
            savingThrows = listOf("WIS", "CHA"),
            subclasses = listOf("Life Domain", "Light Domain", "Tempest Domain", "Trickery Domain", "War Domain"),
            spellcastingAbility = "WIS",
            wildShapeMaxBase = 1,
            resourceName = "Channel Divinity",
            startingEquipment = listOf("Mace", "Scale Mail", "Shield", "Holy Symbol", "Priest's Pack"),
            baseFeatures = listOf("Spellcasting", "Channel Divinity", "Turn Undead"),
            recommendedSkills = listOf("Insight", "Medicine", "Religion", "Persuasion")
        ),
        DndClassDef(
            name = "Druid",
            hitDie = 8,
            primaryAbility = "WIS",
            savingThrows = listOf("INT", "WIS"),
            subclasses = listOf("Circle of the Moon", "Circle of the Land", "Circle of Stars", "Circle of Wildfire"),
            spellcastingAbility = "WIS",
            wildShapeMaxBase = 2,
            resourceName = "Wild Shapes",
            startingEquipment = listOf("Wooden Shield", "Quarterstaff", "Leather Armor", "Druidic Focus", "Explorer's Pack"),
            baseFeatures = listOf("Druidic", "Spellcasting", "Wild Shape"),
            recommendedSkills = listOf("Nature", "Perception", "Survival", "Animal Handling")
        ),
        DndClassDef(
            name = "Fighter",
            hitDie = 10,
            primaryAbility = "STR",
            savingThrows = listOf("STR", "CON"),
            subclasses = listOf("Battle Master", "Champion", "Eldritch Knight", "Echo Knight", "Samurai"),
            fightingStyleLevel = 1,
            wildShapeMaxBase = 1,
            resourceName = "Action Surge / Second Wind",
            startingEquipment = listOf("Chain Mail", "Longsword", "Shield", "Light Crossbow", "Dungeoneer's Pack"),
            baseFeatures = listOf("Fighting Style", "Second Wind", "Action Surge"),
            recommendedSkills = listOf("Athletics", "Perception", "Intimidation", "Survival")
        ),
        DndClassDef(
            name = "Monk",
            hitDie = 8,
            primaryAbility = "DEX",
            savingThrows = listOf("STR", "DEX"),
            subclasses = listOf("Way of the Drunken Master", "Way of the Open Hand", "Way of Shadow", "Way of Mercy", "Way of the Astral Self"),
            wildShapeMaxBase = 2,
            resourceName = "Ki Points",
            startingEquipment = listOf("Shortsword", "10 Darts", "Explorer's Pack"),
            baseFeatures = listOf("Unarmored Defense", "Martial Arts (1d6)", "Ki: Flurry of Blows", "Step of the Wind"),
            recommendedSkills = listOf("Acrobatics", "Stealth", "Insight", "Athletics")
        ),
        DndClassDef(
            name = "Paladin",
            hitDie = 10,
            primaryAbility = "STR",
            savingThrows = listOf("WIS", "CHA"),
            subclasses = listOf("Oath of Devotion", "Oath of Vengeance", "Oath of the Ancients", "Oath of Conquest"),
            fightingStyleLevel = 2,
            spellcastingAbility = "CHA",
            wildShapeMaxBase = 5,
            resourceName = "Lay on Hands Pool",
            startingEquipment = listOf("Chain Mail", "Longsword", "Shield", "5 Javelins", "Holy Symbol"),
            baseFeatures = listOf("Divine Sense", "Lay on Hands", "Fighting Style", "Divine Smite"),
            recommendedSkills = listOf("Athletics", "Persuasion", "Insight", "Religion")
        ),
        DndClassDef(
            name = "Ranger",
            hitDie = 10,
            primaryAbility = "DEX",
            savingThrows = listOf("STR", "DEX"),
            subclasses = listOf("Gloom Stalker", "Hunter", "Beast Master", "Fey Wanderer"),
            fightingStyleLevel = 2,
            spellcastingAbility = "WIS",
            wildShapeMaxBase = 1,
            resourceName = "Favored Foe Uses",
            startingEquipment = listOf("Scale Mail", "2 Shortswords", "Longbow", "20 Arrows", "Explorer's Pack"),
            baseFeatures = listOf("Favored Enemy", "Natural Explorer", "Fighting Style"),
            recommendedSkills = listOf("Perception", "Stealth", "Survival", "Nature")
        ),
        DndClassDef(
            name = "Rogue",
            hitDie = 8,
            primaryAbility = "DEX",
            savingThrows = listOf("DEX", "INT"),
            subclasses = listOf("Assassin", "Arcane Trickster", "Swashbuckler", "Soulknife", "Thief"),
            wildShapeMaxBase = 1,
            resourceName = "Uncanny Dodge / Luck",
            startingEquipment = listOf("Rapier", "Shortbow", "20 Arrows", "Leather Armor", "Thieves' Tools", "2 Daggers"),
            baseFeatures = listOf("Expertise", "Sneak Attack", "Thieves' Cant", "Cunning Action"),
            recommendedSkills = listOf("Stealth", "Sleight of Hand", "Perception", "Acrobatics")
        ),
        DndClassDef(
            name = "Sorcerer",
            hitDie = 6,
            primaryAbility = "CHA",
            savingThrows = listOf("CON", "CHA"),
            subclasses = listOf("Draconic Bloodline", "Wild Magic", "Aberrant Mind", "Clockwork Soul"),
            spellcastingAbility = "CHA",
            wildShapeMaxBase = 2,
            resourceName = "Sorcery Points",
            startingEquipment = listOf("Quarterstaff", "Arcane Focus", "2 Daggers", "Dungeoneer's Pack"),
            baseFeatures = listOf("Spellcasting", "Font of Magic", "Metamagic"),
            recommendedSkills = listOf("Arcana", "Persuasion", "Deception", "Intimidation")
        ),
        DndClassDef(
            name = "Warlock",
            hitDie = 8,
            primaryAbility = "CHA",
            savingThrows = listOf("WIS", "CHA"),
            subclasses = listOf("The Fiend", "The Hexblade", "The Great Old One", "The Archfey"),
            spellcastingAbility = "CHA",
            wildShapeMaxBase = 2,
            resourceName = "Pact Magic Slots",
            startingEquipment = listOf("Leather Armor", "Light Crossbow", "Arcane Focus", "2 Daggers", "Scholar's Pack"),
            baseFeatures = listOf("Otherworldly Patron", "Pact Magic", "Eldritch Invocations"),
            recommendedSkills = listOf("Arcana", "Deception", "Intimidation", "Investigation")
        ),
        DndClassDef(
            name = "Wizard",
            hitDie = 6,
            primaryAbility = "INT",
            savingThrows = listOf("INT", "WIS"),
            subclasses = listOf("School of Evocation", "School of Divination", "Bladesinging", "School of Illusion", "Order of Scribes"),
            spellcastingAbility = "INT",
            wildShapeMaxBase = 1,
            resourceName = "Arcane Recovery",
            startingEquipment = listOf("Quarterstaff", "Spellbook", "Arcane Focus", "Scholar's Pack"),
            baseFeatures = listOf("Spellcasting", "Arcane Recovery", "Ritual Casting"),
            recommendedSkills = listOf("Arcana", "Investigation", "History", "Insight")
        )
    )

    val allSpellTags = listOf(
        "damage", "healing", "control", "buff", "debuff", "utility",
        "aoe", "concentration", "ritual", "fire", "radiant", "stealth", "social", "defense"
    )

    val spells: List<SpellDef> = listOf(
        SpellDef("Fire Bolt", 0, "Evocation", "1 Action", "120 ft.", "Instantaneous", "V, S",
            listOf("Sorcerer", "Wizard"), listOf("damage", "fire"),
            "Hurl a mote of fire at a creature or object. Ranged spell attack dealing 1d10 fire damage (scales at 5th, 11th, 17th)."),
        SpellDef("Eldritch Blast", 0, "Evocation", "1 Action", "120 ft.", "Instantaneous", "V, S",
            listOf("Warlock"), listOf("damage"),
            "A beam of crackling force streaks toward a creature, dealing 1d10 force damage. Fires additional beams at higher levels."),
        SpellDef("Sacred Flame", 0, "Evocation", "1 Action", "60 ft.", "Instantaneous", "V, S",
            listOf("Cleric"), listOf("damage", "radiant"),
            "Flame-like radiance descends on a creature; DEX save or take 1d8 radiant damage, ignoring cover."),
        SpellDef("Guidance", 0, "Divination", "1 Action", "Touch", "Conc. 1 min", "V, S",
            listOf("Cleric", "Druid"), listOf("buff", "utility", "concentration"),
            "Touch one willing creature. Once before the spell ends, the target can roll a d4 and add it to one ability check.", concentration = true),
        SpellDef("Mage Hand", 0, "Conjuration", "1 Action", "30 ft.", "1 minute", "V, S",
            listOf("Bard", "Sorcerer", "Warlock", "Wizard"), listOf("utility", "stealth"),
            "A spectral floating hand appears to manipulate objects, open unlocked doors, or stow items up to 10 pounds."),
        SpellDef("Minor Illusion", 0, "Illusion", "1 Action", "30 ft.", "1 minute", "S, M",
            listOf("Bard", "Sorcerer", "Warlock", "Wizard"), listOf("utility", "stealth", "social"),
            "Create a sound or an image of an object within range that lasts for the duration."),
        SpellDef("Produce Flame", 0, "Conjuration", "1 Action", "Self", "10 minutes", "V, S",
            listOf("Druid"), listOf("damage", "fire", "utility"),
            "Flickering flame appears in your hand, shedding bright light 10 ft. or hurled for 1d8 fire damage."),
        SpellDef("Vicious Mockery", 0, "Enchantment", "1 Action", "60 ft.", "Instantaneous", "V",
            listOf("Bard"), listOf("damage", "debuff", "social"),
            "Unleash a string of insults laced with subtle enchantments. WIS save or 1d4 psychic damage and disadvantage on next attack."),
        SpellDef("Magic Missile", 1, "Evocation", "1 Action", "120 ft.", "Instantaneous", "V, S",
            listOf("Sorcerer", "Wizard"), listOf("damage"),
            "Create three glowing darts of magical force that automatically strike targets for 1d4+1 force damage each."),
        SpellDef("Shield", 1, "Abjuration", "1 Reaction", "Self", "1 round", "V, S",
            listOf("Sorcerer", "Wizard"), listOf("defense", "buff"),
            "An invisible barrier of magical force grants +5 AC until the start of your next turn and blocks Magic Missile."),
        SpellDef("Healing Word", 1, "Evocation", "1 Bonus Action", "60 ft.", "Instantaneous", "V",
            listOf("Bard", "Cleric", "Druid"), listOf("healing"),
            "A creature of your choice regains hit points equal to 1d4 + your spellcasting ability modifier."),
        SpellDef("Cure Wounds", 1, "Evocation", "1 Action", "Touch", "Instantaneous", "V, S",
            listOf("Bard", "Cleric", "Druid", "Paladin", "Ranger"), listOf("healing"),
            "A creature you touch regains hit points equal to 1d8 + your spellcasting ability modifier."),
        SpellDef("Bless", 1, "Enchantment", "1 Action", "30 ft.", "Conc. 1 min", "V, S, M",
            listOf("Cleric", "Paladin"), listOf("buff", "concentration"),
            "Bless up to three creatures. Whenever a target makes an attack roll or saving throw, add 1d4.", concentration = true),
        SpellDef("Guiding Bolt", 1, "Evocation", "1 Action", "120 ft.", "1 round", "V, S",
            listOf("Cleric"), listOf("damage", "radiant", "buff"),
            "Flash of light streaks toward a creature for 4d6 radiant damage, and the next attack roll against it has advantage."),
        SpellDef("Faerie Fire", 1, "Evocation", "1 Action", "60 ft.", "Conc. 1 min", "V",
            listOf("Bard", "Druid"), listOf("debuff", "aoe", "concentration"),
            "Objects and creatures in a 20-ft cube are outlined in light; attacks against them have advantage and invisibility fails.", concentration = true),
        SpellDef("Entangle", 1, "Conjuration", "1 Action", "90 ft.", "Conc. 1 min", "V, S",
            listOf("Druid", "Ranger"), listOf("control", "aoe", "concentration"),
            "Grasping weeds and vines sprout in a 20-ft square, turning it into difficult terrain and restraining creatures.", concentration = true),
        SpellDef("Hunter's Mark", 1, "Divination", "1 Bonus Action", "90 ft.", "Conc. 1 hr", "V",
            listOf("Ranger"), listOf("damage", "utility", "concentration"),
            "Mark a quarry for +1d6 weapon damage and advantage on Perception/Survival checks to find it.", concentration = true),
        SpellDef("Hex", 1, "Enchantment", "1 Bonus Action", "90 ft.", "Conc. 1 hr", "V, S, M",
            listOf("Warlock"), listOf("damage", "debuff", "concentration"),
            "Curse a creature to take an extra 1d6 necrotic damage on hits and have disadvantage on checks with one chosen ability.", concentration = true),
        SpellDef("Detect Magic", 1, "Divination", "1 Action", "Self", "Conc. 10 min", "V, S",
            listOf("Bard", "Cleric", "Druid", "Paladin", "Ranger", "Sorcerer", "Wizard"), listOf("utility", "ritual", "concentration"),
            "Sense the presence of magic within 30 feet and learn the school of any visible magic aura.", ritual = true, concentration = true),
        SpellDef("Find Familiar", 1, "Conjuration", "1 Hour", "10 ft.", "Instantaneous", "V, S, M",
            listOf("Wizard"), listOf("utility", "ritual", "stealth"),
            "Gain the service of a spirit taking an animal form (owl, raven, cat, etc.) that obeys your commands.", ritual = true),
        SpellDef("Misty Step", 2, "Conjuration", "1 Bonus Action", "Self", "Instantaneous", "V",
            listOf("Sorcerer", "Warlock", "Wizard"), listOf("utility", "defense"),
            "Briefly surrounded by silvery mist, you teleport up to 30 feet to an unoccupied space you can see."),
        SpellDef("Pass without Trace", 2, "Abjuration", "1 Action", "Self", "Conc. 1 hr", "V, S, M",
            listOf("Druid", "Ranger"), listOf("stealth", "buff", "concentration"),
            "A veil of shadows radiates from you; you and allies within 30 ft gain +10 to Dexterity (Stealth) checks.", concentration = true),
        SpellDef("Hold Person", 2, "Enchantment", "1 Action", "60 ft.", "Conc. 1 min", "V, S, M",
            listOf("Bard", "Cleric", "Druid", "Sorcerer", "Warlock", "Wizard"), listOf("control", "debuff", "concentration"),
            "Choose a humanoid within range; WIS save or become paralyzed for the duration.", concentration = true),
        SpellDef("Spiritual Weapon", 2, "Evocation", "1 Bonus Action", "60 ft.", "1 minute", "V, S",
            listOf("Cleric"), listOf("damage", "radiant"),
            "Create a floating spectral weapon that strikes for 1d8 + spellcasting modifier force damage as a bonus action."),
        SpellDef("Moonbeam", 2, "Evocation", "1 Action", "120 ft.", "Conc. 1 min", "V, S, M",
            listOf("Druid"), listOf("damage", "radiant", "aoe", "concentration"),
            "A silvery beam shines down in a 5-ft radius cylinder, dealing 2d10 radiant damage on a failed CON save.", concentration = true),
        SpellDef("Suggestion", 2, "Enchantment", "1 Action", "30 ft.", "Conc. 8 hr", "V, M",
            listOf("Bard", "Sorcerer", "Warlock", "Wizard"), listOf("social", "control", "concentration"),
            "Suggest a course of activity to a creature that can hear and understand you; WIS save or pursue it.", concentration = true),
        SpellDef("Fireball", 3, "Evocation", "1 Action", "150 ft.", "Instantaneous", "V, S, M",
            listOf("Sorcerer", "Wizard"), listOf("damage", "fire", "aoe"),
            "A bright streak flashes to a point and blossoms with a roar of flame: 8d6 fire damage in a 20-ft radius sphere."),
        SpellDef("Counterspell", 3, "Abjuration", "1 Reaction", "60 ft.", "Instantaneous", "S",
            listOf("Sorcerer", "Warlock", "Wizard"), listOf("control", "defense"),
            "Attempt to interrupt a creature in the process of casting a spell of 3rd level or lower automatically."),
        SpellDef("Spirit Guardians", 3, "Conjuration", "1 Action", "Self (15-ft)", "Conc. 10 min", "V, S, M",
            listOf("Cleric"), listOf("damage", "radiant", "aoe", "control", "concentration"),
            "Spirits flit around you in a 15-ft radius, halving enemy speed and dealing 3d8 radiant or necrotic damage.", concentration = true),
        SpellDef("Revivify", 3, "Necromancy", "1 Action", "Touch", "Instantaneous", "V, S, M",
            listOf("Cleric", "Paladin"), listOf("healing"),
            "Touch a creature that has died within the last minute; that creature returns to life with 1 hit point."),
        SpellDef("Haste", 3, "Transmutation", "1 Action", "30 ft.", "Conc. 1 min", "V, S, M",
            listOf("Sorcerer", "Wizard"), listOf("buff", "concentration"),
            "Target's speed is doubled, +2 AC, advantage on DEX saves, and an additional action each turn.", concentration = true),
        SpellDef("Polymorph", 4, "Transmutation", "1 Action", "60 ft.", "Conc. 1 hr", "V, S, M",
            listOf("Bard", "Druid", "Sorcerer", "Wizard"), listOf("control", "buff", "utility", "concentration"),
            "Transform a creature you can see into a new beast form with CR equal to or less than its level.", concentration = true),
        SpellDef("Greater Invisibility", 4, "Illusion", "1 Action", "Touch", "Conc. 1 min", "V, S",
            listOf("Bard", "Sorcerer", "Wizard"), listOf("stealth", "buff", "concentration"),
            "Target becomes invisible for the duration, even while attacking or casting spells.", concentration = true),
        SpellDef("Wall of Force", 5, "Evocation", "1 Action", "120 ft.", "Conc. 10 min", "V, S, M",
            listOf("Wizard"), listOf("control", "defense", "concentration"),
            "An invisible wall of force springs into existence, impervious to all physical damage and Dispel Magic.", concentration = true),
        SpellDef("Mass Cure Wounds", 5, "Evocation", "1 Action", "60 ft.", "Instantaneous", "V, S",
            listOf("Bard", "Cleric", "Druid"), listOf("healing", "aoe"),
            "Up to six creatures in a 30-ft sphere regain hit points equal to 3d8 + your spellcasting modifier.")
    )

    val soloQuestStarters = listOf(
        SoloQuestStarter(
            title = "The Sunken Vault of Oakhaven",
            setting = "Flooded dwarven ruins beneath a coastal tavern",
            hook = "The tavern cellar wall collapsed after last night's storm, revealing ancient bronze doors humming with blue runes.",
            difficulty = "Beginner Friendly (Lvl 1–3)"
        ),
        SoloQuestStarter(
            title = "The Crimson Masquerade",
            setting = "Candlelit noble manor in Highgate",
            hook = "A stolen signet ring must be recovered before midnight strikes, while a doppelganger walks among the masked guests.",
            difficulty = "Intrigue & Stealth (Lvl 3–5)"
        ),
        SoloQuestStarter(
            title = "Echoes of Ashen Keep",
            setting = "Shattered volcanic fortress on the Frostspire ridge",
            hook = "Smoke rises once more from an abandoned dragon-knight citadel, and the village bell has gone ominously silent.",
            difficulty = "Heroic Delve (Lvl 5–8)"
        )
    )

    val monsterPresets = listOf(
        MonsterPreset("Goblin Skirmisher", "CR 1/4", 7, 15, 2, "Nimble Escape, Scimitar +4 (1d6+2)"),
        MonsterPreset("Skeleton Archer", "CR 1/4", 13, 13, 2, "Shortbow +4 (1d6+2), Vulnerable Bludgeoning"),
        MonsterPreset("Dire Wolf", "CR 1", 37, 14, 2, "Pack Tactics, Bite +5 (2d6+3) + Prone"),
        MonsterPreset("Bugbear Brute", "CR 1", 27, 16, 2, "Surprise Attack +2d6, Morningstar +4 (2d8+2)"),
        MonsterPreset("Owlbear", "CR 3", 59, 13, 1, "Multiattack (Beak +7, Claws +7)"),
        MonsterPreset("Young Red Dragon", "CR 10", 178, 18, 0, "Fire Breath (16d6, DC 17 DEX), Multiattack")
    )

    fun toCombatant(preset: MonsterPreset, initRoll: Int): Combatant = Combatant(
        name = preset.name,
        initiative = initRoll + preset.initBonus,
        hp = preset.maxHp,
        maxHp = preset.maxHp,
        ac = preset.ac,
        playerControlled = false,
        condition = "None"
    )
}
