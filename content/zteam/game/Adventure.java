package zteam.game;

import zteam.characters.GameCharacter;
import zteam.characters.enemies.eliteOrc;
import zteam.characters.enemies.orcBase;
import zteam.characters.enemies.skeletonArcher;
import zteam.characters.enemies.skeletonBase;
import zteam.characters.enemies.werebear;
import zteam.world.WorldMap;

import java.util.List;
import java.util.Random;

/**
 * Coordinates exploration, randomized encounters,
 * and the persistent player party.
 */
public class Adventure {

    /** The maximum number of enemies generated for one encounter. */
    private static final int MAX_ENEMIES_PER_ENCOUNTER = 3;

    /** Enemy types supported by the encounter generator. */
    private enum EnemyType {
        SKELETON,
        SKELETON_ARCHER,
        ORC,
        ELITE_ORC,
        WEREBEAR
    }

    /** The enemy types permitted in the first phase. */
    private static final List<EnemyType> FIRST_PHASE_ENEMIES =
            List.of(
                    EnemyType.SKELETON,
                    EnemyType.SKELETON_ARCHER,
                    EnemyType.ORC,
                    EnemyType.ELITE_ORC,
                    EnemyType.WEREBEAR
            );

    /** The party shared by every encounter. */
    private final Party party;

    /** The map being explored. */
    private final WorldMap map;

    /** Generates encounter sizes and enemy selections. */
    private final Random encounterRandom = new Random();

    /** The current encounter, or null while exploring. */
    private Battle currentBattle;

    /**
     * Creates an adventure using an existing party and map.
     *
     * @param party the player's party
     * @param map the map to explore
     * @throws IllegalArgumentException if either argument is null
     *                                  or the party has no living members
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
     * Moves the party and creates an encounter at a map marker.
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
     * Updates roaming encounters and starts combat on contact.
     * Movement pauses during battles and after the party is defeated.
     */
    public void updateEncounters() {
        if (isGameOver() || currentBattle != null) {
            return;
        }

        map.moveEncounters();

        if (map.hasEncounter()) {
            currentBattle = createEncounter();
        }
    }
    /**
     * Creates a group of one to three randomly selected enemies.
     * Each selection creates a new enemy; repeated types are allowed.
     *
     * @return a new battle using the persistent party
     */
    private Battle createEncounter() {
        Battle battle = new Battle(party);

        int enemyCount =
                1 + encounterRandom.nextInt(
                        MAX_ENEMIES_PER_ENCOUNTER
                );

        for (int number = 1; number <= enemyCount; number++) {
            int typeIndex =
                    encounterRandom.nextInt(
                            FIRST_PHASE_ENEMIES.size()
                    );

            EnemyType type =
                    FIRST_PHASE_ENEMIES.get(typeIndex);

            battle.addEnemy(createEnemy(type, number));
        }

        return battle;
    }

    /**
     * Creates a fresh enemy with a numbered display name.
     *
     * @param type the selected enemy type
     * @param number the enemy's position in the encounter
     * @return the new enemy
     * @throws IllegalArgumentException if the enemy type is unsupported
     */
    private GameCharacter createEnemy(
            EnemyType type,
            int number
    ) {
        switch (type) {
            case SKELETON:
                return new skeletonBase(
                        "Skeleton " + number
                );

            case SKELETON_ARCHER:
                return new skeletonArcher(
                        "Skeleton Archer " + number
                );

            case ORC:
                return new orcBase(
                        "Orc " + number
                );

            case ELITE_ORC:
                return new eliteOrc(
                        "Elite Orc " + number
                );

            case WEREBEAR:
                return new werebear(
                        "Werebear " + number
                );

            default:
                throw new IllegalArgumentException(
                        "Unsupported enemy type: " + type
                );
        }
    }
}