package zteam.world;


/**
 * Stores the map, the party's position, and encounter markers.
 * A dot represents a path, a hash represents an obstacle,
 * and M represents an enemy encounter.
 */
public class WorldMap {

        /** The terrain and encounter markers. */
        private final char[][] tiles;

        /** The row occupied by the party. */
        private int playerRow;

        /** The column occupied by the party. */
        private int playerColumn;

        /**
         * Creates a map with an initial position for the party.
         * @param layout the rectangular map containing '.', '#', or 'M'
         * @param startRow the initial row, starting at zero
         * @param startColumn the initial column, starting at zero
         * @throws IllegalArgumentException if the layout is invalid
         *                                 or the starting tile is not an empty path
         */
        public WorldMap(String[] layout, int startRow, int startColumn) {
            if (layout == null || layout.length == 0
                    || layout[0] == null || layout[0].isEmpty()) {
                throw new IllegalArgumentException("The map must have at least one row and column.");
            }

            int width = layout[0].length();
            tiles = new char[layout.length][width];

            for (int row = 0; row < layout.length; row++) {
                if (layout[row] == null || layout[row].length() != width) {
                    throw new IllegalArgumentException("All map rows must have the same length.");
                }

                for (int column = 0; column < width; column++) {
                    char tile = layout[row].charAt(column);

                    if (tile != '.' && tile != '#' && tile != 'M') {
                        throw new IllegalArgumentException("Map tiles must be '.', '#', or 'M'.");
                    }

                    tiles[row][column] = tile;
                }
            }

            if (!isWalkable(startRow, startColumn)
                    || tiles[startRow][startColumn] != '.') {
                throw new IllegalArgumentException("The party must start on an empty path.");
            }

            playerRow = startRow;
            playerColumn = startColumn;
        }

        /**
         * Gets the number of map rows.
         * @return the map height
         */
        public int getHeight() {
            return tiles.length;
        }

        /**
         * Gets the number of map columns.
         * @return the map width
         */
        public int getWidth() {
            return tiles[0].length;
        }

        /**
         * Gets the party's current row.
         * @return the current row
         */
        public int getPlayerRow() {
            return playerRow;
        }

        /**
         * Gets the party's current column.
         * @return the current column
         */
        public int getPlayerColumn() {
            return playerColumn;
        }

        /**
         * Gets a terrain tile or encounter marker.
         * @param row the tile's row
         * @param column the tile's column
         * @return the symbol stored at the position
         * @throws IllegalArgumentException if the position is outside the map
         */
        public char getTileAt(int row, int column) {
            if (!isInside(row, column)) {
                throw new IllegalArgumentException("The position is outside the map.");
            }

            return tiles[row][column];
        }

        /**
         * Checks whether a position can be entered.
         * @param row the destination row
         * @param column the destination column
         * @return true for a path or encounter inside the map
         */
        public boolean isWalkable(int row, int column) {
            return isInside(row, column) && tiles[row][column] != '#';
        }

        /**
         * Moves the party one tile horizontally or vertically.
         * A blocked move preserves the current position.
         * @param rowChange minus one for up, one for down, or zero
         * @param columnChange minus one for left, one for right, or zero
         * @return true if the party moved, false if the destination was blocked
         * @throws IllegalArgumentException if the change is not one cardinal step
         */
        public boolean move(int rowChange, int columnChange) {
            boolean verticalMove =
                    (rowChange == -1 || rowChange == 1)
                            && columnChange == 0;

            boolean horizontalMove =
                    rowChange == 0
                            && (columnChange == -1 || columnChange == 1);

            if (!verticalMove && !horizontalMove) {
                throw new IllegalArgumentException("Movement must be one tile horizontally or vertically.");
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

        /**
         * Checks whether the party is standing on an encounter marker.
         * @return true if the current tile contains an encounter
         */
        public boolean hasEncounter() {
            return tiles[playerRow][playerColumn] == 'M';
        }

        /**
         * Removes the encounter at the party's current position.
         * The exploration controller should call this after a victory.
         * @throws IllegalStateException if there is no current encounter
         */
        public void clearCurrentEncounter() {
            if (!hasEncounter()) {
                throw new IllegalStateException("There is no encounter at this position.");
            }

            tiles[playerRow][playerColumn] = '.';
        }

        /**
         * Checks whether coordinates belong to the map.
         * @param row the row to check
         * @param column the column to check
         * @return true if both coordinates are inside the map
         */
        private boolean isInside(int row, int column) {
            return row >= 0 && row < getHeight()
                    && column >= 0 && column < getWidth();
        }
}
