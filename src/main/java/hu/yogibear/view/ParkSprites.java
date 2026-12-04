package hu.yogibear.view;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** Draws the supplied park artwork inside its tile without stretching its proportions. */
final class ParkSprites {
    // Select the pine and visible artwork from the original sheets without changing the source files.
    private final BufferedImage tree = SpriteImages.load("simple-trees.png").getSubimage(288, 0, 64, 128);
    private final BufferedImage goldenBasket = SpriteImages.load("golden-chest.png").getSubimage(30, 36, 138, 130);
    private final BufferedImage ranger = SpriteImages.load("detective.png").getSubimage(23, 26, 15, 22);

    void drawTree(Graphics2D graphics, int tileSize) {
        drawCentered(graphics, tree, tileSize);
    }

    void drawBasket(Graphics2D graphics, int tileSize) {
        drawCentered(graphics, goldenBasket, tileSize);
    }

    void drawRanger(Graphics2D graphics, int tileSize) {
        drawCentered(graphics, ranger, tileSize);
    }

    private void drawCentered(Graphics2D graphics, BufferedImage image, int tileSize) {
        int availableSize = tileSize - 6;
        double scale = (double) availableSize / Math.max(image.getWidth(), image.getHeight());
        int width = (int) Math.round(image.getWidth() * scale);
        int height = (int) Math.round(image.getHeight() * scale);
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        graphics.drawImage(image, (tileSize - width) / 2, (tileSize - height) / 2, width, height, null);
    }
}
