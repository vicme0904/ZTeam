package zteam.gui.assets;

import java.awt.image.BufferedImage;

/**
 * Loads and separates a sprite sheet into equally sized frames.
 */
public final class SpriteSheets {

    /** The frames stored in row-major order. */
    private final BufferedImage[] frames;

    /**
     * Loads a sprite sheet and extracts its frame cells.
     *
     * @param resourcePath the absolute classpath image path
     * @param frameWidth the width of each frame in pixels
     * @param frameHeight the height of each frame in pixels
     * @throws IllegalArgumentException if the dimensions or path are invalid
     * @throws IllegalStateException if the image cannot be loaded
     */
    public SpriteSheets (
            String resourcePath,
            int frameWidth,
            int frameHeight
    ) {
        if (frameWidth <= 0 || frameHeight <= 0) {
            throw new IllegalArgumentException("Frame dimensions must be greater than zero.");
        }

        BufferedImage image = ImageLoader.load(resourcePath);

        if (image.getWidth() % frameWidth != 0
                || image.getHeight() % frameHeight != 0) {
            throw new IllegalArgumentException("The image dimensions must be multiples of the frame size.");
        }

        int columns = image.getWidth() / frameWidth;
        int rows = image.getHeight() / frameHeight;

        frames = new BufferedImage[columns * rows];

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int index = row * columns + column;

                frames[index] = image.getSubimage(
                        column * frameWidth,
                        row * frameHeight,
                        frameWidth,
                        frameHeight
                );
            }
        }
    }

    /**
     * Returns the number of extracted frame cells.
     *
     * @return the frame count
     */
    public int getFrameCount() {
        return frames.length;
    }

    /**
     * Returns a frame by its zero-based index.
     *
     * @param index the requested frame index
     * @return the requested frame
     * @throws IllegalArgumentException if the index is outside the sheet
     */
    public BufferedImage getFrame(int index) {
        if (index < 0 || index >= frames.length) {
            throw new IllegalArgumentException("Sprite frame index is out of bounds: " + index);
        }

        return frames[index];
    }
}