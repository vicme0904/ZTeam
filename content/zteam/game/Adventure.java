package zteam.game;

import zteam.characters.GameCharacter;
import zteam.characters.enemies.eliteOrc;
import zteam.characters.enemies.necromancer;
import zteam.characters.enemies.orcBase;
import zteam.characters.enemies.skeletonArcher;
import zteam.characters.enemies.skeletonBase;
import zteam.characters.enemies.werebear;
import zteam.world.WorldMap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Coordinates the prison, the boss phase, and the persistent party. */
public class Adventure {

    /** Identifies the prison exploration phase. */
    public static final int PRISON_PHASE = 1;
    /** Identifies the final boss phase. */
    public static final int BOSS_PHASE = 2;

    private static final int MAX_ENEMIES_PER_ENCOUNTER = 3;

    private enum EnemyType {
        SKELETON, SKELETON_ARCHER, ORC, ELITE_ORC, WEREBEAR
    }

    private static final List<EnemyType> FIRST_PHASE_ENEMIES = List.of(
            EnemyType.SKELETON,
            EnemyType.SKELETON_ARCHER,
            EnemyType.ORC,
            EnemyType.ELITE_ORC,
            EnemyType.WEREBEAR
    );

    private final Party party;
    private final WorldMap bossMap;
    private final Random encounterRandom = new Random();
    private final Map<Integer, Battle> encounters = new HashMap<>();

    private WorldMap map;
    private Battle currentBattle;
    private int phase = PRISON_PHASE;
    private boolean completed;

    /**
     * Creates an adventure with one exploration map.
     *
     * @param party the persistent party
     * @param map the initial map
     */
    public Adventure(Party party, WorldMap map) {
        this(party, map, null);
    }

    /**
     * Creates an adventure with an optional second map for the boss.
     *
     * @param party the persistent party
     * @param map the prison map
     * @param bossMap the boss map, or null for a single map
     * @throws IllegalArgumentException if the party or maps are invalid
     */
    public Adventure(Party party, WorldMap map, WorldMap bossMap) {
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
        if (bossMap != null
                && (bossMap == map || countEncounters(bossMap) != 1)) {
            throw new IllegalArgumentException(
                    "The boss needs a separate map with exactly one encounter."
            );
        }

        this.party = party;
        this.map = map;
        this.bossMap = bossMap;

        prepareEncounters();

        if (map.hasEncounter()) {
            currentBattle = getCurrentTileEncounter();
        }
    }

    /** @return the persistent party */
    public Party getParty() {
        return party;
    }

    /** @return the current phase's map */
    public WorldMap getMap() {
        return map;
    }

    /** @return the active battle, or null during exploration */
    public Battle getCurrentBattle() {
        return currentBattle;
    }

    /** @return the current phase number */
    public int getPhase() {
        return phase;
    }

    /** @return the current phase's display name */
    public String getPhaseName() {
        return phase == PRISON_PHASE
                ? "Prison"
                : "Necromancer's Chamber";
    }

    /** @return whether the party has been defeated */
    public boolean isGameOver() {
        return party.isDefeated();
    }

    /** @return whether the boss battle was won */
    public boolean isCompleted() {
        return completed;
    }

    /** @return the encounter markers remaining on the current map */
    public int getRemainingEncounters() {
        return countEncounters(map);
    }

    /**
     * Moves the party, starts encounters, and handles the prison exit.
     *
     * @param rowChange the requested row change
     * @param columnChange the requested column change
     * @return whether the party moved
     * @throws IllegalArgumentException if the movement is invalid
     * @throws IllegalStateException if exploration is unavailable
     *                               or prison encounters still block the exit
     */
    public boolean move(int rowChange, int columnChange) {
        if (isGameOver()) {
            throw new IllegalStateException(
                    "A defeated party cannot explore."
            );
        }
        if (completed) {
            throw new IllegalStateException(
                    "The adventure is already complete."
            );
        }
        if (currentBattle != null) {
            throw new IllegalStateException(
                    "Finish the current encounter before moving."
            );
        }

        if (isPrisonExitMove(rowChange, columnChange)
                && getRemainingEncounters() > 0) {
            throw new IllegalStateException(
                    "Defeat all prison encounters before descending."
            );
        }

        boolean moved = map.move(rowChange, columnChange);
        if (!moved) {
            return false;
        }

        if (map.hasEncounter()) {
            currentBattle = getCurrentTileEncounter();
        } else if (phase == PRISON_PHASE && bossMap != null
                && map.getPlayerRow() == map.getHeight() - 1) {
            map = bossMap;
            phase = BOSS_PHASE;
            prepareEncounters();

            if (map.hasEncounter()) {
                currentBattle = getCurrentTileEncounter();
            }
        }

        return true;
    }

    /**
     * Updates roaming encounters only during prison exploration.
     */
    public void updateEncounters() {
        if (isGameOver() || completed || currentBattle != null
                || phase != PRISON_PHASE) {
            return;
        }

        map.moveEncounters();

        if (map.hasEncounter()) {
            currentBattle = getCurrentTileEncounter();
        }
    }

    /**
     * Finishes combat while preserving the party's health and mana.
     *
     * @throws IllegalStateException if there is no completed battle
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
            int identifier = map.getEncounterIdAt(
                    map.getPlayerRow(), map.getPlayerColumn()
            );
            map.clearCurrentEncounter();
            encounters.remove(identifier);

            if (phase == BOSS_PHASE) {
                completed = true;
            }
        }

        currentBattle = null;
    }

    /**
     * Gets an actual member of the group assigned to the encounter at a tile.
     *
     * @param row the tile row
     * @param column the tile column
     * @return the group's first enemy, or null when there is no encounter
     */
    public GameCharacter getEncounterRepresentative(int row, int column) {
        Battle encounter = encounters.get(map.getEncounterIdAt(row, column));

        if (encounter == null || encounter.getEnemies().isEmpty()) {
            return null;
        }

        return encounter.getEnemies().get(0);
    }

    private void prepareEncounters() {
        encounters.clear();

        for (int row = 0; row < map.getHeight(); row++) {
            for (int column = 0; column < map.getWidth(); column++) {
                if (map.getTileAt(row, column) != 'M') {
                    continue;
                }

                int identifier = map.getEncounterIdAt(row, column);
                if (identifier <= 0 || encounters.containsKey(identifier)) {
                    throw new IllegalStateException(
                            "Encounter identifiers must be positive and unique."
                    );
                }

                encounters.put(identifier, createEncounter());
            }
        }
    }

    private Battle getCurrentTileEncounter() {
        int identifier = map.getEncounterIdAt(
                map.getPlayerRow(), map.getPlayerColumn()
        );
        Battle encounter = encounters.get(identifier);

        if (encounter == null) {
            throw new IllegalStateException(
                    "No prepared encounter exists at this position."
            );
        }

        return encounter;
    }

    private boolean isPrisonExitMove(int rowChange, int columnChange) {
        int nextRow = map.getPlayerRow() + 1;

        return phase == PRISON_PHASE && bossMap != null
                && rowChange == 1 && columnChange == 0
                && nextRow == map.getHeight() - 1
                && map.isWalkable(nextRow, map.getPlayerColumn());
    }

    private static int countEncounters(WorldMap world) {
        int count = 0;

        for (int row = 0; row < world.getHeight(); row++) {
            for (int column = 0; column < world.getWidth(); column++) {
                if (world.getTileAt(row, column) == 'M') {
                    count++;
                }
            }
        }

        return count;
    }

    private Battle createEncounter() {
        Battle battle = new Battle(party);

        if (phase == BOSS_PHASE) {
            battle.addEnemy(new necromancer("Necromancer", battle));
            return battle;
        }

        int count = 1 + encounterRandom.nextInt(MAX_ENEMIES_PER_ENCOUNTER);

        for (int number = 1; number <= count; number++) {
            EnemyType type = FIRST_PHASE_ENEMIES.get(
                    encounterRandom.nextInt(FIRST_PHASE_ENEMIES.size())
            );
            battle.addEnemy(createEnemy(type, number));
        }

        return battle;
    }

    private GameCharacter createEnemy(EnemyType type, int number) {
        switch (type) {
            case SKELETON:
                return new skeletonBase("Skeleton " + number);
            case SKELETON_ARCHER:
                return new skeletonArcher("Skeleton Archer " + number);
            case ORC:
                return new orcBase("Orc " + number);
            case ELITE_ORC:
                return new eliteOrc("Elite Orc " + number);
            case WEREBEAR:
                return new werebear("Werebear " + number);
            default:
                throw new IllegalArgumentException(
                        "Unsupported enemy type: " + type
                );
        }
    }
}

