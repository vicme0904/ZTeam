package zteam.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Stores terrain, party position, and stable identifiers for roaming encounters. */
public class WorldMap {

    private static final int[][] DIRECTIONS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    private final char[][] tiles;
    private final int[][] encounterIds;
    private final List<EncounterArea> encounterAreas = new ArrayList<>();
    private final Random movementRandom = new Random();

    private int playerRow;
    private int playerColumn;

    /**
     * Creates a rectangular map and assigns an identifier to each M marker.
     *
     * @param layout rows containing '.', '#', or 'M'
     * @param startRow the party's initial row
     * @param startColumn the party's initial column
     * @throws IllegalArgumentException if the map or starting position is invalid
     */
    public WorldMap(String[] layout, int startRow, int startColumn) {
        if (layout == null || layout.length == 0
                || layout[0] == null || layout[0].isEmpty()) {
            throw new IllegalArgumentException(
                    "The map must have at least one row and column."
            );
        }

        int width = layout[0].length();
        tiles = new char[layout.length][width];
        encounterIds = new int[layout.length][width];
        int nextEncounterId = 1;

        for (int row = 0; row < layout.length; row++) {
            if (layout[row] == null || layout[row].length() != width) {
                throw new IllegalArgumentException(
                        "All map rows must have the same length."
                );
            }

            for (int column = 0; column < width; column++) {
                char tile = layout[row].charAt(column);

                if (tile != '.' && tile != '#' && tile != 'M') {
                    throw new IllegalArgumentException(
                            "Map tiles must be '.', '#', or 'M'."
                    );
                }

                tiles[row][column] = tile;

                if (tile == 'M') {
                    encounterIds[row][column] = nextEncounterId++;
                }
            }
        }

        if (!isWalkable(startRow, startColumn)
                || tiles[startRow][startColumn] != '.') {
            throw new IllegalArgumentException(
                    "The party must start on an empty path."
            );
        }

        playerRow = startRow;
        playerColumn = startColumn;
    }

    /** @return the number of map rows */
    public int getHeight() {
        return tiles.length;
    }

    /** @return the number of map columns */
    public int getWidth() {
        return tiles[0].length;
    }

    /** @return the party's current row */
    public int getPlayerRow() {
        return playerRow;
    }

    /** @return the party's current column */
    public int getPlayerColumn() {
        return playerColumn;
    }

    /**
     * Gets a terrain tile or encounter marker.
     *
     * @param row the tile row
     * @param column the tile column
     * @return the symbol stored at the position
     * @throws IllegalArgumentException if the position is outside the map
     */
    public char getTileAt(int row, int column) {
        checkPosition(row, column);
        return tiles[row][column];
    }

    /**
     * Gets the identifier that follows an encounter as it moves.
     *
     * @param row the tile row
     * @param column the tile column
     * @return a positive identifier, or zero when no encounter occupies the tile
     * @throws IllegalArgumentException if the position is outside the map
     */
    public int getEncounterIdAt(int row, int column) {
        checkPosition(row, column);
        return encounterIds[row][column];
    }

    /**
     * Checks whether a position can be entered.
     *
     * @param row the destination row
     * @param column the destination column
     * @return whether the position is a path or encounter inside the map
     */
    public boolean isWalkable(int row, int column) {
        return isInside(row, column) && tiles[row][column] != '#';
    }

    /**
     * Moves the party one cardinal step.
     *
     * @param rowChange the requested row change
     * @param columnChange the requested column change
     * @return whether the party moved
     * @throws IllegalArgumentException if the movement is not one cardinal step
     */
    public boolean move(int rowChange, int columnChange) {
        boolean verticalMove =
                (rowChange == -1 || rowChange == 1) && columnChange == 0;
        boolean horizontalMove =
                rowChange == 0 && (columnChange == -1 || columnChange == 1);

        if (!verticalMove && !horizontalMove) {
            throw new IllegalArgumentException(
                    "Movement must be one tile horizontally or vertically."
            );
        }

        int nextRow = playerRow + rowChange;
        int nextColumn = playerColumn + columnChange;

        if (!isWalkable(nextRow, nextColumn)) {
            return false;
        }

        playerRow = nextRow;
        playerColumn = nextColumn;
        return true;
    }

    /** @return whether the party is touching an encounter */
    public boolean hasEncounter() {
        return tiles[playerRow][playerColumn] == 'M';
    }

    /**
     * Removes the encounter at the party's position.
     *
     * @throws IllegalStateException if the current position has no encounter
     */
    public void clearCurrentEncounter() {
        if (!hasEncounter()) {
            throw new IllegalStateException(
                    "There is no encounter at this position."
            );
        }

        tiles[playerRow][playerColumn] = '.';
        encounterIds[playerRow][playerColumn] = 0;
    }

    /**
     * Registers a room containing exactly one roaming encounter.
     * Bounds are inclusive and areas cannot overlap.
     *
     * @param firstRow the first row
     * @param firstColumn the first column
     * @param lastRow the last row
     * @param lastColumn the last column
     * @throws IllegalArgumentException if the bounds, overlap, or marker count is invalid
     */
    public void addEncounterArea(
            int firstRow, int firstColumn, int lastRow, int lastColumn
    ) {
        if (!isInside(firstRow, firstColumn)
                || !isInside(lastRow, lastColumn)
                || firstRow > lastRow || firstColumn > lastColumn) {
            throw new IllegalArgumentException(
                    "The encounter area bounds are invalid."
            );
        }

        EncounterArea area = new EncounterArea(
                firstRow, firstColumn, lastRow, lastColumn
        );

        for (EncounterArea existing : encounterAreas) {
            if (area.overlaps(existing)) {
                throw new IllegalArgumentException(
                        "Encounter areas cannot overlap."
                );
            }
        }

        int count = 0;
        for (int row = firstRow; row <= lastRow; row++) {
            for (int column = firstColumn; column <= lastColumn; column++) {
                if (tiles[row][column] == 'M') {
                    count++;
                }
            }
        }

        if (count != 1) {
            throw new IllegalArgumentException(
                    "An encounter area must initially contain exactly one M."
            );
        }

        encounterAreas.add(area);
    }

    /** Moves encounters within their rooms and stops on contact with the party. */
    public void moveEncounters() {
        if (hasEncounter()) {
            return;
        }

        for (EncounterArea area : encounterAreas) {
            moveEncounter(area);

            if (hasEncounter()) {
                return;
            }
        }
    }

    private void moveEncounter(EncounterArea area) {
        int[] position = findEncounter(area);

        if (position == null) {
            return;
        }

        List<int[]> destinations = new ArrayList<>();
        for (int[] direction : DIRECTIONS) {
            int nextRow = position[0] + direction[0];
            int nextColumn = position[1] + direction[1];

            if (area.contains(nextRow, nextColumn)
                    && tiles[nextRow][nextColumn] == '.') {
                destinations.add(new int[]{nextRow, nextColumn});
            }
        }

        if (destinations.isEmpty()) {
            return;
        }

        int[] destination = destinations.get(
                movementRandom.nextInt(destinations.size())
        );
        int identifier = encounterIds[position[0]][position[1]];

        tiles[position[0]][position[1]] = '.';
        encounterIds[position[0]][position[1]] = 0;

        tiles[destination[0]][destination[1]] = 'M';
        encounterIds[destination[0]][destination[1]] = identifier;
    }

    private int[] findEncounter(EncounterArea area) {
        for (int row = area.firstRow; row <= area.lastRow; row++) {
            for (int column = area.firstColumn; column <= area.lastColumn; column++) {
                if (tiles[row][column] == 'M') {
                    return new int[]{row, column};
                }
            }
        }

        return null;
    }

    private void checkPosition(int row, int column) {
        if (!isInside(row, column)) {
            throw new IllegalArgumentException(
                    "The position is outside the map."
            );
        }
    }

    private boolean isInside(int row, int column) {
        return row >= 0 && row < getHeight()
                && column >= 0 && column < getWidth();
    }

    private static final class EncounterArea {

        private final int firstRow;
        private final int firstColumn;
        private final int lastRow;
        private final int lastColumn;

        private EncounterArea(
                int firstRow, int firstColumn, int lastRow, int lastColumn
        ) {
            this.firstRow = firstRow;
            this.firstColumn = firstColumn;
            this.lastRow = lastRow;
            this.lastColumn = lastColumn;
        }

        private boolean contains(int row, int column) {
            return row >= firstRow && row <= lastRow
                    && column >= firstColumn && column <= lastColumn;
        }

        private boolean overlaps(EncounterArea other) {
            return firstRow <= other.lastRow
                    && lastRow >= other.firstRow
                    && firstColumn <= other.lastColumn
                    && lastColumn >= other.firstColumn;
        }
    }
}
