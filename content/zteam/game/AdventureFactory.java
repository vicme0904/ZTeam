package zteam.game;

import zteam.characters.player.archer;
import zteam.characters.player.priest;
import zteam.characters.player.warrior;
import zteam.characters.player.wizard;
import zteam.world.WorldMap;

/** Creates the party and the two dungeon phases. */
public final class AdventureFactory {

    private AdventureFactory() {
    }

    /** @return a new adventure with full resources and fresh encounters */
    public static Adventure createDefaultAdventure() {
        Party party = new Party();
        party.addMember(new warrior("Warrior"));
        party.addMember(new archer("Archer"));
        party.addMember(new wizard("Mage"));
        party.addMember(new priest("Priest"));

        return new Adventure(party, createPrisonMap(), createBossMap());
    }

    private static WorldMap createPrisonMap() {
        String[] layout = {
                "################",
                "#....##........#",
                "#......M.......#",
                "#....##........#",
                "##########.#####",
                "##########.#####",
                "#.........M....#",
                "#..............#",
                "#..............#",
                "##########.#####"
        };

        WorldMap map = new WorldMap(layout, 2, 2);
        map.addEncounterArea(1, 7, 3, 14);
        map.addEncounterArea(6, 1, 8, 14);

        return map;
    }

    private static WorldMap createBossMap() {
        String[] layout = {
                "################",
                "##............##",
                "##..##....##..##",
                "##.....M......##",
                "##..##....##..##",
                "##............##",
                "######....######",
                "#######.########",
                "#######.########",
                "#######.########"
        };

        return new WorldMap(layout, 8, 7);
    }
}
