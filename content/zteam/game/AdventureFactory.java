package zteam.game;


import zteam.characters.player.archer;
import zteam.characters.player.priest;
import zteam.characters.player.warrior;
import zteam.characters.player.wizard;
import zteam.world.WorldMap;

/**
 * Creates adventures using the default party and map configuration.
 */
public final class AdventureFactory {

    /**
     * Prevents instantiation of this factory.
     */
    private AdventureFactory() {
    }

    /**
     * Creates an adventure with a fresh party and world map.
     *
     * @return a new adventure ready for exploration
     */
    public static Adventure createDefaultAdventure() {
        Party party = new Party();

        party.addMember(new warrior("Warrior"));
        party.addMember(new archer("Archer"));
        party.addMember(new wizard("Mage"));
        party.addMember(new priest("Priest"));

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

// The encounter in the guard room.
        map.addEncounterArea(1, 7, 3, 14);

// The encounter in the lower room.
        map.addEncounterArea(6, 1, 8, 14);

        return new Adventure(party, map);
    }
}