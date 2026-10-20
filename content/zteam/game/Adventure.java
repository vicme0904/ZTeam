package zteam.game;

import zteam.characters.enemies.necromancer;
import zteam.characters.enemies.orcBase;
import zteam.characters.enemies.skeletonBase;
import zteam.world.WorldMap;


/** Coordinates exploration, encounters, and the persistent player party. */
public class Adventure {

    /** The party shared by every encounter. */
    private final Party party;

    /** The map being explored. */
    private final WorldMap map;

    /** The current encounter, or null while exploring. */
    private Battle currentBattle;

    /**
     * Creates an adventure using an existing party and map.
     *
     * @param party the player's party
     * @param map the map to explore
     * @throws IllegalArgumentException if either argument is null
     *                                 or the party has no living members
     */
    public Adventure(Party party, WorldMap map) {
        if (party == null || map == null) {
            throw new IllegalArgumentException(
                    "The party and map are required."
            );
        }

        if (party.isDefeated()) {
            throw new IllegalArgumentException(
                    "The party must have at least one living member."
            );
        }

        this.party = party;
        this.map = map;

        if (map.hasEncounter()) {
            currentBattle = createEncounter();
        }
    }

    /**
     * Gets the party participating in the adventure.
     *
     * @return the persistent party
     */
    public Party getParty() {
        return party;
    }

    /**
     * Gets the current exploration map.
     *
     * @return the map
     */
    public WorldMap getMap() {
        return map;
    }

    /**
     * Gets the current encounter.
     *
     * @return the current battle, or null while exploring
     */
    public Battle getCurrentBattle() {
        return currentBattle;
    }

    /**
     * Checks whether the party has been defeated.
     *
     * @return true if no party members remain alive
     */
    public boolean isGameOver() {
        return party.isDefeated();
    }

    /**
     * Moves the party and creates an encounter when necessary.
     *
     * @param rowChange the change in row
     * @param columnChange the change in column
     * @return true if the party moved, false if the destination was blocked
     * @throws IllegalArgumentException if the movement is invalid
     * @throws IllegalStateException if the party is defeated
     *                               or an encounter is still active
     */
    public boolean move(int rowChange, int columnChange) {
        if (isGameOver()) {
            throw new IllegalStateException(
                    "A defeated party cannot explore."
            );
        }

        if (currentBattle != null) {
            throw new IllegalStateException(
                    "Finish the current encounter before moving."
            );
        }

        boolean moved = map.move(rowChange, columnChange);

        if (moved && map.hasEncounter()) {
            currentBattle = createEncounter();
        }

        return moved;
    }

    /**
     * Finishes a completed battle and clears its marker after a victory.
     * The party's health and mana are preserved.
     *
     * @throws IllegalStateException if there is no encounter
     *                               or the battle has not finished
     */
    public void finishBattle() {
        if (currentBattle == null) {
            throw new IllegalStateException(
                    "There is no active encounter."
            );
        }

        if (!currentBattle.isFinished()) {
            throw new IllegalStateException(
                    "The encounter is still in progress."
            );
        }

        if (!party.isDefeated()) {
            map.clearCurrentEncounter();
        }

        currentBattle = null;
    }

    /**
     * Creates the enemy group for a map encounter.
     *
     * @return a new battle using the persistent party
     */
    private Battle createEncounter() {
        Battle battle = new Battle(party);

        battle.addEnemy(new skeletonBase("Skeleton"));
        battle.addEnemy(new orcBase("Orc"));
        battle.addEnemy(new necromancer("Necromancer", battle));

        return battle;
    }

}
