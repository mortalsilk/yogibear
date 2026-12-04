package hu.yogibear.view;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Loads packaged artwork once and reports missing or unreadable resources at startup. */
final class SpriteImages {
    private SpriteImages() { }

    static BufferedImage load(String filename) {
        try (var stream = SpriteImages.class.getResourceAsStream("/sprites/" + filename)) {
            if (stream == null) { throw new IOException("Sprite is missing: " + filename); }
            BufferedImage image = ImageIO.read(stream);
            if (image == null) { throw new IOException("Sprite is unreadable: " + filename); }
            return image;
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot load the game graphics: " + filename, exception);
        }
    }
}
