package hu.yogibear.view;

import hu.yogibear.model.GameModel;
import hu.yogibear.model.Position;
import hu.yogibear.model.Terrain;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.UIManager;

/** A resizable Graphics2D park; it only reads the model. */
final class GamePanel extends JPanel {
    private static final Color PAPER = new Color(245, 241, 225);
    private static final Color INK = new Color(33, 65, 48);
    private static final Color GRASS = new Color(194, 211, 157);
    private final GameModel model;
    private final BearSprites sprites = new BearSprites();
    private final ParkSprites parkSprites = new ParkSprites();
    private long animationMillis;
    private boolean walking;

    GamePanel(GameModel model) {
        this.model = model;
        setPreferredSize(new Dimension(900, 810));
        setBackground(PAPER);
        setFont(UIManager.getFont("Label.font"));
        getAccessibleContext().setAccessibleName("Yellowstone park game board");
    }

    void animate(long elapsed, boolean walking) {
        animationMillis += elapsed;
        this.walking = walking;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D canvas = (Graphics2D) graphics.create();
        canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawHeader(canvas);
        int tileSize = Math.min((getWidth() - 48) / model.getLevel().getWidth(),
                (getHeight() - 180) / model.getLevel().getHeight());
        int boardWidth = tileSize * model.getLevel().getWidth();
        canvas.translate((getWidth() - boardWidth) / 2, 112);
        drawPark(canvas, tileSize);
        drawCharacters(canvas, tileSize);
        if (model.isPaused() || model.isGameOver()) { drawOverlay(canvas, tileSize); }
        canvas.dispose();
        drawFooter((Graphics2D) graphics);
    }

    private void drawHeader(Graphics2D canvas) {
        canvas.setColor(INK);
        canvas.setFont(getFont().deriveFont(Font.BOLD, 32f));
        canvas.drawString("Yogi Bear", 28, 43);
        int start = getWidth() - 480;
        drawStatistic(canvas, start, "PARK", String.format("%02d", model.getLevelNumber()));
        drawStatistic(canvas, start + 94, "BASKETS", Integer.toString(model.getScore()));
        drawStatistic(canvas, start + 207, "LIVES", model.getLives() + " / 3");
        long seconds = model.getElapsedMillis() / 1_000;
        drawStatistic(canvas, start + 320, "LEVEL TIME", String.format("%02d:%02d", seconds / 60, seconds % 60));
        canvas.setColor(new Color(115, 137, 100));
        canvas.drawLine(28, 85, getWidth() - 28, 85);
        canvas.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        canvas.setColor(INK);
        canvas.drawString(model.getBaskets().size() + " baskets left in this park", 30, 103);
        String status = model.isProtected() ? "Safe for a moment — keep moving" : "Keep one clear tile between you and a ranger";
        canvas.drawString(status, getWidth() - 325, 103);
    }

    private void drawStatistic(Graphics2D canvas, int left, String label, String value) {
        canvas.setFont(getFont().deriveFont(Font.PLAIN, 11f));
        canvas.drawString(label, left, 31);
        canvas.setFont(getFont().deriveFont(Font.BOLD, 23f));
        canvas.drawString(value, left, 59);
    }

    private void drawPark(Graphics2D canvas, int size) {
        var baskets = model.getBaskets();
        for (int row = 0; row < model.getLevel().getHeight(); row++) {
            for (int column = 0; column < model.getLevel().getWidth(); column++) {
                Graphics2D tile = (Graphics2D) canvas.create(column * size, row * size, size, size);
                Position position = new Position(column, row);
                tile.setColor((row + column) % 2 == 0 ? GRASS : new Color(188, 206, 151));
                tile.fillRect(0, 0, size, size);
                drawTerrain(tile, model.getLevel().getTerrain(position), size);
                if (position.equals(model.getLevel().getEntrance())) { drawEntrance(tile, size); }
                if (baskets.contains(position)) { parkSprites.drawBasket(tile, size); }
                tile.dispose();
            }
        }
    }

    private void drawTerrain(Graphics2D canvas, Terrain terrain, int size) {
        if (terrain == Terrain.TREE) {
            parkSprites.drawTree(canvas, size);
        } else if (terrain == Terrain.MOUNTAIN) {
            canvas.setColor(new Color(113, 127, 114));
            canvas.fillPolygon(new int[]{size / 2, size / 10, size * 9 / 10},
                    new int[]{size / 8, size * 4 / 5, size * 4 / 5}, 3);
            canvas.setColor(PAPER);
            canvas.fillPolygon(new int[]{size / 2, size * 35 / 100, size * 65 / 100},
                    new int[]{size / 8, size * 38 / 100, size * 38 / 100}, 3);
        }
    }

    private void drawEntrance(Graphics2D canvas, int size) {
        canvas.setColor(new Color(241, 226, 173));
        canvas.fillRoundRect(3, 3, size - 6, size - 6, 8, 8);
        canvas.setColor(INK);
        canvas.setStroke(new BasicStroke(2));
        canvas.drawRoundRect(3, 3, size - 6, size - 6, 8, 8);
    }

    private void drawCharacters(Graphics2D canvas, int size) {
        for (Position ranger : model.getRangerPositions()) {
            Graphics2D tile = (Graphics2D) canvas.create();
            tile.translate(ranger.column() * size, ranger.row() * size);
            drawRanger(tile, size);
            tile.dispose();
        }
        Position player = model.getPlayer();
        Graphics2D tile = (Graphics2D) canvas.create();
        tile.translate(player.column() * size, player.row() * size);
        if (model.isProtected()) {
            tile.setColor(new Color(250, 231, 141));
            tile.fillOval(2, 2, size - 4, size - 4);
        }
        sprites.draw(tile, new BearSprites.BearPose(size, model.getFacing(), walking, animationMillis));
        tile.dispose();
    }

    private void drawRanger(Graphics2D canvas, int size) {
        canvas.setColor(new Color(164, 64, 42));
        canvas.setStroke(new BasicStroke(2));
        canvas.drawRoundRect(2, 2, size - 4, size - 4, 6, 6);
        parkSprites.drawRanger(canvas, size);
    }

    private void drawOverlay(Graphics2D canvas, int size) {
        int width = size * model.getLevel().getWidth();
        int height = size * model.getLevel().getHeight();
        canvas.setColor(new Color(23, 45, 34, 215));
        canvas.fillRect(0, 0, width, height);
        canvas.setColor(PAPER);
        canvas.setFont(getFont().deriveFont(Font.BOLD, 36f));
        drawCentered(canvas, model.isGameOver() ? "The picnic is over" : "Paused", width, height / 2 - 10);
        canvas.setFont(getFont().deriveFont(Font.PLAIN, 15f));
        drawCentered(canvas, model.isGameOver() ? "Game → Restart begins a fresh adventure" : "Press P or Esc to return to the park", width, height / 2 + 25);
    }

    private void drawCentered(Graphics2D canvas, String text, int width, int baseline) {
        canvas.drawString(text, (width - canvas.getFontMetrics().stringWidth(text)) / 2, baseline);
    }

    private void drawFooter(Graphics2D canvas) {
        canvas.setColor(INK);
        canvas.setFont(getFont().deriveFont(Font.BOLD, 13f));
        canvas.drawString("W A S D  /  Arrow keys", 30, getHeight() - 38);
        canvas.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        canvas.drawString("Move Yogi", 30, getHeight() - 19);
        canvas.drawString("P / Esc   Pause", getWidth() / 2 - 70, getHeight() - 35);
        String instruction = "Collect all golden baskets to proceed to next park.";
        int instructionLeft = getWidth() - 28 - canvas.getFontMetrics().stringWidth(instruction);
        canvas.drawString(instruction, instructionLeft, getHeight() - 35);
    }
}
