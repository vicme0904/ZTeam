package zteam.gui.view;

import zteam.characters.GameCharacter;
import zteam.gui.assets.ImageLoader;
import zteam.gui.assets.SpriteSheets;
import zteam.world.WorldMap;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * Displays dungeon rooms, decorations, encounters, and the animated player.
 */
public class MapPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int SOURCE_TILE_SIZE = 16;
    private static final int TILE_SIZE = 64;
    private static final int CHARACTER_FRAME_SIZE = 100;
    private static final int CHARACTER_SCALE = 3;
    private static final int CHARACTER_BASELINE = 60;
    private static final int ANIMATION_DELAY_MS = 120;
    private static final int WALK_TICKS_AFTER_MOVE = 3;
    private static final Color BACKGROUND = new Color(24, 17, 26);
    private static final Color ENEMY_COLOR = new Color(180, 45, 45);

    private final WorldMap map;
    private final BufferedImage[] floorTiles;
    private final BufferedImage northWall;
    private final BufferedImage southWall;
    private final BufferedImage westWall;
    private final BufferedImage eastWall;
    private final BufferedImage northWestCorner;
    private final BufferedImage northEastCorner;
    private final BufferedImage southWestCorner;
    private final BufferedImage southEastCorner;
    private final BufferedImage innerCorner;
    private final BufferedImage torch;
    private final BufferedImage bones;
    private final BufferedImage rubble;
    private final BufferedImage stairs;
    private final BufferedImage[] chains;

    private final SpriteSheets playerIdle;
    private final SpriteSheets playerWalk;
    private final Timer animationTimer;
    private final Map<String, SpriteSheets> encounterSprites;
    private BiFunction<Integer, Integer, GameCharacter> encounterPreviewProvider;
    private long encounterAnimationTick;

    private int playerFrameIndex;
    private int walkTicksRemaining;
    private int previousPlayerColumn;
    private boolean facingLeft;

    /**
     * Loads the dungeon tiles and prepares player and encounter animations.
     *
     * @param map the world map to display
     * @throws IllegalArgumentException if the map is null
     */
    public MapPanel(WorldMap map) {
        if (map == null) {
            throw new IllegalArgumentException("The map cannot be null.");
        }

        this.map = map;
        previousPlayerColumn = map.getPlayerColumn();

        BufferedImage atlas = ImageLoader.load(
                "/assets/tiles/Dungeon_Tileset.png"
        );

        floorTiles = new BufferedImage[]{
                tile(atlas, 6, 1),
                tile(atlas, 7, 1),
                tile(atlas, 8, 1),
                tile(atlas, 9, 1)
        };

        northWall = tile(atlas, 2, 0);
        southWall = tile(atlas, 2, 4);
        westWall = tile(atlas, 0, 1);
        eastWall = tile(atlas, 5, 1);

        northWestCorner = tile(atlas, 0, 0);
        northEastCorner = tile(atlas, 5, 0);
        southWestCorner = tile(atlas, 0, 4);
        southEastCorner = tile(atlas, 5, 4);
        innerCorner = tile(atlas, 3, 5);

        torch = tile(atlas, 0, 9);
        bones = tile(atlas, 7, 7);
        rubble = tile(atlas, 9, 5);
        stairs = tile(atlas, 9, 3);
        chains = new BufferedImage[]{
                tile(atlas, 5, 7),
                tile(atlas, 6, 7)
        };

        playerIdle = new SpriteSheets(
                "/assets/characters/player/warrior/Soldier_Idle.png",
                CHARACTER_FRAME_SIZE,
                CHARACTER_FRAME_SIZE
        );

        playerWalk = new SpriteSheets(
                "/assets/characters/player/warrior/Soldier_Walk.png",
                CHARACTER_FRAME_SIZE,
                CHARACTER_FRAME_SIZE
        );

        encounterSprites = Map.of(
                "skeletonBase", enemySheet("skeletonBase/Skeleton_Idle.png"),
                "skeletonArcher", enemySheet("skeletonArcher/Skeleton Archer_Idle.png"),
                "orcBase", enemySheet("orcBase/Orc_Idle.png"),
                "eliteOrc", enemySheet("eliteOrc/Elite Orc_Idle.png"),
                "werebear", enemySheet("werebear/Werebear_Idle.png")
        );

        animationTimer = new Timer(
                ANIMATION_DELAY_MS, event -> updateAnimation()
        );

        setPreferredSize(new Dimension(
                map.getWidth() * TILE_SIZE,
                map.getHeight() * TILE_SIZE
        ));
        setBackground(BACKGROUND);
        setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
    }

    /**
     * Supplies the actual enemy represented by each roaming encounter.
     *
     * @param provider the model lookup, or null for the default marker
     */
    public void setEncounterPreviewProvider(
            BiFunction<Integer, Integer, GameCharacter> provider
    ) {
        encounterPreviewProvider = provider;
        repaint();
    }

    /**
     * Plays the walking animation after a successful model movement.
     */
    public void playWalkAnimation() {
        int currentColumn = map.getPlayerColumn();

        if (currentColumn != previousPlayerColumn) {
            facingLeft = currentColumn < previousPlayerColumn;
        }
        previousPlayerColumn = currentColumn;

        if (walkTicksRemaining == 0) {
            playerFrameIndex = 0;
        }

        walkTicksRemaining = WALK_TICKS_AFTER_MOVE;
        repaint();
    }

    /** Starts animation when the map joins the window. */
    @Override
    public void addNotify() {
        super.addNotify();
        animationTimer.start();
    }

    /** Stops and resets animation when the map leaves the window. */
    @Override
    public void removeNotify() {
        animationTimer.stop();
        walkTicksRemaining = 0;
        playerFrameIndex = 0;
        encounterAnimationTick = 0;
        super.removeNotify();
    }

    /**
     * Draws the dungeon, encounter sprites, and the current player frame.
     *
     * @param graphics the graphics context supplied by Swing
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();

        try {
            g.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
            );
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int offsetX = (getWidth() - map.getWidth() * TILE_SIZE) / 2;
            int offsetY = (getHeight() - map.getHeight() * TILE_SIZE) / 2;

            for (int row = 0; row < map.getHeight(); row++) {
                for (int column = 0; column < map.getWidth(); column++) {
                    int x = offsetX + column * TILE_SIZE;
                    int y = offsetY + row * TILE_SIZE;
                    drawTile(g, row, column, x, y);
                }
            }

            for (int row = 0; row < map.getHeight(); row++) {
                for (int column = 0; column < map.getWidth(); column++) {
                    if (map.getTileAt(row, column) == 'M') {
                        drawEncounter(
                                g, row, column,
                                offsetX + column * TILE_SIZE,
                                offsetY + row * TILE_SIZE
                        );
                    }
                }

                if (row == map.getPlayerRow()) {
                    drawPlayer(
                            g,
                            offsetX + map.getPlayerColumn() * TILE_SIZE,
                            offsetY + row * TILE_SIZE
                    );
                }
            }
        } finally {
            g.dispose();
        }
    }

    private static BufferedImage tile(
            BufferedImage atlas, int column, int row
    ) {
        return atlas.getSubimage(
                column * SOURCE_TILE_SIZE,
                row * SOURCE_TILE_SIZE,
                SOURCE_TILE_SIZE,
                SOURCE_TILE_SIZE
        );
    }

    private boolean isFloor(int row, int column) {
        return row >= 0 && row < map.getHeight()
                && column >= 0 && column < map.getWidth()
                && map.getTileAt(row, column) != '#';
    }

    private void drawTile(
            Graphics2D g, int row, int column, int x, int y
    ) {
        if (!isFloor(row, column)) {
            drawWall(g, row, column, x, y);
            return;
        }

        drawFloor(g, row, column, x, y);

        if (row + 1 < map.getHeight() && column > 0
                && !isFloor(row + 1, column)
                && !isFloor(row, column - 1)) {
            drawImage(g, bones, x, y);
        }

        if (row % 4 == 3 && column % 3 == 0
                && map.getTileAt(row, column) == '.') {
            drawImage(g, rubble, x, y);
        }

        if (row == map.getHeight() - 1) {
            drawImage(g, stairs, x, y);
        }
    }

    private void drawFloor(
            Graphics2D g, int row, int column, int x, int y
    ) {
        int variant = Math.floorMod(row * 31 + column * 17, floorTiles.length);
        drawImage(g, floorTiles[variant], x, y);
    }

    private void drawWall(
            Graphics2D g, int row, int column, int x, int y
    ) {
        boolean above = isFloor(row - 1, column);
        boolean below = isFloor(row + 1, column);
        boolean left = isFloor(row, column - 1);
        boolean right = isFloor(row, column + 1);

        if ((above != below) && (left != right)) {
            g.drawImage(
                    innerCorner,
                    left ? x + TILE_SIZE : x,
                    below ? y + TILE_SIZE : y,
                    left ? -TILE_SIZE : TILE_SIZE,
                    below ? -TILE_SIZE : TILE_SIZE,
                    null
            );
            return;
        }

        BufferedImage wall = null;

        if (below) {
            wall = northWall;
        } else if (above) {
            wall = southWall;
        } else if (right) {
            wall = westWall;
        } else if (left) {
            wall = eastWall;
        } else if (isFloor(row + 1, column + 1)) {
            wall = northWestCorner;
        } else if (isFloor(row + 1, column - 1)) {
            wall = northEastCorner;
        } else if (isFloor(row - 1, column + 1)) {
            wall = southWestCorner;
        } else if (isFloor(row - 1, column - 1)) {
            wall = southEastCorner;
        }

        if (wall != null) {
            drawImage(g, wall, x, y);
        }

        if (below && !above && !left && !right) {
            if (column % 4 == 2) {
                drawImage(g, torch, x, y);
            } else if (column % 4 == 0) {
                int variant = (column / 4) % chains.length;
                drawImage(g, chains[variant], x, y);
            }
        }
    }

    private void drawImage(
            Graphics2D g, BufferedImage image, int x, int y
    ) {
        g.drawImage(image, x, y, TILE_SIZE, TILE_SIZE, null);
    }

    private void updateAnimation() {
        encounterAnimationTick++;
        SpriteSheets animation =
                walkTicksRemaining > 0 ? playerWalk : playerIdle;

        playerFrameIndex =
                (playerFrameIndex + 1) % animation.getFrameCount();

        if (walkTicksRemaining > 0) {
            walkTicksRemaining--;
            if (walkTicksRemaining == 0) {
                playerFrameIndex = 0;
            }
        }
        repaint();
    }

    private void drawPlayer(Graphics2D g, int x, int y) {
        SpriteSheets animation =
                walkTicksRemaining > 0 ? playerWalk : playerIdle;
        BufferedImage sprite = animation.getFrame(playerFrameIndex);

        int width = sprite.getWidth() * CHARACTER_SCALE;
        int height = sprite.getHeight() * CHARACTER_SCALE;
        int drawX = x + TILE_SIZE / 2 - width / 2;
        int drawY = y + TILE_SIZE
                - CHARACTER_BASELINE * CHARACTER_SCALE;

        g.drawImage(
                sprite,
                facingLeft ? drawX + width : drawX,
                drawY,
                facingLeft ? -width : width,
                height,
                null
        );
    }

    private static SpriteSheets enemySheet(String relativePath) {
        return new SpriteSheets(
                "/assets/characters/enemies/" + relativePath,
                CHARACTER_FRAME_SIZE, CHARACTER_FRAME_SIZE
        );
    }

    private void drawEncounter(
            Graphics2D g, int row, int column, int x, int y
    ) {
        GameCharacter enemy = encounterPreviewProvider == null
                ? null : encounterPreviewProvider.apply(row, column);

        SpriteSheets sprites = enemy == null ? null : encounterSprite(enemy);

        if (sprites == null) {
            drawMarker(g, x, y);
            return;
        }

        int index = (int) (
                encounterAnimationTick % sprites.getFrameCount()
        );
        BufferedImage sprite = sprites.getFrame(index);
        int width = sprite.getWidth() * CHARACTER_SCALE;
        int height = sprite.getHeight() * CHARACTER_SCALE;
        int drawX = x + TILE_SIZE / 2 - width / 2;
        int drawY = y + TILE_SIZE
                - CHARACTER_BASELINE * CHARACTER_SCALE;

        g.drawImage(
                sprite, drawX + width, drawY,
                -width, height, null
        );
    }

    private SpriteSheets encounterSprite(GameCharacter enemy) {
        Class<?> type = enemy.getClass();

        while (type != null) {
            SpriteSheets sprites = encounterSprites.get(type.getSimpleName());
            if (sprites != null) {
                return sprites;
            }
            type = type.getSuperclass();
        }

        return null;
    }

    /**
     * Draws an encounter marker that specialized maps may replace.
     *
     * @param g the graphics context
     * @param x the tile's horizontal position
     * @param y the tile's vertical position
     */
    protected void drawMarker(Graphics2D g, int x, int y) {
        int padding = TILE_SIZE / 4;
        int diameter = TILE_SIZE / 2;

        g.setColor(ENEMY_COLOR);
        g.fillOval(x + padding, y + padding, diameter, diameter);

        FontMetrics metrics = g.getFontMetrics();
        g.setColor(Color.WHITE);
        g.drawString(
                "M",
                x + (TILE_SIZE - metrics.stringWidth("M")) / 2,
                y + (TILE_SIZE - metrics.getHeight()) / 2
                        + metrics.getAscent()
        );
    }
}
