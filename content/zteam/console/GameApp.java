package zteam.console;

import zteam.characters.player.*;
import zteam.characters.enemies.*;
import zteam.game.*;

import java.util.Scanner;
import zteam.game.Adventure;
import zteam.world.WorldMap;

/** The beginning */
public class GameApp {

    /**
     * Creates a fresh party and starts an interactive battle.
     * @param args command-line arguments, currently unused
     */
    public static void main(String[] args) {
        Party party = new Party();

        party.addMember(new warrior("Warrior"));
        party.addMember(new archer("Archer"));
        party.addMember(new wizard("Mage"));
        party.addMember(new priest("Priest"));

        String[] layout = {
                "############",
                "#....#.....#",
                "#.##.#.M...#",
                "#....#.....#",
                "#.##...##..#",
                "#....M.....#",
                "############"
        };

        WorldMap map = new WorldMap(layout, 1, 1);
        Adventure adventure = new Adventure(party, map);

        try (Scanner scanner = new Scanner(System.in)) {
            new ExplorationConsole(adventure, scanner).play();
        }
    }
}
