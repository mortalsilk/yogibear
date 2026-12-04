package hu.yogibear.view;

import hu.yogibear.model.Direction;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Loads the supplied 32-pixel sheets and preserves their crisp pixel edges. */
final class BearSprites {
    private static final int FRAME_SIZE = 32;
    private final BufferedImage idle = load("little-bear-idle.png");
    private final BufferedImage walk = load("little-bear-walk.png");

    void draw(Graphics2D graphics, BearPose pose) {
        BufferedImage sheet = pose.walking() ? walk : idle;
        int frameCount = sheet.getWidth() / FRAME_SIZE;
        int frame = (int) (pose.animationMillis() / 120 % frameCount);
        int size = pose.tileSize() * 3 / 2;
        int left = (pose.tileSize() - size) / 2;
        int top = pose.tileSize() - size;
        boolean leftFacing = pose.facing() == Direction.LEFT;
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        graphics.drawImage(sheet, leftFacing ? left + size : left, top,
                leftFacing ? left : left + size, top + size,
                frame * FRAME_SIZE, 0, (frame + 1) * FRAME_SIZE, FRAME_SIZE, null);
    }

    private BufferedImage load(String filename) {
        try (var stream = BearSprites.class.getResourceAsStream("/sprites/" + filename)) {
            if (stream == null) { throw new IOException("Sprite is missing: " + filename); }
            BufferedImage image = ImageIO.read(stream);
            if (image == null || image.getHeight() != FRAME_SIZE || image.getWidth() % FRAME_SIZE != 0) {
                throw new IOException("Invalid sprite sheet: " + filename);
            }
            return image;
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot load the bear graphics.", exception);
        }
    }

    record BearPose(int tileSize, Direction facing, boolean walking, long animationMillis) { }
}
