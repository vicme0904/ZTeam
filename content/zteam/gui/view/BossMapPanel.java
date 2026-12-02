package zteam.gui.view;

import zteam.gui.assets.SpriteSheets;
import zteam.world.WorldMap;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/** Displays the boss as an animated Necromancer instead of an M marker. */
public class BossMapPanel extends MapPanel {

    private static final long serialVersionUID = 1L;
    private static final int TILE_SIZE = 64;
    private static final int SCALE = 3;

    private final SpriteSheets bossIdle;
    private final long animationStart = System.nanoTime();

    /**
     * Creates the boss chamber view.
     *
     * @param map the boss map
     */
    public BossMapPanel(WorldMap map) {
        super(map);

        bossIdle = new SpriteSheets(
                "/assets/characters/enemies/necromancer/Necromancer_Idle.png",
                100, 100
        );
    }

    /**
     * Draws the boss at its encounter tile.
     *
     * @param graphics the graphics context
     * @param x the tile's horizontal position
     * @param y the tile's vertical position
     */
    @Override
    protected void drawMarker(Graphics2D graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();

        try {
            long elapsed = System.nanoTime() - animationStart;
            int index = (int) (
                    (elapsed / 120_000_000L) % bossIdle.getFrameCount()
            );
            BufferedImage sprite = bossIdle.getFrame(index);

            int width = sprite.getWidth() * SCALE;
            int height = sprite.getHeight() * SCALE;
            int drawX = x + TILE_SIZE / 2 - width / 2;
            int drawY = y + TILE_SIZE - 60 * SCALE;

            g.drawImage(
                    sprite, drawX + width, drawY,
                    -width, height, null
            );

        } finally {
            g.dispose();
        }
    }
}
