package zteam.console;

import zteam.game.Adventure;
import zteam.game.AdventureFactory;

import java.util.Scanner;

/**
 * Starts the console version of the adventure game.
 */
public class GameApp {

    /**
     * Prevents instantiation of the console launcher.
     */
    private GameApp() {
    }

    /**h
     * Creates a new adventure and starts console exploration.
     *
     * @param args command-line arguments, currently unused
     */
    public static void main(String[] args) {
        Adventure adventure = AdventureFactory.createDefaultAdventure();

        try (Scanner scanner = new Scanner(System.in)) {
            new ExplorationConsole(adventure, scanner).play();
        }
    }
}