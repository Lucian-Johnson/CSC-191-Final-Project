/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package zorkmon;

/**
 * ============================================================================
 * ZORKMON:  Text-Based RPG Adventure
 * ============================================================================
 *
 * 1. OVERVIEW
 * Zorkmonis a console-based, turn-based monster-catching RPG inspired by
 * classic text adventures (Zork) and pokemon.
 * Built in Java for Apache NetBeans, the game features exploration across the
 * Unova region, a full 156-entry Zorkdex, turn-based combat with dual-type
 * effectiveness, status conditions, evolutions, and hidden secrets.
 *
 * 2. PROJECT STRUCTURE (Package: zorkmon)
 * - Zorkmon.java     : Main entry point, game loop, overworld map/navigation,
 *                      combat engine, damage/catch calculators, ZorkCenter/Mart,
 *                      and inventory management.
 * - ZorkdexData.java : Static data registries for the 156 Unova Zorkdex entries
 *                      (#000 Victini to #155 Genesect), 200+ Gen 1-5 moves, and
 *                      species evolution rules.
 * 
 *
 * 3. HOW TO RUN IN APACHE NETBEANS
 * - Requirements: Java Development Kit (JDK) 17 or higher (uses switch
 *   expressions and Stream.toList()).
 * - Setup:
 *   1. Open Apache NetBeans and load the project containing package `zorkmon`.
 *   2. Ensure `Zorkmon.java` and `ZorkdexData.java` are in `src/zorkmon/`.
 *   3. Right-click `Zorkmon.java` in the Projects pane and select "Run File"
 *      (or press Shift+F6), or set `zorkmon.Zorkmon` as the Project Main Class
 *      under Project Properties > Run and press F6.
 *   4. Interact via the NetBeans Output console window by typing command numbers
 *      or keywords and pressing Enter.
 *
 * 4. CORE GAMEPLAY FEATURES
 * - Main Menu & Zorkdex: Browse all 156 Unova species, or search/filter the
 *   Zorkdex by name, ID number (000-155), or elemental type before starting.
 * - Starter Selection & Party System: Choose between Snivy (Grass), Tepig
 *   (Fire), or Oshawott (Water). Carry up to 6 Zorkmon in your active party and
 *   store extras in the ZorkCenter PC Storage System.
 * - Exploration & World Map: Travel across Nuvema Town, Route 1, Pinwheel
 *   Forest, Accumula Town, and Relic Castle using directional commands.
 * - Turn-Based Combat Engine:
 *   - Full type effectiveness matrix, STAB (Same-Type Attack
 *     Bonus), critical hits, and burn physical attack reduction.
 *   - Status conditions (Burn, Paralysis, Poison, Freeze, Sleep) and volatile
 *     effects (Flinch, Confusion).
 *   - Catch mechanics using Zork Balls scaled by target HP, catch rate, and
 *     status modifiers.
 * - Progression & Evolution: Level up to Level 99, learn up to 4 moves per
 *   Zorkmon (with move replacement prompts), and trigger species evolutions.
 * - Town Facilities:
 *   - ZorkCenter (Nuvema & Accumula): Full party/PC healing and PC box swaps.
 *   - ZorkMart (Accumula): Purchase Zork Balls ($200) and Potions ($300).
 *
 * 5. OVERWORLD COMMAND REFERENCE
 * [1]  Look       - Inspect current area (and trigger hidden clues/riddles)
 * [2]  Map        - Display ASCII map of Unova and current location
 * [3-6] N/S/E/W   - Navigate between connected towns, routes, and dungeons
 * [7]  Search     - Search the environment for hidden items or clues
 * [8]  Status     - View trainer profile, money, inventory, and party moves
 * [9]  Switch     - Change your leading party Zorkmon
 * [10] Center     - Visit the ZorkCenter (Nuvema Town / Accumula Town)
 * [11] Mart       - Visit the ZorkMart (Accumula Town)
 * [12] Challenge  - Battle trainers (Bug Catcher Wade & your Rival)
 * [13] Main Menu  - Exit current run back to the title screen
 * [14] Items      - Use Potions or Rare Candies from your bag
 * [15] Hunt       - Trigger a guaranteed wild encounter (Route 1 / Forest)
 *
 * 6. SECRETS & LEGENDARY ENCOUNTERS (SPOILER HINTS)
 * - Use the [1] Look and [7] Search commands carefully in Nuvema Town,
 *   Pinwheel Forest, and Relic Castle to uncover riddles, Morse code clues,
 *   and other secrets
 *
 * @author lucia
 */
public class ReadMe {
    
}
