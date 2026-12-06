package zorkmon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ZorkdexData {

    // =========================================================================
    // MOVE CLASS & GENERATION 1-5 MOVE REGISTRY
    // =========================================================================

    public static class Move {
        private static final Map<String, Move> REGISTRY = new HashMap<>();

        private final String name;
        private final String type;
        private final String category;
        private final int power;
        private final int accuracy;
        private final String effect;
        private final int effectChance;

        public Move(String name, String type, String category, int power, int accuracy, String effect, int effectChance) {
            this.name = name;
            this.type = type;
            this.category = category;
            this.power = power;
            this.accuracy = accuracy;
            this.effect = effect;
            this.effectChance = effectChance;
        }

        public String getName() { return name; }
        public String getType() { return type; }
        public String getCategory() { return category; }
        public int getPower() { return power; }
        public int getAccuracy() { return accuracy; }
        public String getEffect() { return effect; }
        public int getEffectChance() { return effectChance; }

        public static void register(String name, String type, String category, int power, int accuracy, String effect, int effectChance) {
            REGISTRY.put(normalize(name), new Move(name, type, category, power, accuracy, effect, effectChance));
        }

        public static Move get(String name) {
            return REGISTRY.getOrDefault(normalize(name), REGISTRY.get("tackle"));
        }

        private static String normalize(String name) {
            return name.toLowerCase().replaceAll("[^a-z0-9]", "");
        }

        static {
            initGen1to5MovePool();
        }

        public static final Move TACKLE = get("Tackle");
        public static final Move VINE_WHIP = get("Vine Whip");
        public static final Move EMBER = get("Ember");
        public static final Move WATER_GUN = get("Water Gun");
        public static final Move BITE = get("Bite");
        public static final Move GUST = get("Gust");

        private static void initGen1to5MovePool() {
            String[][] moves = {
                {"Pound", "Normal", "Physical", "40", "100"}, {"Karate Chop", "Fighting", "Physical", "52", "100"},
                {"Double Slap", "Normal", "Physical", "15", "85"}, {"Comet Punch", "Normal", "Physical", "18", "85"},
                {"Mega Punch", "Normal", "Physical", "80", "85"}, {"Pay Day", "Normal", "Physical", "40", "100"},
                {"Fire Punch", "Fire", "Physical", "75", "100", "BURN", "10"}, {"Ice Punch", "Ice", "Physical", "75", "100", "FREEZE", "10"},
                {"Thunder Punch", "Electric", "Physical", "75", "100", "PARALYZE", "10"}, {"Scratch", "Normal", "Physical", "40", "100"},
                {"Vise Grip", "Normal", "Physical", "55", "100"}, {"Guillotine", "Normal", "Physical", "0", "30"},
                {"Razor Wind", "Normal", "Special", "80", "100"}, {"Swords Dance", "Normal", "Status", "0", "0"},
                {"Cut", "Normal", "Physical", "50", "95"}, {"Gust", "Flying", "Special", "40", "100"},
                {"Wing Attack", "Flying", "Physical", "60", "100"}, {"Whirlwind", "Normal", "Status", "0", "0"},
                {"Fly", "Flying", "Physical", "90", "95"}, {"Bind", "Normal", "Physical", "15", "85"},
                {"Slam", "Normal", "Physical", "80", "75"}, {"Vine Whip", "Grass", "Physical", "45", "100"},
                {"Stomp", "Normal", "Physical", "65", "100", "FLINCH", "30"}, {"Double Kick", "Fighting", "Physical", "30", "100"},
                {"Mega Kick", "Normal", "Physical", "120", "75"}, {"Jump Kick", "Fighting", "Physical", "100", "95"},
                {"Rolling Kick", "Fighting", "Physical", "60", "85", "FLINCH", "30"}, {"Sand Attack", "Ground", "Status", "0", "100"},
                {"Headbutt", "Normal", "Physical", "70", "100", "FLINCH", "30"}, {"Horn Attack", "Normal", "Physical", "65", "100"},
                {"Fury Attack", "Normal", "Physical", "15", "85"}, {"Horn Drill", "Normal", "Physical", "0", "30"},
                {"Tackle", "Normal", "Physical", "50", "100"}, {"Body Slam", "Normal", "Physical", "85", "100", "PARALYZE", "30"},
                {"Wrap", "Normal", "Physical", "15", "90"}, {"Take Down", "Normal", "Physical", "90", "85"},
                {"Thrash", "Normal", "Physical", "120", "100"}, {"Double-Edge", "Normal", "Physical", "120", "100"},
                {"Tail Whip", "Normal", "Status", "0", "100"}, {"Poison Sting", "Poison", "Physical", "15", "100", "POISON", "30"},
                {"Twineedle", "Bug", "Physical", "25", "100", "POISON", "20"}, {"Pin Missile", "Bug", "Physical", "25", "95"},
                {"Leer", "Normal", "Status", "0", "100"}, {"Bite", "Dark", "Physical", "60", "100", "FLINCH", "30"},
                {"Growl", "Normal", "Status", "0", "100"}, {"Roar", "Normal", "Status", "0", "0"},
                {"Sing", "Normal", "Status", "0", "55", "SLEEP", "100"}, {"Supersonic", "Normal", "Status", "0", "55", "CONFUSE", "100"},
                {"Sonic Boom", "Normal", "Special", "20", "90"}, {"Disable", "Normal", "Status", "0", "100"},
                {"Acid", "Poison", "Special", "40", "100"}, {"Ember", "Fire", "Special", "40", "100", "BURN", "10"},
                {"Flamethrower", "Fire", "Special", "90", "100", "BURN", "10"}, {"Mist", "Ice", "Status", "0", "0"},
                {"Water Gun", "Water", "Special", "40", "100"}, {"Hydro Pump", "Water", "Special", "110", "80"},
                {"Surf", "Water", "Special", "90", "100"}, {"Ice Beam", "Ice", "Special", "90", "100", "FREEZE", "10"},
                {"Blizzard", "Ice", "Special", "110", "70", "FREEZE", "10"}, {"Psybeam", "Psychic", "Special", "65", "100", "CONFUSE", "10"},
                {"Bubble Beam", "Water", "Special", "65", "100"}, {"Aurora Beam", "Ice", "Special", "65", "100"},
                {"Hyper Beam", "Normal", "Special", "150", "90"}, {"Peck", "Flying", "Physical", "35", "100"},
                {"Drill Peck", "Flying", "Physical", "80", "100"}, {"Submission", "Fighting", "Physical", "80", "80"},
                {"Low Kick", "Fighting", "Physical", "50", "100"}, {"Counter", "Fighting", "Physical", "0", "100"},
                {"Seismic Toss", "Fighting", "Physical", "0", "100"}, {"Strength", "Normal", "Physical", "80", "100"},
                {"Absorb", "Grass", "Special", "20", "100"}, {"Mega Drain", "Grass", "Special", "40", "100"},
                {"Leech Seed", "Grass", "Status", "0", "90"}, {"Growth", "Normal", "Status", "0", "0"},
                {"Razor Leaf", "Grass", "Physical", "55", "95"}, {"Solar Beam", "Grass", "Special", "120", "100"},
                {"Poison Powder", "Poison", "Status", "0", "75", "POISON", "100"}, {"Stun Spore", "Grass", "Status", "0", "75", "PARALYZE", "100"},
                {"Sleep Powder", "Grass", "Status", "0", "75", "SLEEP", "100"}, {"Petal Dance", "Grass", "Special", "120", "100"},
                {"String Shot", "Bug", "Status", "0", "95"}, {"Dragon Rage", "Dragon", "Special", "40", "100"},
                {"Fire Spin", "Fire", "Special", "35", "85"}, {"Thunder Shock", "Electric", "Special", "40", "100", "PARALYZE", "10"},
                {"Thunderbolt", "Electric", "Special", "90", "100", "PARALYZE", "10"}, {"Thunder Wave", "Electric", "Status", "0", "90", "PARALYZE", "100"},
                {"Thunder", "Electric", "Special", "110", "70", "PARALYZE", "30"}, {"Rock Throw", "Rock", "Physical", "50", "90"},
                {"Earthquake", "Ground", "Physical", "100", "100"}, {"Fissure", "Ground", "Physical", "0", "30"},
                {"Dig", "Ground", "Physical", "80", "100"}, {"Toxic", "Poison", "Status", "0", "90", "POISON", "100"},
                {"Confusion", "Psychic", "Special", "50", "100", "CONFUSE", "10"}, {"Psychic", "Psychic", "Special", "90", "100"},
                {"Hypnosis", "Psychic", "Status", "0", "60", "SLEEP", "100"}, {"Meditate", "Psychic", "Status", "0", "0"},
                {"Agility", "Psychic", "Status", "0", "0"}, {"Quick Attack", "Normal", "Physical", "40", "100"},
                {"Rage", "Normal", "Physical", "20", "100"}, {"Teleport", "Psychic", "Status", "0", "0"},
                {"Night Shade", "Ghost", "Special", "0", "100"}, {"Mimic", "Normal", "Status", "0", "0"},
                {"Screech", "Normal", "Status", "0", "85"}, {"Double Team", "Normal", "Status", "0", "0"},
                {"Recover", "Normal", "Status", "0", "0"}, {"Harden", "Normal", "Status", "0", "0"},
                {"Minimize", "Normal", "Status", "0", "0"}, {"Smokescreen", "Normal", "Status", "0", "100"},
                {"Confuse Ray", "Ghost", "Status", "0", "100", "CONFUSE", "100"}, {"Withdraw", "Water", "Status", "0", "0"},
                {"Defense Curl", "Normal", "Status", "0", "0"}, {"Barrier", "Psychic", "Status", "0", "0"},
                {"Light Screen", "Psychic", "Status", "0", "0"}, {"Haze", "Ice", "Status", "0", "0"},
                {"Reflect", "Psychic", "Status", "0", "0"}, {"Focus Energy", "Normal", "Status", "0", "0"},
                {"Bide", "Normal", "Physical", "0", "0"}, {"Metronome", "Normal", "Status", "0", "0"},
                {"Mirror Move", "Flying", "Status", "0", "0"}, {"Self-Destruct", "Normal", "Physical", "200", "100"},
                {"Egg Bomb", "Normal", "Physical", "100", "75"}, {"Lick", "Ghost", "Physical", "30", "100", "PARALYZE", "30"},
                {"Smog", "Poison", "Special", "30", "70", "POISON", "40"}, {"Sludge", "Poison", "Special", "65", "100", "POISON", "30"},
                {"Bone Club", "Ground", "Physical", "65", "85", "FLINCH", "10"}, {"Fire Blast", "Fire", "Special", "110", "85", "BURN", "10"},
                {"Waterfall", "Water", "Physical", "80", "100", "FLINCH", "20"}, {"Clamp", "Water", "Physical", "35", "85"},
                {"Swift", "Normal", "Special", "60", "100"}, {"Skull Bash", "Normal", "Physical", "130", "100"},
                {"Spike Cannon", "Normal", "Physical", "20", "100"}, {"Constrict", "Normal", "Physical", "10", "100"},
                {"Amnesia", "Psychic", "Status", "0", "0"}, {"Kinesis", "Psychic", "Status", "0", "80"},
                {"Soft-Boiled", "Normal", "Status", "0", "0"}, {"High Jump Kick", "Fighting", "Physical", "130", "90"},
                {"Glare", "Normal", "Status", "0", "100", "PARALYZE", "100"}, {"Dream Eater", "Psychic", "Special", "100", "100"},
                {"Poison Gas", "Poison", "Status", "0", "90", "POISON", "100"}, {"Barrage", "Normal", "Physical", "15", "85"},
                {"Leech Life", "Bug", "Physical", "80", "100"}, {"Lovely Kiss", "Normal", "Status", "0", "75", "SLEEP", "100"},
                {"Sky Attack", "Flying", "Physical", "140", "90", "FLINCH", "30"}, {"Transform", "Normal", "Status", "0", "0"},
                {"Bubble", "Water", "Special", "40", "100"}, {"Dizzy Punch", "Normal", "Physical", "70", "100", "CONFUSE", "20"},
                {"Spore", "Grass", "Status", "0", "100", "SLEEP", "100"}, {"Flash", "Normal", "Status", "0", "100"},
                {"Psywave", "Psychic", "Special", "0", "100"}, {"Splash", "Normal", "Status", "0", "0"},
                {"Acid Armor", "Poison", "Status", "0", "0"}, {"Crabhammer", "Water", "Physical", "100", "90"},
                {"Explosion", "Normal", "Physical", "250", "100"}, {"Fury Swipes", "Normal", "Physical", "18", "80"},
                {"Bonemerang", "Ground", "Physical", "50", "90"}, {"Rest", "Psychic", "Status", "0", "0"},
                {"Rock Slide", "Rock", "Physical", "75", "90", "FLINCH", "30"}, {"Hyper Fang", "Normal", "Physical", "80", "90", "FLINCH", "10"},
                {"Sharpen", "Normal", "Status", "0", "0"}, {"Conversion", "Normal", "Status", "0", "0"},
                {"Tri Attack", "Normal", "Special", "80", "100", "TRI_ATTACK", "20"}, {"Super Fang", "Normal", "Physical", "0", "90"},
                {"Slash", "Normal", "Physical", "70", "100"}, {"Substitute", "Normal", "Status", "0", "0"},
                {"Struggle", "Normal", "Physical", "50", "100"}, {"Aeroblast", "Flying", "Special", "100", "95"},
                {"Water Pulse", "Water", "Special", "60", "100", "CONFUSE", "20"}, {"Dark Pulse", "Dark", "Special", "80", "100", "FLINCH", "20"},
                {"Oblivion Wing", "Flying", "Special", "80", "100"}, {"Mystical Fire", "Fire", "Special", "75", "100"},
                {"Acid Spray", "Poison", "Special", "40", "100"}, {"Acrobatics", "Flying", "Physical", "55", "100"},
                {"Blue Flare", "Fire", "Special", "130", "85", "BURN", "20"}, {"Bolt Strike", "Electric", "Physical", "130", "85", "PARALYZE", "20"},
                {"Bulldoze", "Ground", "Physical", "60", "100"}, {"Dragon Tail", "Dragon", "Physical", "60", "90"},
                {"Drill Run", "Ground", "Physical", "80", "95"}, {"Fiery Dance", "Fire", "Special", "80", "100"},
                {"Foul Play", "Dark", "Physical", "95", "100"}, {"Freeze Shock", "Ice", "Physical", "140", "90", "PARALYZE", "30"},
                {"Fusion Bolt", "Electric", "Physical", "100", "100"}, {"Fusion Flare", "Fire", "Special", "100", "100"},
                {"Gear Grind", "Steel", "Physical", "50", "85"}, {"Glaciate", "Ice", "Special", "65", "95"},
                {"Head Charge", "Normal", "Physical", "120", "100"}, {"Hurricane", "Flying", "Special", "110", "70", "CONFUSE", "30"},
                {"Ice Burn", "Ice", "Special", "140", "90", "BURN", "30"}, {"Icicle Crash", "Ice", "Physical", "85", "90", "FLINCH", "30"},
                {"Night Daze", "Dark", "Special", "85", "95"}, {"Psyshock", "Psychic", "Special", "80", "100"},
                {"Psystrike", "Psychic", "Special", "100", "100"}, {"Relic Song", "Normal", "Special", "75", "100", "SLEEP", "10"},
                {"Sacred Sword", "Fighting", "Physical", "85", "100"}, {"Scald", "Water", "Special", "80", "100", "BURN", "30"},
                {"Secret Sword", "Fighting", "Special", "85", "100"}, {"Sludge Wave", "Poison", "Special", "95", "100", "POISON", "10"},
                {"Techno Blast", "Normal", "Special", "120", "100"}, {"Volt Switch", "Electric", "Special", "70", "100"},
                {"Wild Charge", "Electric", "Physical", "90", "100"}, {"Electroweb", "Electric", "Special", "55", "95"},
                {"Bug Bite", "Bug", "Physical", "60", "100"}, {"Poison Tail", "Poison", "Physical", "50", "100", "POISON", "10"}
            };

            for (String[] entry : moves) {
                String effect = entry.length >= 6 ? entry[5] : null;
                int chance = entry.length >= 7 ? Integer.parseInt(entry[6]) : 0;
                register(entry[0], entry[1], entry[2], Integer.parseInt(entry[3]), Integer.parseInt(entry[4]), effect, chance);
            }
        }
    }

    // =========================================================================
    // EVOLUTION REGISTRY
    // =========================================================================

    public static class Evolution {
        private static final Map<String, Evolution> EVOLUTIONS = new HashMap<>();

        private final String toSpecies;
        private final int minLevel;
        private final String newPrimaryType;
        private final String newSecondaryType;
        private final int hpBonus;
        private final int atkBonus;
        private final int defBonus;

        public Evolution(String toSpecies, int minLevel, String newPrimaryType, String newSecondaryType, int hpBonus, int atkBonus, int defBonus) {
            this.toSpecies = toSpecies;
            this.minLevel = minLevel;
            this.newPrimaryType = newPrimaryType;
            this.newSecondaryType = newSecondaryType;
            this.hpBonus = hpBonus;
            this.atkBonus = atkBonus;
            this.defBonus = defBonus;
        }

        public String getToSpecies() { return toSpecies; }
        public int getMinLevel() { return minLevel; }
        public String getNewPrimaryType() { return newPrimaryType; }
        public String getNewSecondaryType() { return newSecondaryType; }
        public int getHpBonus() { return hpBonus; }
        public int getAtkBonus() { return atkBonus; }
        public int getDefBonus() { return defBonus; }

        public static Evolution getForSpecies(String species) {
            return species == null ? null : EVOLUTIONS.get(species.toLowerCase());
        }

        private static void register(String from, String to, int minLevel, String type1, String type2, int hp, int atk, int def) {
            EVOLUTIONS.put(from.toLowerCase(), new Evolution(to, minLevel, type1, type2, hp, atk, def));
        }

        static {
            register("Snivy", "Servine", 17, "Grass", null, 15, 6, 6);
            register("Servine", "Serperior", 36, "Grass", null, 20, 8, 8);
            register("Tepig", "Pignite", 17, "Fire", "Fighting", 15, 7, 5);
            register("Pignite", "Emboar", 36, "Fire", "Fighting", 22, 10, 6);
            register("Oshawott", "Dewott", 17, "Water", null, 15, 6, 6);
            register("Dewott", "Samurott", 36, "Water", null, 20, 9, 7);

            register("Patrat", "Watchog", 20, "Normal", null, 15, 7, 6);
            register("Lillipup", "Herdier", 16, "Normal", null, 12, 6, 5);
            register("Herdier", "Stoutland", 32, "Normal", null, 18, 9, 8);
            register("Pidove", "Tranquill", 21, "Normal", "Flying", 12, 6, 5);
            register("Tranquill", "Unfezant", 32, "Normal", "Flying", 18, 9, 7);

            register("Sewaddle", "Swadloon", 20, "Bug", "Grass", 12, 5, 7);
            register("Swadloon", "Leavanny", 30, "Bug", "Grass", 18, 9, 7);
            register("Venipede", "Whirlipede", 22, "Bug", "Poison", 12, 5, 8);
            register("Whirlipede", "Scolipede", 30, "Bug", "Poison", 18, 9, 7);
            register("Joltik", "Galvantula", 36, "Bug", "Electric", 18, 8, 6);
        }
    }

    // =========================================================================
    // FULL ZORKDEX CLASS & ALL 156 GEN 5 UNOVA ENTRIES (#000 - #155)
    // =========================================================================

    public static class ZorkdexEntry {
        private static final List<ZorkdexEntry> FULL_DEX = new ArrayList<>();

        private final int id;
        private final String name;
        private final String primaryType;
        private final String secondaryType;

        public ZorkdexEntry(int id, String name, String primaryType, String secondaryType) {
            this.id = id;
            this.name = name;
            this.primaryType = primaryType;
            this.secondaryType = secondaryType;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getPrimaryType() { return primaryType; }
        public String getSecondaryType() { return secondaryType; }

        @Override
        public String toString() {
            String typeStr = secondaryType == null ? primaryType : primaryType + " / " + secondaryType;
            return String.format("#%03d - %-12s [%s]", id, name, typeStr);
        }

        public static List<ZorkdexEntry> getAllEntries() {
            return Collections.unmodifiableList(FULL_DEX);
        }

        static {
            initUnovaPokedex();
        }

        private static void initUnovaPokedex() {
            String[][] dex = {
                {"Victini", "Psychic", "Fire"}, {"Snivy", "Grass", null}, {"Servine", "Grass", null},
                {"Serperior", "Grass", null}, {"Tepig", "Fire", null}, {"Pignite", "Fire", "Fighting"},
                {"Emboar", "Fire", "Fighting"}, {"Oshawott", "Water", null}, {"Dewott", "Water", null},
                {"Samurott", "Water", null}, {"Patrat", "Normal", null}, {"Watchog", "Normal", null},
                {"Lillipup", "Normal", null}, {"Herdier", "Normal", null}, {"Stoutland", "Normal", null},
                {"Purrloin", "Dark", null}, {"Liepard", "Dark", null}, {"Pansage", "Grass", null},
                {"Simisage", "Grass", null}, {"Pansear", "Fire", null}, {"Simisear", "Fire", null},
                {"Panpour", "Water", null}, {"Simipour", "Water", null}, {"Munna", "Psychic", null},
                {"Musharna", "Psychic", null}, {"Pidove", "Normal", "Flying"}, {"Tranquill", "Normal", "Flying"},
                {"Unfezant", "Normal", "Flying"}, {"Blitzle", "Electric", null}, {"Zebstrika", "Electric", null},
                {"Roggenrola", "Rock", null}, {"Boldore", "Rock", null}, {"Gigalith", "Rock", null},
                {"Woobat", "Psychic", "Flying"}, {"Swoobat", "Psychic", "Flying"}, {"Drilbur", "Ground", null},
                {"Excadrill", "Ground", "Steel"}, {"Audino", "Normal", null}, {"Timburr", "Fighting", null},
                {"Gurdurr", "Fighting", null}, {"Conkeldurr", "Fighting", null}, {"Tympole", "Water", null},
                {"Palpitoad", "Water", "Ground"}, {"Seismitoad", "Water", "Ground"}, {"Throh", "Fighting", null},
                {"Sawk", "Fighting", null}, {"Sewaddle", "Bug", "Grass"}, {"Swadloon", "Bug", "Grass"},
                {"Leavanny", "Bug", "Grass"}, {"Venipede", "Bug", "Poison"}, {"Whirlipede", "Bug", "Poison"},
                {"Scolipede", "Bug", "Poison"}, {"Cottonee", "Grass", null}, {"Whimsicott", "Grass", null},
                {"Petilil", "Grass", null}, {"Lilligant", "Grass", null}, {"Basculin", "Water", null},
                {"Sandile", "Ground", "Dark"}, {"Krokorok", "Ground", "Dark"}, {"Krookodile", "Ground", "Dark"},
                {"Darumaka", "Fire", null}, {"Darmanitan", "Fire", null}, {"Maractus", "Grass", null},
                {"Dwebble", "Bug", "Rock"}, {"Crustle", "Bug", "Rock"}, {"Scraggy", "Dark", "Fighting"},
                {"Scrafty", "Dark", "Fighting"}, {"Sigilyph", "Psychic", "Flying"}, {"Yamask", "Ghost", null},
                {"Cofagrigus", "Ghost", null}, {"Tirtouga", "Water", "Rock"}, {"Carracosta", "Water", "Rock"},
                {"Archen", "Rock", "Flying"}, {"Archeops", "Rock", "Flying"}, {"Trubbish", "Poison", null},
                {"Garbodor", "Poison", null}, {"Zorua", "Dark", null}, {"Zoroark", "Dark", null},
                {"Minccino", "Normal", null}, {"Cinccino", "Normal", null}, {"Gothita", "Psychic", null},
                {"Gothorita", "Psychic", null}, {"Gothitelle", "Psychic", null}, {"Solosis", "Psychic", null},
                {"Duosion", "Psychic", null}, {"Reuniclus", "Psychic", null}, {"Ducklett", "Water", "Flying"},
                {"Swanna", "Water", "Flying"}, {"Vanillite", "Ice", null}, {"Vanillish", "Ice", null},
                {"Vanilluxe", "Ice", null}, {"Deerling", "Normal", "Grass"}, {"Sawsbuck", "Normal", "Grass"},
                {"Emolga", "Electric", "Flying"}, {"Karrablast", "Bug", null}, {"Escavalier", "Bug", "Steel"},
                {"Foongus", "Grass", "Poison"}, {"Amoonguss", "Grass", "Poison"}, {"Frillish", "Water", "Ghost"},
                {"Jellicent", "Water", "Ghost"}, {"Alomomola", "Water", null}, {"Joltik", "Bug", "Electric"},
                {"Galvantula", "Bug", "Electric"}, {"Ferroseed", "Grass", "Steel"}, {"Ferrothorn", "Grass", "Steel"},
                {"Klink", "Steel", null}, {"Klang", "Steel", null}, {"Klinklang", "Steel", null},
                {"Tynamo", "Electric", null}, {"Eelektrik", "Electric", null}, {"Eelektross", "Electric", null},
                {"Elgyem", "Psychic", null}, {"Beheeyem", "Psychic", null}, {"Litwick", "Ghost", "Fire"},
                {"Lampent", "Ghost", "Fire"}, {"Chandelure", "Ghost", "Fire"}, {"Axew", "Dragon", null},
                {"Fraxure", "Dragon", null}, {"Haxorus", "Dragon", null}, {"Cubchoo", "Ice", null},
                {"Beartic", "Ice", null}, {"Cryogonal", "Ice", null}, {"Shelmet", "Bug", null},
                {"Accelgor", "Bug", null}, {"Stunfisk", "Ground", "Electric"}, {"Mienfoo", "Fighting", null},
                {"Mienshao", "Fighting", null}, {"Druddigon", "Dragon", null}, {"Golett", "Ground", "Ghost"},
                {"Golurk", "Ground", "Ghost"}, {"Pawniard", "Dark", "Steel"}, {"Bisharp", "Dark", "Steel"},
                {"Bouffalant", "Normal", null}, {"Rufflet", "Normal", "Flying"}, {"Braviary", "Normal", "Flying"},
                {"Vullaby", "Dark", "Flying"}, {"Mandibuzz", "Dark", "Flying"}, {"Heatmor", "Fire", null},
                {"Durant", "Bug", "Steel"}, {"Deino", "Dark", "Dragon"}, {"Zweilous", "Dark", "Dragon"},
                {"Hydreigon", "Dark", "Dragon"}, {"Larvesta", "Bug", "Fire"}, {"Volcarona", "Bug", "Fire"},
                {"Cobalion", "Steel", "Fighting"}, {"Terrakion", "Rock", "Fighting"}, {"Virizion", "Grass", "Fighting"},
                {"Tornadus", "Flying", null}, {"Thundurus", "Electric", "Flying"}, {"Reshiram", "Dragon", "Fire"},
                {"Zekrom", "Dragon", "Electric"}, {"Landorus", "Ground", "Flying"}, {"Kyurem", "Dragon", "Ice"},
                {"Keldeo", "Water", "Fighting"}, {"Meloetta", "Normal", "Psychic"}, {"Genesect", "Bug", "Steel"}
            };

            for (int i = 0; i < dex.length; i++) {
                FULL_DEX.add(new ZorkdexEntry(i, dex[i][0], dex[i][1], dex[i][2]));
            }
        }
    }
}
