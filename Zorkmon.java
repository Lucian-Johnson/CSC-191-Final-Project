package zorkmon;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import zorkmon.ZorkdexData.Evolution;
import zorkmon.ZorkdexData.Move;
import zorkmon.ZorkdexData.ZorkdexEntry;

public class Zorkmon {

    private static final int MAX_LEVEL = 99;

    // =========================================================================
    // ACTIVE ZORKMON CLASS
    // =========================================================================

    static class ZorkmonPet {
        String name;
        String primaryType;
        String secondaryType;
        int level;
        int hp;
        int maxHp;
        int attack;
        int defense;
        int exp;
        int expToNextLevel;
        int baseExpYield;
        int catchRate;
        List<Move> moves = new ArrayList<>();

        String status = "NONE";
        int sleepTurns = 0;
        boolean flinched = false;
        int confusionTurns = 0;

        ZorkmonPet(String name, String primaryType, String secondaryType, int level, int hp, int attack, int defense, int baseExpYield, int catchRate, Move initialMove) {
            this.name = name;
            this.primaryType = primaryType;
            this.secondaryType = secondaryType;
            this.level = Math.min(level, MAX_LEVEL);
            this.hp = hp;
            this.maxHp = hp;
            this.attack = attack;
            this.defense = defense;
            this.baseExpYield = baseExpYield;
            this.catchRate = catchRate;
            this.expToNextLevel = this.level >= MAX_LEVEL ? 0 : calculateExpForLevel(this.level + 1);

            this.moves.add(Move.TACKLE);
            if (initialMove != null && !initialMove.getName().equalsIgnoreCase("Tackle")) {
                this.moves.add(initialMove);
            }
        }

        boolean hasMove(String moveName) {
            return moves.stream().anyMatch(m -> m.getName().equalsIgnoreCase(moveName));
        }

        boolean isFainted() {
            return hp <= 0;
        }

        boolean hasType(String type) {
            return type != null && (type.equalsIgnoreCase(primaryType) || type.equalsIgnoreCase(secondaryType));
        }

        String getTypeDisplay() {
            return secondaryType == null ? primaryType : primaryType + "/" + secondaryType;
        }

        String getStatusTag() {
            return "NONE".equals(status) ? "" : " [" + status + "]";
        }

        void clearVolatileConditions() {
            flinched = false;
            confusionTurns = 0;
        }

        void cureStatus() {
            status = "NONE";
            sleepTurns = 0;
            clearVolatileConditions();
        }

        double getCatchStatusBonus() {
            if ("SLP".equals(status) || "FRZ".equals(status)) return 2.0;
            if ("PAR".equals(status) || "PSN".equals(status) || "BRN".equals(status)) return 1.5;
            return 1.0;
        }

        private static int calculateExpForLevel(int lvl) {
            return lvl * lvl * lvl;
        }

        public void gainExp(int gainedExp, Scanner scanner) {
            if (level >= MAX_LEVEL) {
                System.out.println(name + " is already at the maximum level (Lvl " + MAX_LEVEL + ")!");
                return;
            }
            exp += gainedExp;
            System.out.println(name + " gained " + gainedExp + " EXP! (" + exp + "/" + expToNextLevel + " EXP)");
            while (level < MAX_LEVEL && exp >= expToNextLevel) {
                levelUp(scanner);
            }
        }

        private void levelUp(Scanner scanner) {
            if (level >= MAX_LEVEL) return;

            level++;
            expToNextLevel = level >= MAX_LEVEL ? exp : calculateExpForLevel(level + 1);
            maxHp += 5;
            hp = maxHp;
            attack += 3;
            defense += 2;

            System.out.println("\n------------------------------------------------------------------");
            System.out.println(" LEVEL UP! " + name + " grew to Level " + level + "!");
            System.out.println(" Max HP: " + (maxHp - 5) + " -> " + maxHp + " (Fully Healed)");
            System.out.println(" Atk:    " + (attack - 3) + " -> " + attack);
            System.out.println(" Def:    " + (defense - 2) + " -> " + defense);
            System.out.println("------------------------------------------------------------------");

            checkAndLearnNewMove(scanner);
            checkAndEvolve(scanner);
        }

        private void checkAndEvolve(Scanner scanner) {
            Evolution evo = Evolution.getForSpecies(name);
            if (evo == null || level < evo.getMinLevel()) return;

            System.out.println("\n==================================================================");
            System.out.println(" What? " + name + " is evolving!");
            System.out.println("==================================================================");

            while (true) {
                System.out.println("Would you like to evolve " + name + " into " + evo.getToSpecies() + "?");
                System.out.println("[1] Yes, evolve " + name);
                System.out.println("[2] No, stop evolution");
                System.out.print("Select choice > ");

                String choice = scanner.nextLine().trim();
                if (choice.equals("1") || choice.equalsIgnoreCase("yes") || choice.equalsIgnoreCase("y")) {
                    evolve(evo, scanner);
                    break;
                } else if (choice.equals("2") || choice.equalsIgnoreCase("no") || choice.equalsIgnoreCase("n")) {
                    System.out.println("Huh? " + name + " stopped evolving!");
                    break;
                }
                System.out.println("Invalid choice! Please enter 1 (Yes) or 2 (No).");
            }
        }

        private void evolve(Evolution evo, Scanner scanner) {
            String oldName = name;
            String oldTypes = getTypeDisplay();
            int oldMaxHp = maxHp, oldAttack = attack, oldDefense = defense;

            name = evo.getToSpecies();
            primaryType = evo.getNewPrimaryType();
            secondaryType = evo.getNewSecondaryType();
            maxHp += evo.getHpBonus();
            hp = maxHp;
            attack += evo.getAtkBonus();
            defense += evo.getDefBonus();

            System.out.println("\n==================================================================");
            System.out.println(" CONGRATULATIONS! Your " + oldName + " evolved into " + name + "!");
            System.out.println(" Type:   " + oldTypes + " -> " + getTypeDisplay());
            System.out.println(" Max HP: " + oldMaxHp + " -> " + maxHp);
            System.out.println(" Atk:    " + oldAttack + " -> " + attack);
            System.out.println(" Def:    " + oldDefense + " -> " + defense);
            System.out.println("==================================================================");

            checkAndLearnNewMove(scanner);
        }

        private void checkAndLearnNewMove(Scanner scanner) {
            Move newMove = getMoveForLevel(name, level);
            if (newMove == null || hasMove(newMove.getName())) return;

            System.out.println("\n*** " + name + " wants to learn " + newMove.getName() + " (" + newMove.getType() + " Type, Power: " + newMove.getPower() + ", Acc: " + newMove.getAccuracy() + "%)! ***");

            if (moves.size() < 4) {
                moves.add(newMove);
                System.out.println(name + " learned " + newMove.getName() + "!");
                return;
            }

            System.out.println(name + " already knows 4 moves:");
            for (int i = 0; i < moves.size(); i++) {
                Move m = moves.get(i);
                System.out.println(" [" + (i + 1) + "] " + m.getName() + " (" + m.getType() + " | Power: " + m.getPower() + ")");
            }
            System.out.println("Should " + name + " forget a move to learn " + newMove.getName() + "?");
            System.out.println("[1] Yes, replace an existing move");
            System.out.println("[2] No, give up on learning " + newMove.getName());
            System.out.print("Select choice > ");

            String choice = scanner.nextLine().trim();
            if (choice.equals("1") || choice.equalsIgnoreCase("yes")) {
                System.out.print("Select move slot to replace (1-4, or 0 to cancel) > ");
                try {
                    int slot = Integer.parseInt(scanner.nextLine().trim());
                    if (slot >= 1 && slot <= moves.size()) {
                        Move forgotten = moves.set(slot - 1, newMove);
                        System.out.println("1, 2, and... Poof!");
                        System.out.println(name + " forgot " + forgotten.getName() + " and learned " + newMove.getName() + "!");
                        return;
                    }
                } catch (NumberFormatException ignored) {}
            }
            System.out.println(name + " did not learn " + newMove.getName() + ".");
        }

        private static Move getMoveForLevel(String species, int lvl) {
            switch (species) {
                case "Snivy", "Servine", "Serperior" -> {
                    if (lvl == 6) return Move.get("Vine Whip");
                    if (lvl == 8) return Move.get("Mega Drain");
                    if (lvl == 10) return Move.get("Slam");
                    if (lvl == 12) return Move.get("Razor Leaf");
                    if (lvl == 15) return Move.get("Petal Dance");
                    if (lvl == 22) return Move.get("Leech Seed");
                    if (lvl == 36) return Move.get("Solar Beam");
                }
                case "Tepig", "Pignite", "Emboar" -> {
                    if (lvl == 6) return Move.get("Ember");
                    if (lvl == 8) return Move.get("Defense Curl");
                    if (lvl == 10) return Move.get("Fire Spin");
                    if (lvl == 12) return Move.get("Take Down");
                    if (lvl == 15) return Move.get("Flamethrower");
                    if (lvl == 17) return Move.get("Karate Chop");
                    if (lvl == 24) return Move.get("Fire Punch");
                    if (lvl == 36) return Move.get("Fire Blast");
                }
                case "Oshawott", "Dewott", "Samurott" -> {
                    if (lvl == 6) return Move.get("Water Gun");
                    if (lvl == 8) return Move.get("Focus Energy");
                    if (lvl == 10) return Move.get("Bubble Beam");
                    if (lvl == 12) return Move.get("Surf");
                    if (lvl == 15) return Move.get("Waterfall");
                    if (lvl == 24) return Move.get("Scald");
                    if (lvl == 36) return Move.get("Hydro Pump");
                }
                case "Patrat", "Watchog" -> {
                    if (lvl == 5) return Move.get("Bite");
                    if (lvl == 8) return Move.get("Super Fang");
                    if (lvl == 11) return Move.get("Slam");
                    if (lvl == 14) return Move.get("Hyper Fang");
                }
                case "Lillipup", "Herdier", "Stoutland" -> {
                    if (lvl == 5) return Move.get("Bite");
                    if (lvl == 8) return Move.get("Take Down");
                    if (lvl == 11) return Move.get("Headbutt");
                    if (lvl == 14) return Move.get("Body Slam");
                    if (lvl == 24) return Move.get("Double-Edge");
                }
                case "Pidove", "Tranquill", "Unfezant" -> {
                    if (lvl == 5) return Move.get("Gust");
                    if (lvl == 8) return Move.get("Quick Attack");
                    if (lvl == 11) return Move.get("Wing Attack");
                    if (lvl == 14) return Move.get("Acrobatics");
                    if (lvl == 25) return Move.get("Fly");
                    if (lvl == 32) return Move.get("Hurricane");
                }
                case "Sewaddle", "Swadloon", "Leavanny" -> {
                    if (lvl == 5) return Move.get("Bug Bite");
                    if (lvl == 8) return Move.get("Razor Leaf");
                    if (lvl == 11) return Move.get("Pin Missile");
                    if (lvl == 14) return Move.get("Leech Life");
                    if (lvl == 24) return Move.get("Slash");
                    if (lvl == 30) return Move.get("Solar Beam");
                }
                case "Venipede", "Whirlipede", "Scolipede" -> {
                    if (lvl == 5) return Move.get("Poison Tail");
                    if (lvl == 8) return Move.get("Bug Bite");
                    if (lvl == 11) return Move.get("Sludge");
                    if (lvl == 14) return Move.get("Take Down");
                    if (lvl == 24) return Move.get("Sludge Wave");
                    if (lvl == 30) return Move.get("Double-Edge");
                }
                case "Joltik", "Galvantula" -> {
                    if (lvl == 6) return Move.get("Electroweb");
                    if (lvl == 9) return Move.get("Bug Bite");
                    if (lvl == 12) return Move.get("Thunder Wave");
                    if (lvl == 15) return Move.get("Thunderbolt");
                    if (lvl == 25) return Move.get("Volt Switch");
                    if (lvl == 36) return Move.get("Thunder");
                }
            }
            if (lvl == 7) return Move.get("Quick Attack");
            if (lvl == 9) return Move.get("Headbutt");
            if (lvl == 13) return Move.get("Body Slam");
            if (lvl == 16) return Move.get("Slash");
            return null;
        }
    }

    // =========================================================================
    // MAIN ENTRY POINT & ZORKDEX MENU
    // =========================================================================

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            Random random = new Random();
            while (true) {
                System.out.println("=========================================");
                System.out.println("      WELCOME TO ZORKMON: UNOVA          ");
                System.out.println("=========================================");
                System.out.println("1. Start Game\n2. Open Zorkdex\n3. Exit Program");
                System.out.print("Select an option > ");

                switch (scanner.nextLine().trim()) {
                    case "1" -> runGame(scanner, random);
                    case "2" -> openZorkdex(scanner);
                    case "3" -> {
                        System.out.println("Thanks for playing Zorkmon! Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice! Please enter 1, 2, or 3.\n");
                }
            }
        }
    }

    private static void openZorkdex(Scanner scanner) {
        while (true) {
            System.out.println("\n--- ZORKDEX ---");
            System.out.println("1. Display All Zorkdex Entries\n2. Search Zorkdex by Name\n3. Search Zorkdex by Number\n4. Filter Zorkdex by Type\n5. Return to Main Menu");
            System.out.print("Choose an option > ");

            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    System.out.println("\n--- All Zorkdex Entries (#000 - #155) ---");
                    ZorkdexEntry.getAllEntries().forEach(System.out::println);
                }
                case "2" -> {
                    System.out.print("Enter name to search in Zorkdex: ");
                    String query = scanner.nextLine().trim();
                    List<ZorkdexEntry> matches = ZorkdexEntry.getAllEntries().stream()
                            .filter(p -> p.getName().equalsIgnoreCase(query))
                            .toList();
                    if (matches.isEmpty()) System.out.println("No Zorkdex entry found matching: " + query);
                    else matches.forEach(System.out::println);
                }
                case "3" -> {
                    System.out.print("Enter Zorkdex number (000-155): ");
                    try {
                        int num = Integer.parseInt(scanner.nextLine().trim());
                        ZorkdexEntry.getAllEntries().stream()
                                .filter(p -> p.getId() == num)
                                .findFirst()
                                .ifPresentOrElse(System.out::println, () -> System.out.println("No Zorkdex entry with #" + String.format("%03d", num)));
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid number format!");
                    }
                }
                case "4" -> {
                    System.out.print("Enter type (e.g. Fire, Dragon, Bug): ");
                    String type = scanner.nextLine().trim();
                    List<ZorkdexEntry> matches = ZorkdexEntry.getAllEntries().stream()
                            .filter(p -> p.getPrimaryType().equalsIgnoreCase(type) || (p.getSecondaryType() != null && p.getSecondaryType().equalsIgnoreCase(type)))
                            .toList();
                    if (matches.isEmpty()) System.out.println("No Zorkdex entries found with type: " + type);
                    else {
                        System.out.printf("\n--- %s Type Zorkdex Entries (%d found) ---\n", type, matches.size());
                        matches.forEach(System.out::println);
                    }
                }
                case "5" -> {
                    System.out.println("Closing Zorkdex...\n");
                    return;
                }
                default -> System.out.println("Invalid choice! Please pick 1-5.");
            }
        }
    }

    // =========================================================================
    // GAME ENGINE & MAIN GAME LOOP
    // =========================================================================

    private static void runGame(Scanner scanner, Random random) {
        System.out.println("\n------------------------------------------------------------------");
        System.out.println("                 STARTING ZORKMON ADVENTURE                       ");
        System.out.println("------------------------------------------------------------------");
        System.out.println("Professor Juniper: \"Hello there! Welcome to the world of Zorkmon!\"");
        System.out.println("Professor Juniper: \"My name is Professor Juniper. People call me the Zorkmon Professor!\"");
        System.out.println("Professor Juniper: \"This world is inhabited by creatures known as Zorkmon, living alongside humans as friends and partners.\"");

        System.out.print("\nProfessor Juniper: \"First, tell me... what is your name?\" > ");
        String playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) playerName = "Hero";

        String playerGender;
        while (true) {
            System.out.println("\nProfessor Juniper: \"Are you a boy, a girl, or non-binary?\"");
            System.out.println("[1] Boy\n[2] Girl\n[3] Non-binary");
            System.out.print("Selection > ");
            String genderChoice = scanner.nextLine().trim();
            if (genderChoice.equals("1") || genderChoice.equalsIgnoreCase("boy")) { playerGender = "Boy"; break; }
            if (genderChoice.equals("2") || genderChoice.equalsIgnoreCase("girl")) { playerGender = "Girl"; break; }
            if (genderChoice.equals("3") || genderChoice.equalsIgnoreCase("non-binary") || genderChoice.equalsIgnoreCase("nonbinary")) { playerGender = "Non-binary"; break; }
            System.out.println("Invalid selection! Please choose 1, 2, or 3.");
        }

        System.out.print("\nProfessor Juniper: \"And what is the name of your rival?\" > ");
        String rivalName = scanner.nextLine().trim();
        if (rivalName.isEmpty()) rivalName = "Cheren";

        System.out.println("\nProfessor Juniper: \"Right! So your name is " + playerName + ", and your rival is " + rivalName + "!\"");
        System.out.println("Professor Juniper: \"Your very own Zorkmon legend is about to unfold!\"");

        ZorkmonPet starter = chooseStarter(scanner);
        List<ZorkmonPet> party = new ArrayList<>(List.of(starter));
        List<ZorkmonPet> storageBox = new ArrayList<>();

        List<ZorkmonPet> remainingStarters = new ArrayList<>();
        if (!starter.name.equals("Snivy")) remainingStarters.add(new ZorkmonPet("Snivy", "Grass", null, 5, 100, 20, 15, 62, 45, Move.VINE_WHIP));
        if (!starter.name.equals("Tepig")) remainingStarters.add(new ZorkmonPet("Tepig", "Fire", null, 5, 85, 22, 12, 62, 45, Move.EMBER));
        if (!starter.name.equals("Oshawott")) remainingStarters.add(new ZorkmonPet("Oshawott", "Water", null, 5, 110, 18, 14, 62, 45, Move.WATER_GUN));

        ZorkmonPet rivalStarter = remainingStarters.get(random.nextInt(remainingStarters.size()));

        ZorkmonPet[] route1Pool = {
            new ZorkmonPet("Patrat", "Normal", null, 4, 50, 13, 11, 51, 255, Move.TACKLE),
            new ZorkmonPet("Lillipup", "Normal", null, 4, 52, 15, 12, 55, 255, Move.BITE),
            new ZorkmonPet("Pidove", "Normal", "Flying", 4, 50, 14, 11, 53, 255, Move.GUST)
        };
        ZorkmonPet[] forestPool = {
            new ZorkmonPet("Sewaddle", "Bug", "Grass", 5, 58, 16, 14, 62, 255, Move.get("Bug Bite")),
            new ZorkmonPet("Venipede", "Bug", "Poison", 5, 63, 17, 13, 52, 255, Move.get("Poison Tail")),
            new ZorkmonPet("Joltik", "Bug", "Electric", 5, 42, 19, 10, 64, 190, Move.get("Electroweb"))
        };

        List<ZorkmonPet> rivalParty = List.of(
            rivalStarter,
            route1Pool[random.nextInt(route1Pool.length)],
            forestPool[random.nextInt(forestPool.length)]
        );

        String bugTrainerName = "Bug Catcher Wade";
        List<ZorkmonPet> bugTrainerParty = List.of(
            new ZorkmonPet("Sewaddle", "Bug", "Grass", 6, 62, 18, 15, 62, 255, Move.get("Bug Bite")),
            new ZorkmonPet("Venipede", "Bug", "Poison", 6, 66, 19, 14, 52, 255, Move.get("Poison Tail")),
            new ZorkmonPet("Joltik", "Bug", "Electric", 6, 48, 21, 12, 64, 190, Move.get("Electroweb"))
        );

        System.out.println("\nYou chose " + starter.name + "!");
        System.out.println(rivalName + " chose " + rivalStarter.name + "!");

        int[] zorkBalls = {10}, potions = {1}, rareCandies = {0}, money = {1000};

        System.out.println("\nProfessor Juniper: \"Before you head out on Route 1, take these! They will help you catch wild Zorkmon.\"");
        System.out.println(">>> Professor Juniper handed you 10 Zork Balls and $1000! <<<");
        System.out.println("Professor Juniper: \"Good luck, " + playerName + "! Go explore the Unova region!\"\n");

        String currentRoom = "Nuvema Town";
        boolean itemFound = false, regigigasFound = false, lugiaFound = false, yveltalFound = false, npcDefeated = false, bugTrainerDefeated = false;
        int activeIndex = 0;

        while (true) {
            ZorkmonPet activePet = party.get(activeIndex);

            System.out.println("\n------------------------------------------------------------------");
            System.out.println("[ Location: " + currentRoom + " ]");
            System.out.println("Actions: [1] Look  [2] Map  [3] Go North  [4] Go South  [5] Go East");
            System.out.println("         [6] Go West  [7] Search  [8] Check Party/Status  [9] Switch");
            System.out.println("         [10] Center  [11] Mart  [12] Challenge  [13] Main Menu");
            System.out.println("         [14] Items  [15] Hunt (Wild Encounter)");
            System.out.print("> ");
            String input = scanner.nextLine().trim().toLowerCase();

            boolean skipRandomEncounter = false;

            switch (input) {
                case "1", "look" -> {
                    describeRoom(currentRoom, itemFound, npcDefeated, bugTrainerDefeated, lugiaFound, yveltalFound, rivalName, bugTrainerName);
                    if (currentRoom.equals("Nuvema Town") && !lugiaFound) {
                        System.out.print("\nSpeak the name carried by the ocean chime > ");
                        if (scanner.nextLine().trim().equalsIgnoreCase("lugia")) {
                            lugiaFound = true;
                            ZorkmonPet lugia = new ZorkmonPet("Lugia", "Psychic", "Flying", 99, 550, 240, 290, 306, 3, Move.get("Fly"));
                            lugia.moves.clear();
                            lugia.moves.add(Move.get("Fly"));
                            lugia.moves.add(Move.get("Aeroblast"));
                            lugia.moves.add(Move.get("Water Pulse"));
                            lugia.moves.add(Move.get("Hyper Beam"));

                            System.out.println("\n✨ ======================================================= ✨");
                            System.out.println("   A tidal roar echoes across the sea! A Level 99 Lugia     ");
                            System.out.println("   descended from the storm clouds and joined your team!    ");
                            System.out.println("✨ ======================================================= ✨\n");
                            addCaughtZorkmon(party, storageBox, lugia, scanner);
                        } else {
                            System.out.println("The chimes fade into the sea breeze...");
                        }
                    } else if (currentRoom.equals("Pinwheel Forest") && !yveltalFound) {
                        System.out.print("\n> ");
                        if (scanner.nextLine().trim().equalsIgnoreCase("yveltal")) {
                            yveltalFound = true;
                            ZorkmonPet yveltal = new ZorkmonPet("Yveltal", "Dark", "Flying", 99, 580, 295, 235, 306, 3, Move.get("Oblivion Wing"));
                            yveltal.moves.clear();
                            yveltal.moves.add(Move.get("Oblivion Wing"));
                            yveltal.moves.add(Move.get("Dark Pulse"));
                            yveltal.moves.add(Move.get("Fly"));
                            yveltal.moves.add(Move.get("Mystical Fire"));

                            System.out.println("\n✨ ======================================================= ✨");
                            System.out.println("   Shadows swirl through the canopy! A Level 99 Yveltal    ");
                            System.out.println("   spread its crimson wings and joined your journey!        ");
                            System.out.println("✨ ======================================================= ✨\n");
                            addCaughtZorkmon(party, storageBox, yveltal, scanner);
                        } else {
                            System.out.println("The red and black flower wilts silently into the forest floor...");
                        }
                    } else if (currentRoom.equals("Relic Castle")) {
                        System.out.print("\nWhat is the greatest promise? > ");
                        if (scanner.nextLine().trim().equalsIgnoreCase("tomorrow")) {
                            rareCandies[0] += 999;
                            System.out.println("\n✨ ======================================================= ✨");
                            System.out.println("   Correct! You obtained 999 Rare Candies!                ");
                            System.out.println("✨ ======================================================= ✨\n");
                        } else {
                            System.out.println("Nothing happened...");
                        }
                    }
                }
                case "2", "map" -> displayMap(currentRoom);
                case "3", "go north", "north" -> {
                    switch (currentRoom) {
                        case "Nuvema Town" -> { currentRoom = "Route 1"; System.out.println("You walk north onto Route 1. Tall grass rustles nearby!"); }
                        case "Route 1" -> { currentRoom = "Accumula Town"; System.out.println("You head north into Accumula Town, a tranquil slope city."); }
                        case "Accumula Town" -> { currentRoom = "Relic Castle"; System.out.println("You hike north toward the windswept ruins of Relic Castle."); }
                        default -> System.out.println("Dense trees and rocks block your path north.");
                    }
                }
                case "4", "go south", "south" -> {
                    switch (currentRoom) {
                        case "Relic Castle" -> { currentRoom = "Accumula Town"; System.out.println("You walk back south to Accumula Town."); }
                        case "Accumula Town" -> { currentRoom = "Route 1"; System.out.println("You head south back onto Route 1."); }
                        case "Route 1" -> { currentRoom = "Nuvema Town"; System.out.println("You arrive back home in Nuvema Town."); }
                        default -> System.out.println("You look south, but ocean water stretches endlessly.");
                    }
                }
                case "5", "go east", "east" -> {
                    if (currentRoom.equals("Route 1")) {
                        currentRoom = "Pinwheel Forest";
                        System.out.println("You step east into the misty canopy of Pinwheel Forest.");
                    } else {
                        System.out.println("You cannot go east from here.");
                    }
                }
                case "6", "go west", "west" -> {
                    if (currentRoom.equals("Pinwheel Forest")) {
                        currentRoom = "Route 1";
                        System.out.println("You exit the forest and return to Route 1.");
                    } else {
                        System.out.println("You cannot go west from here.");
                    }
                }
                case "7", "search" -> {
                    if (currentRoom.equals("Route 1") || currentRoom.equals("Pinwheel Forest")) {
                        if (!itemFound) {
                            itemFound = true;
                            activePet.hp = Math.min(activePet.maxHp, activePet.hp + 30);
                            System.out.println("You search the tall grass and find an Oran Berry! " + activePet.name + " eats it and heals 30 HP.");
                        } else {
                            System.out.println("You search around, but find nothing else useful.");
                        }
                    } else if (currentRoom.equals("Relic Castle")) {
                        if (!regigigasFound) {
                            System.out.println("\nYou uncover an ancient stone tablet etched with strange dots and dashes:");
                            System.out.println(".-. . --. .. --. .. --. .- ...");
                            System.out.print("Speak the true name of the colossus > ");
                            if (scanner.nextLine().trim().equalsIgnoreCase("regigigas")) {
                                regigigasFound = true;
                                ZorkmonPet regigigas = new ZorkmonPet("Regigigas", "Normal", null, 99, 575, 302, 213, 250, 3, Move.get("Hyper Beam"));
                                System.out.println("\n✨ ======================================================= ✨");
                                System.out.println("   The earth trembles! A Level 99 Regigigas awakened and    ");
                                System.out.println("   chose to join your journey!                             ");
                                System.out.println("✨ ======================================================= ✨\n");
                                addCaughtZorkmon(party, storageBox, regigigas, scanner);
                            } else {
                                System.out.println("The stone tablet remains silent...");
                            }
                        } else {
                            System.out.println("The ancient stone tablet sits dormant now that Regigigas has awakened.");
                        }
                    } else {
                        System.out.println("Nothing of interest to search here.");
                    }
                }
                case "8", "check", "status" -> {
                    System.out.println("--- TRAINER STATUS ---");
                    System.out.println("Trainer: " + playerName + " | Gender: " + playerGender);
                    System.out.println("Money: $" + money[0]);
                    System.out.println("Active Partner: " + activePet.name + activePet.getStatusTag() + " (Lvl " + activePet.level + " " + activePet.getTypeDisplay() + " Type)");
                    System.out.println("HP: " + activePet.hp + "/" + activePet.maxHp + " | Atk: " + activePet.attack + " | Def: " + activePet.defense);
                    if (activePet.level >= MAX_LEVEL) {
                        System.out.println("EXP: " + activePet.exp + " (MAX LEVEL)");
                    } else {
                        System.out.println("EXP: " + activePet.exp + " / " + activePet.expToNextLevel + " (Need " + (activePet.expToNextLevel - activePet.exp) + " more for Lvl " + (activePet.level + 1) + ")");
                    }
                    System.out.println("Inventory: " + zorkBalls[0] + "x Zork Balls | " + potions[0] + "x Potions | " + rareCandies[0] + "x Rare Candies");

                    System.out.println("\n--- PARTY / ZORKMON STORAGE (" + party.size() + "/6) ---");
                    for (int i = 0; i < party.size(); i++) {
                        ZorkmonPet pet = party.get(i);
                        String activeTag = (i == activeIndex) ? " [ACTIVE]" : "";
                        String faintedTag = pet.isFainted() ? " (FAINTED)" : "";
                        System.out.println("[" + (i + 1) + "] " + pet.name + pet.getStatusTag() + " - Lvl " + pet.level + " " + pet.getTypeDisplay() + " | HP: " + pet.hp + "/" + pet.maxHp + activeTag + faintedTag);
                        System.out.print("    Moves: ");
                        for (int mIdx = 0; mIdx < pet.moves.size(); mIdx++) {
                            Move m = pet.moves.get(mIdx);
                            System.out.print(m.getName() + " (" + m.getType() + ")" + (mIdx < pet.moves.size() - 1 ? ", " : ""));
                        }
                        System.out.println();
                    }
                    System.out.println("Stored Zorkmon in PC Box: " + storageBox.size());
                }
                case "9", "switch" -> activeIndex = handleFieldSwitch(party, activeIndex, scanner);
                case "10", "center", "pokecenter", "zorkcenter" -> {
                    if (currentRoom.equals("Accumula Town") || currentRoom.equals("Nuvema Town")) {
                        visitZorkCenter(party, storageBox, scanner);
                    } else {
                        System.out.println("There is no ZorkCenter in " + currentRoom + ". Visit Nuvema Town or Accumula Town!");
                    }
                }
                case "11", "mart", "pokemart", "zorkmart" -> {
                    if (currentRoom.equals("Accumula Town")) {
                        visitZorkMart(money, zorkBalls, potions, scanner);
                    } else {
                        System.out.println("There is no ZorkMart in " + currentRoom + ". Visit Accumula Town!");
                    }
                }
                case "12", "challenge", "talk" -> {
                    skipRandomEncounter = true;
                    if (currentRoom.equals("Relic Castle")) {
                        if (!npcDefeated) {
                            String startDialogue = getRivalStartDialogue(rivalName, playerGender, playerName, rivalParty.get(0).name);
                            npcDefeated = startTrainerBattle(party, activeIndex, rivalParty, scanner, random, rivalName, startDialogue, 1500, money);
                        } else {
                            printRivalDefeatedDialogue(rivalName, playerGender, playerName);
                        }
                    } else if (currentRoom.equals("Pinwheel Forest")) {
                        if (!bugTrainerDefeated) {
                            String startDialogue = bugTrainerName + ": \"Hey! My Bug Zorkmon and I have been training in Pinwheel Forest all day! Let's battle! Go, " + bugTrainerParty.get(0).name + "!\"";
                            bugTrainerDefeated = startTrainerBattle(party, activeIndex, bugTrainerParty, scanner, random, bugTrainerName, startDialogue, 600, money);
                        } else {
                            System.out.println(bugTrainerName + ": \"Your Zorkmon are super strong! My Bug-types still have a lot to learn!\"");
                        }
                    } else {
                        System.out.println("There is no trainer here to challenge.");
                    }
                }
                case "13", "quit", "exit" -> {
                    System.out.println("Returning to Main Menu...\n");
                    return;
                }
                case "14", "items", "item", "inventory" -> {
                    skipRandomEncounter = true;
                    handleItemsMenu(party, potions, rareCandies, scanner);
                }
                case "15", "hunt", "encounter", "wild" -> {
                    skipRandomEncounter = true;
                    if (currentRoom.equals("Route 1") || currentRoom.equals("Pinwheel Forest")) {
                        System.out.println("You rustle through the tall grass looking for wild Zorkmon...");
                        triggerWildEncounter(currentRoom, party, storageBox, activeIndex, scanner, random, zorkBalls, money, true);
                    } else {
                        System.out.println("There are no wild Zorkmon to hunt in " + currentRoom + ". Head to Route 1 or Pinwheel Forest!");
                    }
                }
                default -> System.out.println("Unknown command! Enter a number (1-15) or standard command.");
            }

            if (!skipRandomEncounter) {
                triggerWildEncounter(currentRoom, party, storageBox, activeIndex, scanner, random, zorkBalls, money, false);
            }

            if (allFainted(party)) {
                handleBlackout(party, zorkBalls, money);
                currentRoom = "Nuvema Town";
                activeIndex = 0;
            }

            if (npcDefeated) {
                System.out.println("\n*** CONGRATULATIONS " + playerName.toUpperCase() + "! You defeated " + rivalName + " and conquered Unova! ***\n");
                return;
            }
        }
    }

    private static void handleBlackout(List<ZorkmonPet> party, int[] zorkBalls, int[] money) {
        System.out.println("\n==================================================================");
        System.out.println(" YOU ARE OUT OF USABLE ZORKMON! YOU BLACKED OUT! ");
        System.out.println(" All your progress and earnings were lost in the wild battle.");
        System.out.println(" You rushed back home to Nuvema Town to revive your team.");
        System.out.println("==================================================================\n");

        for (ZorkmonPet pet : party) {
            pet.hp = pet.maxHp;
            pet.cureStatus();
        }
        zorkBalls[0] = 10;
        money[0] = 1000;
    }

    // =========================================================================
    // TOWN FACILITIES (ZORKCENTER & ZORKMART)
    // =========================================================================

    private static void visitZorkCenter(List<ZorkmonPet> party, List<ZorkmonPet> storageBox, Scanner scanner) {
        while (true) {
            System.out.println("\n================ ZORKMON CENTER ================");
            System.out.println("Nurse Joy: \"Welcome to the Zorkmon Center! How can we help you?\"");
            System.out.println("[1] Heal Zorkmon");
            System.out.println("[2] Access Zorkmon Storage PC (" + storageBox.size() + " Stored)");
            System.out.println("[3] Exit ZorkCenter");
            System.out.print("Select an option > ");

            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    System.out.println("\nNurse Joy takes your party of " + party.size() + " Zorkmon...");
                    for (ZorkmonPet pet : party) { pet.hp = pet.maxHp; pet.cureStatus(); }
                    for (ZorkmonPet pet : storageBox) { pet.hp = pet.maxHp; pet.cureStatus(); }
                    System.out.println("Ding-ding-ding-ding-ding!");
                    System.out.println("Nurse Joy: \"Thank you for waiting! Your Zorkmon are fully rested and cured of all status conditions!\"");
                }
                case "2" -> handleStoragePC(party, storageBox, scanner);
                case "3" -> {
                    System.out.println("Nurse Joy: \"We hope to see you again!\"");
                    return;
                }
                default -> System.out.println("Invalid selection! Please enter 1, 2, or 3.");
            }
        }
    }

    private static void handleStoragePC(List<ZorkmonPet> party, List<ZorkmonPet> storageBox, Scanner scanner) {
        while (true) {
            System.out.println("\n--- ZORKMON STORAGE SYSTEM ---");
            System.out.println("Party: " + party.size() + "/6 | Storage Box: " + storageBox.size() + " Zorkmon");
            System.out.println("[1] Deposit Zorkmon to Storage\n[2] Withdraw Zorkmon from Storage\n[3] Swap Party Zorkmon with Stored Zorkmon\n[4] View Stored Zorkmon\n[5] Exit PC");
            System.out.print("Select PC option > ");

            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    if (party.size() <= 1) { System.out.println("You cannot deposit your last active Zorkmon!"); break; }
                    printPetList("SELECT ZORKMON TO DEPOSIT", party);
                    System.out.print("Select party slot to deposit (0 to cancel) > ");
                    try {
                        int slot = Integer.parseInt(scanner.nextLine().trim());
                        if (slot >= 1 && slot <= party.size()) {
                            ZorkmonPet deposited = party.remove(slot - 1);
                            storageBox.add(deposited);
                            System.out.println(deposited.name + " was moved to PC Storage!");
                        }
                    } catch (NumberFormatException ignored) {}
                }
                case "2" -> {
                    if (party.size() >= 6) { System.out.println("Your party is full (6/6)! Deposit a Zorkmon or swap instead."); break; }
                    if (storageBox.isEmpty()) { System.out.println("Your storage box is empty!"); break; }
                    printPetList("SELECT ZORKMON TO WITHDRAW", storageBox);
                    System.out.print("Select stored Zorkmon to withdraw (0 to cancel) > ");
                    try {
                        int slot = Integer.parseInt(scanner.nextLine().trim());
                        if (slot >= 1 && slot <= storageBox.size()) {
                            ZorkmonPet withdrawn = storageBox.remove(slot - 1);
                            party.add(withdrawn);
                            System.out.println(withdrawn.name + " was added to your party!");
                        }
                    } catch (NumberFormatException ignored) {}
                }
                case "3" -> {
                    if (storageBox.isEmpty()) { System.out.println("Your storage box is empty!"); break; }
                    printPetList("SELECT PARTY ZORKMON TO SWAP OUT", party);
                    System.out.print("Select party slot (0 to cancel) > ");
                    try {
                        int pSlot = Integer.parseInt(scanner.nextLine().trim());
                        if (pSlot >= 1 && pSlot <= party.size()) {
                            printPetList("SELECT STORED ZORKMON TO SWAP IN", storageBox);
                            System.out.print("Select stored Zorkmon slot (0 to cancel) > ");
                            int sSlot = Integer.parseInt(scanner.nextLine().trim());
                            if (sSlot >= 1 && sSlot <= storageBox.size()) {
                                ZorkmonPet partyPet = party.get(pSlot - 1);
                                ZorkmonPet storedPet = storageBox.get(sSlot - 1);
                                party.set(pSlot - 1, storedPet);
                                storageBox.set(sSlot - 1, partyPet);
                                System.out.println("Swapped " + partyPet.name + " with " + storedPet.name + "!");
                            }
                        }
                    } catch (NumberFormatException ignored) {}
                }
                case "4" -> {
                    if (storageBox.isEmpty()) System.out.println("Storage box is empty.");
                    else printPetList("CURRENTLY STORED ZORKMON", storageBox);
                }
                case "5" -> { return; }
                default -> System.out.println("Invalid PC option!");
            }
        }
    }

    private static void printPetList(String header, List<ZorkmonPet> list) {
        System.out.println("\n--- " + header + " ---");
        for (int i = 0; i < list.size(); i++) {
            ZorkmonPet p = list.get(i);
            System.out.println("[" + (i + 1) + "] " + p.name + p.getStatusTag() + " (Lvl " + p.level + " " + p.getTypeDisplay() + " | HP: " + p.hp + "/" + p.maxHp + ")");
        }
    }

    private static void visitZorkMart(int[] money, int[] zorkBalls, int[] potions, Scanner scanner) {
        while (true) {
            System.out.println("\n=================== ZORKMART ===================");
            System.out.println("Clerk: \"Welcome to the ZorkMart! How can I help you today?\"");
            System.out.println("Your Wallet: $" + money[0]);
            System.out.println("1. Zork Ball  - $200 (Catches wild Zorkmon)");
            System.out.println("2. Potion     - $300 (Restores 20 HP in battle)");
            System.out.println("3. Exit ZorkMart");
            System.out.print("Select an option > ");

            switch (scanner.nextLine().trim()) {
                case "1" -> {
                    if (money[0] >= 200) {
                        money[0] -= 200;
                        zorkBalls[0]++;
                        System.out.println("Bought 1x Zork Ball! (Remaining Money: $" + money[0] + ", Total Zork Balls: " + zorkBalls[0] + ")");
                    } else {
                        System.out.println("Clerk: \"Sorry, you don't have enough money for a Zork Ball!\"");
                    }
                }
                case "2" -> {
                    if (money[0] >= 300) {
                        money[0] -= 300;
                        potions[0]++;
                        System.out.println("Bought 1x Potion! (Remaining Money: $" + money[0] + ", Total Potions: " + potions[0] + ")");
                    } else {
                        System.out.println("Clerk: \"Sorry, you don't have enough money for a Potion!\"");
                    }
                }
                case "3" -> {
                    System.out.println("Clerk: \"Please come again!\"");
                    return;
                }
                default -> System.out.println("Invalid selection!");
            }
        }
    }

    // =========================================================================
    // FIELD & PARTY MANAGEMENT
    // =========================================================================

    private static int handleFieldSwitch(List<ZorkmonPet> party, int currentActiveIndex, Scanner scanner) {
        if (party.size() <= 1) {
            System.out.println("You only have 1 Zorkmon in your team! Catch more wild Zorkmon to switch.");
            return currentActiveIndex;
        }
        int newIdx = selectPartySwitch(party, currentActiveIndex, "SELECT ZORKMON TO SWITCH TO", "[CURRENT ACTIVE]", scanner);
        if (newIdx != currentActiveIndex) {
            System.out.println("Switched leading Zorkmon to " + party.get(newIdx).name + "!");
        }
        return newIdx;
    }

    private static void addCaughtZorkmon(List<ZorkmonPet> party, List<ZorkmonPet> storageBox, ZorkmonPet newPet, Scanner scanner) {
        if (party.size() < 6) {
            party.add(newPet);
            System.out.println(newPet.name + " was added to your party!");
        } else {
            System.out.println("\nYour party is full (6/6 Zorkmon)!");
            if (!promptPartyReplacement(party, newPet, scanner)) {
                storageBox.add(newPet);
                System.out.println(newPet.name + " was sent to PC storage!");
            }
        }
    }

    private static boolean promptPartyReplacement(List<ZorkmonPet> party, ZorkmonPet newPet, Scanner scanner) {
        System.out.println("Do you want to swap " + newPet.name + " into your party?");
        System.out.println("[1] Yes, replace a member in my party\n[2] No, send " + newPet.name + " to storage");
        System.out.print("Select > ");

        String choice = scanner.nextLine().trim();
        if (choice.equals("1") || choice.equalsIgnoreCase("yes")) {
            printPetList("SELECT ZORKMON TO REPLACE", party);
            System.out.print("Select slot to replace (1-6) or 0 to cancel > ");
            try {
                int slot = Integer.parseInt(scanner.nextLine().trim());
                if (slot >= 1 && slot <= party.size()) {
                    ZorkmonPet oldPet = party.set(slot - 1, newPet);
                    System.out.println("Swapped out " + oldPet.name + " for " + newPet.name + "!");
                    return true;
                }
            } catch (NumberFormatException ignored) {}
            System.out.println("Invalid selection. " + newPet.name + " was sent to storage.");
        }
        return false;
    }

    private static boolean allFainted(List<ZorkmonPet> party) {
        return party.stream().allMatch(ZorkmonPet::isFainted);
    }

    private static void displayMap(String currentRoom) {
        System.out.println("\n=================== UNOVA MAP ===================");
        System.out.println(" [Relic Castle] " + (currentRoom.equals("Relic Castle") ? "<-- [YOU]" : ""));
        System.out.println("       | ");
        System.out.println(" [Accumula Town] (Center & Mart) " + (currentRoom.equals("Accumula Town") ? "<-- [YOU]" : ""));
        System.out.println("       | ");
        System.out.println("    [Route 1]   " + (currentRoom.equals("Route 1") ? "<-- [YOU]" : "") + " --- [Pinwheel Forest] " + (currentRoom.equals("Pinwheel Forest") ? "<-- [YOU]" : ""));
        System.out.println("       | ");
        System.out.println("  [Nuvema Town]  (Center) " + (currentRoom.equals("Nuvema Town") ? "<-- [YOU]" : ""));
        System.out.println("=================================================");
    }

    private static ZorkmonPet chooseStarter(Scanner scanner) {
        while (true) {
            System.out.println("\nChoose your Gen 5 starter Zorkmon:");
            System.out.println("[1] Snivy (Grass)\n[2] Tepig (Fire)\n[3] Oshawott (Water)");
            System.out.print("Selection > ");

            String choice = scanner.nextLine().trim();
            if (choice.equals("1") || choice.equalsIgnoreCase("snivy")) {
                return new ZorkmonPet("Snivy", "Grass", null, 5, 100, 20, 15, 62, 45, Move.VINE_WHIP);
            }
            if (choice.equals("2") || choice.equalsIgnoreCase("tepig")) {
                return new ZorkmonPet("Tepig", "Fire", null, 5, 85, 22, 12, 62, 45, Move.EMBER);
            }
            if (choice.equals("3") || choice.equalsIgnoreCase("oshawott")) {
                return new ZorkmonPet("Oshawott", "Water", null, 5, 110, 18, 14, 62, 45, Move.WATER_GUN);
            }
            System.out.println("Invalid selection! Please pick 1, 2, or 3.");
        }
    }

    private static void describeRoom(String room, boolean itemFound, boolean npcDefeated, boolean bugTrainerDefeated, boolean lugiaFound, boolean yveltalFound, String rivalName, String bugTrainerName) {
        switch (room) {
            case "Nuvema Town" -> {
                System.out.println("A quiet rural town with a ZorkCenter. Route 1 lies to the NORTH.");
                if (!lugiaFound) {
                    System.out.println("You hear the sound of a bell ringing like a tidal wave.");
                }
            }
            case "Route 1" -> {
                System.out.println("A scenic path with tall grass. NORTH leads to Accumula Town, EAST leads into Pinwheel Forest.");
                if (!itemFound) System.out.println("Something is glinting in the grass (try 'search').");
            }
            case "Pinwheel Forest" -> {
                System.out.println("A dense forest full of wild Gen 5 Bug and Grass Zorkmon. Heading WEST leads back to Route 1.");
                if (!bugTrainerDefeated) System.out.println(bugTrainerName + " is scanning the trees with a bug net! (try 'challenge')");
                else System.out.println(bugTrainerName + " is busy tending to his Bug-type Zorkmon.");
                if (!yveltalFound) {
                    System.out.println("A flower of red and black calls out to you. Speak its name into existence.");
                }
            }
            case "Accumula Town" -> System.out.println("A bustling hillside town featuring a ZorkCenter and ZorkMart! NORTH leads to Relic Castle.");
            case "Relic Castle" -> {
                System.out.println("Deserted ancient ruins buried under sand. SOUTH leads back to Accumula Town.");
                if (!npcDefeated) System.out.println("Rival " + rivalName + " stands waiting with their full team! (try 'challenge')");
                else System.out.println(rivalName + " sits resting after your intense battle.");
            }
        }
    }

    // =========================================================================
    // COMBAT & ENCOUNTER ENGINE
    // =========================================================================

    private static void triggerWildEncounter(String room, List<ZorkmonPet> party, List<ZorkmonPet> storageBox, int activeIndex, Scanner scanner, Random random, int[] zorkBalls, int[] money, boolean forceEncounter) {
        if ((room.equals("Route 1") || room.equals("Pinwheel Forest")) && (forceEncounter || random.nextInt(6) == 0)) {
            ZorkmonPet[] pool = room.equals("Route 1")
                ? new ZorkmonPet[] {
                    new ZorkmonPet("Patrat", "Normal", null, 3, 45, 12, 10, 51, 255, Move.TACKLE),
                    new ZorkmonPet("Lillipup", "Normal", null, 4, 50, 14, 11, 55, 255, Move.BITE),
                    new ZorkmonPet("Pidove", "Normal", "Flying", 3, 48, 13, 10, 53, 255, Move.GUST)
                }
                : new ZorkmonPet[] {
                    new ZorkmonPet("Sewaddle", "Bug", "Grass", 4, 55, 15, 13, 62, 255, Move.get("Bug Bite")),
                    new ZorkmonPet("Venipede", "Bug", "Poison", 4, 60, 16, 12, 52, 255, Move.get("Poison Tail")),
                    new ZorkmonPet("Joltik", "Bug", "Electric", 5, 40, 18, 9, 64, 190, Move.get("Electroweb"))
                };
            ZorkmonPet wild = pool[random.nextInt(pool.length)];
            System.out.println("\n[!] A wild " + wild.name + " (" + wild.getTypeDisplay() + " Type) appeared!");
            startWildBattle(party, storageBox, activeIndex, wild, scanner, random, zorkBalls, money);
        }
    }

    private static void startWildBattle(List<ZorkmonPet> party, List<ZorkmonPet> storageBox, int initialActiveIndex, ZorkmonPet opponent, Scanner scanner, Random random, int[] zorkBalls, int[] money) {
        System.out.println("================ BATTLE START ================");
        System.out.println("Battle against wild " + opponent.name + " (" + opponent.getTypeDisplay() + " Type)!");

        int activeIdx = initialActiveIndex;
        party.get(activeIdx).clearVolatileConditions();

        while (!allFainted(party) && !opponent.isFainted()) {
            ZorkmonPet player = party.get(activeIdx);

            if (player.isFainted()) {
                System.out.println("\n" + player.name + " is fainted! You must send out another Zorkmon!");
                activeIdx = forceBattleSwitch(party, scanner);
                player = party.get(activeIdx);
            }

            player.flinched = false;
            opponent.flinched = false;

            System.out.println("\n" + player.name + player.getStatusTag() + " HP: " + player.hp + "/" + player.maxHp
                    + " | " + opponent.name + opponent.getStatusTag() + " HP: " + opponent.hp + "/" + opponent.maxHp);
            System.out.println("Actions: [1] Fight  [2] Catch  [3] Switch  [4] Run");
            System.out.print("Battle > ");

            String mainChoice = scanner.nextLine().trim();
            Move selectedMove = null;

            if (mainChoice.equals("4") || mainChoice.equalsIgnoreCase("run")) {
                player.clearVolatileConditions();
                System.out.println("You fled back to safety!");
                return;
            } else if (mainChoice.equals("1") || mainChoice.equalsIgnoreCase("fight")) {
                selectedMove = selectMoveFromMenu(player, scanner);
                if (selectedMove == null) continue;
            } else if (mainChoice.equals("2") || mainChoice.equalsIgnoreCase("catch")) {
                if (zorkBalls[0] <= 0) {
                    System.out.println("\nYou don't have any Zork Balls left!");
                    continue;
                }
                zorkBalls[0]--;
                System.out.println("\nYou threw a Zork Ball! (Remaining Zork Balls: " + zorkBalls[0] + ")");
                if (attemptCatch(opponent, opponent.getCatchStatusBonus(), random)) {
                    opponent.clearVolatileConditions();
                    player.clearVolatileConditions();
                    System.out.println("Gotcha! " + opponent.name + " was caught!");
                    addCaughtZorkmon(party, storageBox, opponent, scanner);

                    int expGained = (opponent.baseExpYield * opponent.level) / 7;
                    int prizeMoney = opponent.level * 40;
                    money[0] += prizeMoney;
                    System.out.println("\n" + player.name + " earned EXP for catching " + opponent.name + "!");
                    System.out.println("You collected $" + prizeMoney + " after the battle!");
                    player.gainExp(expGained, scanner);
                    return;
                }
                System.out.println("Oh no! The Zorkmon broke free!");
            } else if (mainChoice.equals("3") || mainChoice.equalsIgnoreCase("switch")) {
                int newIdx = handleInBattleSwitch(party, activeIdx, scanner);
                if (newIdx == activeIdx) continue;
                player.clearVolatileConditions();
                activeIdx = newIdx;
                player = party.get(activeIdx);
                System.out.println("Go! " + player.name + "!");
            } else {
                System.out.println("Invalid battle choice!");
                continue;
            }

            if (selectedMove != null) {
                executeMoveTurn(player, opponent, selectedMove, false, random, "");
                if (opponent.isFainted()) {
                    awardWildWin(player, opponent, money, scanner);
                    return;
                }
            }

            if (!player.isFainted() && !opponent.isFainted()) {
                System.out.println("\n" + opponent.name + " prepares to attack!");
                Move oppMove = opponent.moves.get(random.nextInt(opponent.moves.size()));
                executeMoveTurn(opponent, player, oppMove, true, random, "");
            }

            if (!player.isFainted()) applyEndOfTurnStatusDamage(player);
            if (!opponent.isFainted()) {
                applyEndOfTurnStatusDamage(opponent);
                if (opponent.isFainted()) {
                    awardWildWin(player, opponent, money, scanner);
                    return;
                }
            }
        }

        party.get(activeIdx).clearVolatileConditions();
    }

    private static void awardWildWin(ZorkmonPet player, ZorkmonPet opponent, int[] money, Scanner scanner) {
        player.clearVolatileConditions();
        System.out.println("\n" + opponent.name + " fainted! You won the battle!");
        int expGained = (opponent.baseExpYield * opponent.level) / 7;
        int prizeMoney = opponent.level * 50;
        money[0] += prizeMoney;
        System.out.println("You won $" + prizeMoney + " in prize money!");
        player.gainExp(expGained, scanner);
    }

    private static boolean startTrainerBattle(List<ZorkmonPet> party, int initialActiveIndex, List<ZorkmonPet> trainerParty, Scanner scanner, Random random, String trainerName, String startDialogue, int prizeMoney, int[] money) {
        System.out.println("================ BATTLE START ================");
        System.out.println(startDialogue);

        int activeIdx = initialActiveIndex;
        int trainerIdx = 0;
        party.get(activeIdx).clearVolatileConditions();
        trainerParty.get(trainerIdx).clearVolatileConditions();

        while (!allFainted(party) && trainerIdx < trainerParty.size()) {
            ZorkmonPet opponent = trainerParty.get(trainerIdx);
            ZorkmonPet player = party.get(activeIdx);

            if (player.isFainted()) {
                System.out.println("\n" + player.name + " is fainted! You must send out another Zorkmon!");
                activeIdx = forceBattleSwitch(party, scanner);
                player = party.get(activeIdx);
            }

            player.flinched = false;
            opponent.flinched = false;

            System.out.println("\n" + player.name + player.getStatusTag() + " HP: " + player.hp + "/" + player.maxHp
                    + " | " + trainerName + "'s " + opponent.name + opponent.getStatusTag() + " HP: " + opponent.hp + "/" + opponent.maxHp
                    + " (Trainer Zorkmon Left: " + (trainerParty.size() - trainerIdx) + "/" + trainerParty.size() + ")");
            System.out.println("Actions: [1] Fight  [2] Switch");
            System.out.print("Battle > ");

            String mainChoice = scanner.nextLine().trim();
            Move selectedMove = null;

            if (mainChoice.equals("1") || mainChoice.equalsIgnoreCase("fight")) {
                selectedMove = selectMoveFromMenu(player, scanner);
                if (selectedMove == null) continue;
            } else if (mainChoice.equals("2") || mainChoice.equalsIgnoreCase("switch")) {
                int newIdx = handleInBattleSwitch(party, activeIdx, scanner);
                if (newIdx == activeIdx) continue;
                player.clearVolatileConditions();
                activeIdx = newIdx;
                player = party.get(activeIdx);
                System.out.println("Go! " + player.name + "!");
            } else {
                System.out.println("Invalid battle choice!");
                continue;
            }

            if (selectedMove != null) {
                executeMoveTurn(player, opponent, selectedMove, false, random, trainerName + "'s ");
                if (opponent.isFainted()) {
                    trainerIdx = advanceTrainerOpponent(player, opponent, trainerParty, trainerIdx, trainerName, prizeMoney, money, scanner);
                    if (trainerIdx >= trainerParty.size()) return true;
                    continue;
                }
            }

            if (!player.isFainted() && !opponent.isFainted()) {
                System.out.println("\n" + trainerName + "'s " + opponent.name + " prepares to attack!");
                Move oppMove = opponent.moves.get(random.nextInt(opponent.moves.size()));
                executeMoveTurn(opponent, player, oppMove, true, random, "");
            }

            if (!player.isFainted()) applyEndOfTurnStatusDamage(player);
            if (!opponent.isFainted()) {
                applyEndOfTurnStatusDamage(opponent);
                if (opponent.isFainted()) {
                    trainerIdx = advanceTrainerOpponent(player, opponent, trainerParty, trainerIdx, trainerName, prizeMoney, money, scanner);
                    if (trainerIdx >= trainerParty.size()) return true;
                }
            }
        }

        party.get(activeIdx).clearVolatileConditions();
        return false;
    }

    private static int advanceTrainerOpponent(ZorkmonPet player, ZorkmonPet faintedOpponent, List<ZorkmonPet> trainerParty, int trainerIdx, String trainerName, int prizeMoney, int[] money, Scanner scanner) {
        System.out.println("\n" + trainerName + "'s " + faintedOpponent.name + " fainted!");
        player.gainExp((faintedOpponent.baseExpYield * faintedOpponent.level) / 7, scanner);
        trainerIdx++;

        if (trainerIdx < trainerParty.size()) {
            ZorkmonPet nextPet = trainerParty.get(trainerIdx);
            nextPet.clearVolatileConditions();
            System.out.println("\n" + trainerName + " sent out " + nextPet.name + "!");
        } else {
            player.clearVolatileConditions();
            System.out.println("\nYou defeated " + trainerName + "!");
            money[0] += prizeMoney;
            System.out.println("You won $" + prizeMoney + " in prize money!");
        }
        return trainerIdx;
    }

    private static Move selectMoveFromMenu(ZorkmonPet player, Scanner scanner) {
        System.out.println("\n--- CHOOSE A MOVE ---");
        for (int i = 0; i < player.moves.size(); i++) {
            Move m = player.moves.get(i);
            String effectTag = (m.getEffect() != null) ? " [" + m.getEffect() + " " + m.getEffectChance() + "%]" : "";
            System.out.println("[" + (i + 1) + "] " + m.getName() + " (" + m.getType() + " | Power: " + m.getPower() + " | Acc: " + m.getAccuracy() + "%)" + effectTag);
        }
        System.out.print("Select move (0 to go back) > ");
        try {
            int mChoice = Integer.parseInt(scanner.nextLine().trim());
            if (mChoice >= 1 && mChoice <= player.moves.size()) {
                return player.moves.get(mChoice - 1);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid selection!");
        }
        return null;
    }

    private static void executeMoveTurn(ZorkmonPet attacker, ZorkmonPet defender, Move move, boolean defenderAlreadyActed, Random random, String defenderPrefix) {
        if (!canActThisTurn(attacker, random)) return;

        System.out.print("\n" + attacker.name + " used " + move.getName() + "! ");

        if (move.getAccuracy() > 0 && random.nextInt(100) >= move.getAccuracy()) {
            System.out.println("\n" + attacker.name + "'s attack missed!");
            return;
        }

        if ("Status".equalsIgnoreCase(move.getCategory())) {
            System.out.println();
            if (move.getEffect() != null) applySecondaryEffect(defender, move, defenderAlreadyActed, random, true);
            else System.out.println("But nothing happened!");
            return;
        }

        double typeMod = getFullTypeMultiplier(move.getType(), defender.primaryType, defender.secondaryType);
        if (typeMod > 1.0) System.out.println("It's super effective!");
        else if (typeMod == 0.0) { System.out.println("It had no effect!"); return; }
        else if (typeMod < 1.0) System.out.println("It's not very effective...");
        else System.out.println();

        int damage = calculateFormulaDamage(attacker, defender, move, random);
        defender.hp = Math.max(0, defender.hp - damage);
        System.out.println(defenderPrefix + defender.name + " took " + damage + " damage!");

        if ("Fire".equalsIgnoreCase(move.getType()) && "FRZ".equals(defender.status) && !defender.isFainted()) {
            defender.status = "NONE";
            System.out.println(defenderPrefix + defender.name + " thawed out!");
        }

        if (!defender.isFainted() && move.getEffect() != null) {
            applySecondaryEffect(defender, move, defenderAlreadyActed, random, false);
        }
    }

    private static boolean canActThisTurn(ZorkmonPet pet, Random random) {
        if (pet.flinched) {
            pet.flinched = false;
            System.out.println("\n" + pet.name + " flinched and couldn't move!");
            return false;
        }
        if ("SLP".equals(pet.status)) {
            if (pet.sleepTurns > 0) {
                pet.sleepTurns--;
                System.out.println("\n" + pet.name + " is fast asleep.");
                return false;
            }
            pet.status = "NONE";
            System.out.println("\n" + pet.name + " woke up!");
        }
        if ("FRZ".equals(pet.status)) {
            if (random.nextInt(100) < 20) {
                pet.status = "NONE";
                System.out.println("\n" + pet.name + " thawed out!");
            } else {
                System.out.println("\n" + pet.name + " is frozen solid!");
                return false;
            }
        }
        if ("PAR".equals(pet.status) && random.nextInt(100) < 25) {
            System.out.println("\n" + pet.name + " is paralyzed! It can't move!");
            return false;
        }
        if (pet.confusionTurns > 0) {
            pet.confusionTurns--;
            if (pet.confusionTurns == 0) {
                System.out.println("\n" + pet.name + " snapped out of its confusion!");
            } else {
                System.out.println("\n" + pet.name + " is confused!");
                if (random.nextInt(100) < 50) {
                    int selfDamage = Math.max(1, (((2 * pet.level / 5 + 2) * 40 * pet.attack) / pet.defense) / 50 + 2);
                    pet.hp = Math.max(0, pet.hp - selfDamage);
                    System.out.println("It hurt itself in its confusion for " + selfDamage + " damage!");
                    return false;
                }
            }
        }
        return true;
    }

    private static void applySecondaryEffect(ZorkmonPet defender, Move move, boolean defenderAlreadyActed, Random random, boolean isStatusMove) {
        if (random.nextInt(100) >= move.getEffectChance()) return;

        String effect = move.getEffect();
        if ("TRI_ATTACK".equals(effect)) {
            String[] triOptions = {"BURN", "PARALYZE", "FREEZE"};
            effect = triOptions[random.nextInt(triOptions.length)];
        }

        switch (effect) {
            case "FLINCH" -> { if (!defenderAlreadyActed) defender.flinched = true; }
            case "CONFUSE" -> {
                if (defender.confusionTurns > 0) {
                    if (isStatusMove) System.out.println(defender.name + " is already confused!");
                } else {
                    defender.confusionTurns = 1 + random.nextInt(4);
                    System.out.println(defender.name + " became confused!");
                }
            }
            case "BURN" -> tryApplyStatus(defender, "BRN", defender.hasType("Fire"), "was burned!", isStatusMove);
            case "PARALYZE" -> tryApplyStatus(defender, "PAR", "Electric".equalsIgnoreCase(move.getType()) && defender.hasType("Ground"), "is paralyzed! It may be unable to move!", isStatusMove);
            case "POISON" -> tryApplyStatus(defender, "PSN", defender.hasType("Poison") || defender.hasType("Steel"), "was poisoned!", isStatusMove);
            case "FREEZE" -> tryApplyStatus(defender, "FRZ", defender.hasType("Ice"), "was frozen solid!", isStatusMove);
            case "SLEEP" -> {
                if (tryApplyStatus(defender, "SLP", false, "fell asleep!", isStatusMove)) {
                    defender.sleepTurns = 1 + random.nextInt(3);
                }
            }
        }
    }

    private static boolean tryApplyStatus(ZorkmonPet target, String statusCode, boolean isImmune, String successMsg, boolean isStatusMove) {
        if (isImmune) {
            if (isStatusMove) System.out.println("It doesn't affect " + target.name + "...");
            return false;
        }
        if (!"NONE".equals(target.status)) {
            if (isStatusMove) System.out.println("But it failed! " + target.name + " already has a status condition.");
            return false;
        }
        target.status = statusCode;
        System.out.println(target.name + " " + successMsg);
        return true;
    }

    private static void applyEndOfTurnStatusDamage(ZorkmonPet pet) {
        if ("BRN".equals(pet.status) || "PSN".equals(pet.status)) {
            int dmg = Math.max(1, pet.maxHp / 8);
            pet.hp = Math.max(0, pet.hp - dmg);
            String source = "BRN".equals(pet.status) ? "its burn" : "poison";
            System.out.println(pet.name + " was hurt by " + source + " for " + dmg + " damage!");
        }
    }

    private static int handleInBattleSwitch(List<ZorkmonPet> party, int currentIdx, Scanner scanner) {
        if (party.size() <= 1) {
            System.out.println("You have no other Zorkmon in your party to switch to!");
            return currentIdx;
        }
        return selectPartySwitch(party, currentIdx, "SWITCH ZORKMON", "[IN BATTLE]", scanner);
    }

    private static int selectPartySwitch(List<ZorkmonPet> party, int currentIdx, String header, String activeLabel, Scanner scanner) {
        System.out.println("\n--- " + header + " ---");
        for (int i = 0; i < party.size(); i++) {
            ZorkmonPet pet = party.get(i);
            String statusStr = (i == currentIdx) ? " " + activeLabel : "";
            if (pet.isFainted()) statusStr += " (FAINTED)";
            System.out.println("[" + (i + 1) + "] " + pet.name + pet.getStatusTag() + " (Lvl " + pet.level + " " + pet.getTypeDisplay() + " | HP: " + pet.hp + "/" + pet.maxHp + ")" + statusStr);
        }
        System.out.print("Select Zorkmon number (or 0 to cancel) > ");
        try {
            int sel = Integer.parseInt(scanner.nextLine().trim());
            if (sel > 0 && sel <= party.size()) {
                int targetIdx = sel - 1;
                if (targetIdx == currentIdx) System.out.println(party.get(targetIdx).name + " is already active!");
                else if (party.get(targetIdx).isFainted()) System.out.println(party.get(targetIdx).name + " is fainted and cannot battle!");
                else return targetIdx;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid selection!");
        }
        return currentIdx;
    }

    private static int forceBattleSwitch(List<ZorkmonPet> party, Scanner scanner) {
        System.out.println("\n--- CHOOSE NEXT ZORKMON ---");
        for (int i = 0; i < party.size(); i++) {
            ZorkmonPet pet = party.get(i);
            if (!pet.isFainted()) {
                System.out.println("[" + (i + 1) + "] " + pet.name + pet.getStatusTag() + " (Lvl " + pet.level + " " + pet.getTypeDisplay() + " | HP: " + pet.hp + "/" + pet.maxHp + ")");
            }
        }
        while (true) {
            System.out.print("Select next Zorkmon > ");
            try {
                int sel = Integer.parseInt(scanner.nextLine().trim());
                if (sel > 0 && sel <= party.size() && !party.get(sel - 1).isFainted()) {
                    party.get(sel - 1).clearVolatileConditions();
                    return sel - 1;
                }
            } catch (NumberFormatException ignored) {}
            System.out.println("Invalid choice! Choose an active Zorkmon.");
        }
    }

    // =========================================================================
    // CATCHING MECHANICS & RIVAL DIALOGUE
    // =========================================================================

    private static boolean attemptCatch(ZorkmonPet target, double statusBonus, Random random) {
        double a = (((3.0 * target.maxHp - 2.0 * target.hp) * target.catchRate) / (3.0 * target.maxHp)) * statusBonus;
        if (a >= 255.0) {
            System.out.println("Shake... Shake... Shake... Click!");
            return true;
        }

        double b = 65536.0 * Math.pow(a / 255.0, 0.25);
        for (int shake = 1; shake <= 4; shake++) {
            if (random.nextInt(65536) >= (int) b) {
                for (int s = 1; s < shake; s++) System.out.println("Shake...");
                return false;
            }
        }
        System.out.println("Shake... Shake... Shake... Click!");
        return true;
    }

    private static String getRivalStartDialogue(String rivalName, String playerGender, String playerName, String opponentName) {
        if ("Boy".equalsIgnoreCase(playerGender)) return rivalName + ": \"Alright, " + playerName + "! Let's see if you've got what it takes, man! Go, " + opponentName + "!\"";
        if ("Girl".equalsIgnoreCase(playerGender)) return rivalName + ": \"Hey " + playerName + "! I won't hold back just because we're friends! Go, " + opponentName + "!\"";
        return rivalName + ": \"Ready to battle, " + playerName + "? Let's test our strength together! Go, " + opponentName + "!\"";
    }

    private static void printRivalDefeatedDialogue(String rivalName, String playerGender, String playerName) {
        if ("Boy".equalsIgnoreCase(playerGender)) System.out.println(rivalName + ": \"Good match, " + playerName + "! You really showed me your strength today.\"");
        else if ("Girl".equalsIgnoreCase(playerGender)) System.out.println(rivalName + ": \"Impressive as always, " + playerName + "! You and your Zorkmon make an incredible team.\"");
        else System.out.println(rivalName + ": \"That was an amazing battle, " + playerName + "! Your bond with your Zorkmon is unmatched.\"");
    }

    // =========================================================================
    // DAMAGE CALCULATIONS & TYPE CHART
    // =========================================================================

    private static int calculateFormulaDamage(ZorkmonPet attacker, ZorkmonPet defender, Move move, Random random) {
        int baseDamage = ((((2 * attacker.level) / 5 + 2) * move.getPower() * attacker.attack) / defender.defense) / 50 + 2;

        boolean isCrit = random.nextInt(16) == 0;
        if (isCrit) System.out.println("A critical hit!");

        double critical = isCrit ? 1.5 : 1.0;
        double randomRoll = (85 + random.nextInt(16)) / 100.0;
        double stab = attacker.hasType(move.getType()) ? 1.5 : 1.0;
        double type = getFullTypeMultiplier(move.getType(), defender.primaryType, defender.secondaryType);
        double burnMod = ("BRN".equals(attacker.status) && "Physical".equalsIgnoreCase(move.getCategory())) ? 0.5 : 1.0;

        return Math.max(1, (int) (baseDamage * critical * randomRoll * stab * type * burnMod));
    }

    private static double getFullTypeMultiplier(String moveType, String defType1, String defType2) {
        double mult = getSingleTypeMultiplier(moveType, defType1);
        return defType2 != null ? mult * getSingleTypeMultiplier(moveType, defType2) : mult;
    }

    private static double getSingleTypeMultiplier(String attacker, String defender) {
        if (attacker == null || defender == null) return 1.0;
        attacker = attacker.trim();
        defender = defender.trim();

        return switch (attacker) {
            case "Normal" -> (defender.equals("Rock") || defender.equals("Steel")) ? 0.5 : defender.equals("Ghost") ? 0.0 : 1.0;
            case "Fire" -> (defender.equals("Grass") || defender.equals("Ice") || defender.equals("Bug") || defender.equals("Steel")) ? 2.0
                    : (defender.equals("Fire") || defender.equals("Water") || defender.equals("Rock") || defender.equals("Dragon")) ? 0.5 : 1.0;
            case "Water" -> (defender.equals("Fire") || defender.equals("Ground") || defender.equals("Rock")) ? 2.0
                    : (defender.equals("Water") || defender.equals("Grass") || defender.equals("Dragon")) ? 0.5 : 1.0;
            case "Grass" -> (defender.equals("Water") || defender.equals("Ground") || defender.equals("Rock")) ? 2.0
                    : (defender.equals("Fire") || defender.equals("Grass") || defender.equals("Poison") || defender.equals("Flying") || defender.equals("Bug") || defender.equals("Dragon") || defender.equals("Steel")) ? 0.5 : 1.0;
            case "Electric" -> (defender.equals("Water") || defender.equals("Flying")) ? 2.0
                    : (defender.equals("Electric") || defender.equals("Grass") || defender.equals("Dragon")) ? 0.5
                    : defender.equals("Ground") ? 0.0 : 1.0;
            case "Ice" -> (defender.equals("Grass") || defender.equals("Ground") || defender.equals("Flying") || defender.equals("Dragon")) ? 2.0
                    : (defender.equals("Fire") || defender.equals("Water") || defender.equals("Ice") || defender.equals("Steel")) ? 0.5 : 1.0;
            case "Fighting" -> (defender.equals("Normal") || defender.equals("Ice") || defender.equals("Rock") || defender.equals("Dark") || defender.equals("Steel")) ? 2.0
                    : (defender.equals("Poison") || defender.equals("Flying") || defender.equals("Psychic") || defender.equals("Bug")) ? 0.5
                    : defender.equals("Ghost") ? 0.0 : 1.0;
            case "Poison" -> defender.equals("Grass") ? 2.0
                    : (defender.equals("Poison") || defender.equals("Ground") || defender.equals("Rock") || defender.equals("Ghost")) ? 0.5
                    : defender.equals("Steel") ? 0.0 : 1.0;
            case "Ground" -> (defender.equals("Fire") || defender.equals("Electric") || defender.equals("Poison") || defender.equals("Rock") || defender.equals("Steel")) ? 2.0
                    : (defender.equals("Grass") || defender.equals("Bug")) ? 0.5
                    : defender.equals("Flying") ? 0.0 : 1.0;
            case "Flying" -> (defender.equals("Grass") || defender.equals("Fighting") || defender.equals("Bug")) ? 2.0
                    : (defender.equals("Electric") || defender.equals("Rock") || defender.equals("Steel")) ? 0.5 : 1.0;
            case "Psychic" -> (defender.equals("Fighting") || defender.equals("Poison")) ? 2.0
                    : (defender.equals("Psychic") || defender.equals("Steel")) ? 0.5
                    : defender.equals("Dark") ? 0.0 : 1.0;
            case "Bug" -> (defender.equals("Grass") || defender.equals("Psychic") || defender.equals("Dark")) ? 2.0
                    : (defender.equals("Fire") || defender.equals("Fighting") || defender.equals("Poison") || defender.equals("Flying") || defender.equals("Ghost") || defender.equals("Steel")) ? 0.5 : 1.0;
            case "Rock" -> (defender.equals("Fire") || defender.equals("Ice") || defender.equals("Flying") || defender.equals("Bug")) ? 2.0
                    : (defender.equals("Fighting") || defender.equals("Ground") || defender.equals("Steel")) ? 0.5 : 1.0;
            case "Ghost" -> (defender.equals("Psychic") || defender.equals("Ghost")) ? 2.0
                    : defender.equals("Dark") ? 0.5
                    : defender.equals("Normal") ? 0.0 : 1.0;
            case "Dragon" -> defender.equals("Dragon") ? 2.0 : defender.equals("Steel") ? 0.5 : 1.0;
            case "Steel" -> (defender.equals("Ice") || defender.equals("Rock")) ? 2.0
                    : (defender.equals("Fire") || defender.equals("Water") || defender.equals("Electric") || defender.equals("Steel")) ? 0.5 : 1.0;
            case "Dark" -> (defender.equals("Psychic") || defender.equals("Ghost")) ? 2.0
                    : (defender.equals("Fighting") || defender.equals("Dark")) ? 0.5 : 1.0;
            default -> 1.0;
        };
    }

    // =========================================================================
    // BAG / ITEMS MENU
    // =========================================================================

    private static void handleItemsMenu(List<ZorkmonPet> party, int[] potions, int[] rareCandies, Scanner scanner) {
        while (true) {
            System.out.println("\n================ BAG / ITEMS ================");
            System.out.println("[1] Potion (" + potions[0] + " Remaining) - Restores 20 HP");
            System.out.println("[2] Rare Candy (" + rareCandies[0] + " Remaining) - Instantly levels up a Zorkmon");
            System.out.println("[3] Back to Overworld");
            System.out.print("Select item to use > ");

            switch (scanner.nextLine().trim()) {
                case "1" -> usePotion(party, potions, scanner);
                case "2" -> useRareCandy(party, rareCandies, scanner);
                case "3", "back" -> { return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private static void usePotion(List<ZorkmonPet> party, int[] potions, Scanner scanner) {
        if (potions[0] <= 0) { System.out.println("You don't have any Potions!"); return; }
        printPetList("USE POTION (" + potions[0] + " Remaining)", party);
        System.out.print("Select Zorkmon to heal (0 to cancel) > ");
        try {
            int slot = Integer.parseInt(scanner.nextLine().trim());
            if (slot >= 1 && slot <= party.size()) {
                ZorkmonPet pet = party.get(slot - 1);
                if (pet.hp >= pet.maxHp) {
                    System.out.println(pet.name + " is already at full HP!");
                } else {
                    potions[0]--;
                    int healAmount = Math.min(20, pet.maxHp - pet.hp);
                    pet.hp += healAmount;
                    System.out.println("Used a Potion on " + pet.name + "! Restored " + healAmount + " HP. (" + pet.hp + "/" + pet.maxHp + " HP)");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid selection!");
        }
    }

    private static void useRareCandy(List<ZorkmonPet> party, int[] rareCandies, Scanner scanner) {
        if (rareCandies[0] <= 0) { System.out.println("You don't have any Rare Candies!"); return; }
        printPetList("USE RARE CANDY (" + rareCandies[0] + " Remaining)", party);
        System.out.print("Select Zorkmon to feed Rare Candy (0 to cancel) > ");
        try {
            int slot = Integer.parseInt(scanner.nextLine().trim());
            if (slot >= 1 && slot <= party.size()) {
                ZorkmonPet pet = party.get(slot - 1);
                if (pet.level >= MAX_LEVEL) {
                    System.out.println(pet.name + " is already at the maximum level (Lvl " + MAX_LEVEL + ")!");
                    return;
                }
                rareCandies[0]--;
                System.out.println("\nYou gave a Rare Candy to " + pet.name + "!");
                pet.gainExp(pet.expToNextLevel - pet.exp, scanner);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid selection!");
        }
    }
}
