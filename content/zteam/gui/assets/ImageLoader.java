package zteam.gui.assets;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/**
 * Loads images packaged with the application.
 */
public final class ImageLoader {

    /**
     * Prevents instantiation of this utility class.
     */
    private ImageLoader() {
    }

    /**
     * Loads an image from an absolute classpath resource path.
     *
     * @param resourcePath the resource path, beginning with a slash
     * @return the decoded image
     * @throws IllegalArgumentException if the path is null, blank,
     *         or does not begin with a slash
     * @throws IllegalStateException if the resource is missing
     *         or cannot be decoded
     */
    public static BufferedImage load(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank() || !resourcePath.startsWith("/")) {
            throw new IllegalArgumentException("An absolute image resource path is required.");
        }

        try (InputStream input = ImageLoader.class.getResourceAsStream(resourcePath)) {

            if (input == null) {
                throw new IllegalStateException("Image resource not found: " + resourcePath);
            }

            BufferedImage image = ImageIO.read(input);

            if (image == null) {throw new IllegalStateException("Unsupported image format: " + resourcePath);
            }

            return image;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load image: " + resourcePath, exception);
        }
    }
}