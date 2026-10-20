package zteam.console;

import zteam.characters.GameCharacter;
import zteam.game.Adventure;
import zteam.game.Battle;
import zteam.world.WorldMap;

import java.util.Locale;
import java.util.Scanner;

/** Displays the world map and handles exploration commands. */
public class ExplorationConsole {

    /** The adventure controlled by this interface. */
    private final Adventure adventure;

    /** The scanner shared with the battle interface. */
    private final Scanner scanner;

    /**
     * Creates the exploration interface.
     *
     * @param adventure the adventure to control
     * @param scanner the scanner used to read commands
     * @throws IllegalArgumentException if either argument is null
     */
    public ExplorationConsole(Adventure adventure, Scanner scanner) {
        if (adventure == null || scanner == null) {
            throw new IllegalArgumentException("The adventure and scanner are required.");
        }

        this.adventure = adventure;
        this.scanner = scanner;
    }

    /** Runs exploration until the player exits or the party is defeated. */
    public void play() {
        showHelp();

        while (!adventure.isGameOver()) {
            if (adventure.getCurrentBattle() != null) {
                if (!playEncounter()) {
                    return;
                }

                continue;
            }

            showMap();
            System.out.print("Command: ");

            if (!scanner.hasNextLine()) {
                System.out.println("Adventure closed.");
                return;
            }

            String command = scanner.nextLine()
                    .trim()
                    .toUpperCase(Locale.ROOT);

            try {
                switch (command) {
                    case "W":
                        move(-1, 0);
                        break;

                    case "S":
                        move(1, 0);
                        break;

                    case "A":
                        move(0, -1);
                        break;

                    case "D":
                        move(0, 1);
                        break;

                    case "P":
                        showPartyStatus();
                        break;

                    case "H":
                        showHelp();
                        break;

                    case "Q":
                        System.out.println("Adventure closed.");
                        return;

                    default:
                        System.out.println("Invalid command. Use W, A, S, D, P, H, or Q.");
                }
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println(
                        "Action failed: " + exception.getMessage()
                );
            }
        }

        System.out.println("\nGame over! Your party was defeated.");
    }

    /**
     * Attempts a movement and reports a blocked destination.
     *
     * @param rowChange the change in row
     * @param columnChange the change in column
     */
    private void move(int rowChange, int columnChange) {
        if (!adventure.move(rowChange, columnChange)) {
            System.out.println("You cannot move there.");
        }
    }

    /**
     * Runs the current encounter and processes its outcome.
     *
     * @return true after a completed battle, false if the player exits
     */
    private boolean playEncounter() {
        Battle battle = adventure.getCurrentBattle();

        System.out.println("\nYou encountered an enemy group!");

        new BattleConsole(battle, scanner).play();

        if (!battle.isFinished()) {
            System.out.println("Adventure closed.");
            return false;
        }

        adventure.finishBattle();

        if (!adventure.isGameOver()) {
            System.out.println("\nEncounter cleared! You can keep exploring.");
        }

        return true;
    }

    /** Displays the terrain, encounter markers, and party position. */
    private void showMap() {
        WorldMap map = adventure.getMap();

        System.out.println("\n--- MAP ---");

        for (int row = 0; row < map.getHeight(); row++) {
            StringBuilder line = new StringBuilder();

            for (int column = 0; column < map.getWidth(); column++) {
                boolean partyPosition =
                        row == map.getPlayerRow()
                                && column == map.getPlayerColumn();

                char symbol = partyPosition
                        ? 'P'
                        : map.getTileAt(row, column);

                line.append(symbol).append(' ');
            }

            System.out.println(line);
        }
    }

    /** Displays party health, mana, and defeated status. */
    private void showPartyStatus() {
        System.out.println("\n--- PARTY ---");

        for (GameCharacter character : adventure.getParty().getMembers()) {
            String line = character.getName()
                    + " | HP: " + character.getCurrHealth()
                    + "/" + character.getMaxHealth();

            if (character.getMaxMana() > 0) {
                line += " | MP: " + character.getCurrMana()
                        + "/" + character.getMaxMana();
            }

            if (!character.isAlive()) {
                line += " | Defeated";
            }

            System.out.println(line);
        }
    }

    /** Displays exploration controls and map symbols. */
    private void showHelp() {
        System.out.println("\n--- EXPLORATION ---");
        System.out.println("W/A/S/D - Move, then press Enter");
        System.out.println("P - View party status");
        System.out.println("H - Show help");
        System.out.println("Q - Quit adventure");

        System.out.println(
                "Map: P = Party | # = Obstacle | . = Path | M = Encounter"
        );
    }




}
