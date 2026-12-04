package hu.yogibear.view;

import hu.yogibear.model.GameModel;
import hu.yogibear.model.HighScore;
import hu.yogibear.model.ScoreRepository;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Native score dialogs, including validation, cancellation and database recovery. */
final class ScoreDialogs {
    private final JFrame owner;
    private final ScoreRepository repository;

    ScoreDialogs(JFrame owner, ScoreRepository repository) {
        this.owner = owner;
        this.repository = repository;
    }

    void offerSave(GameModel model) {
        String name = "";
        while (true) {
            name = (String) JOptionPane.showInputDialog(owner,
                    "You collected " + model.getScore() + " baskets and reached park " + model.getLevelNumber()
                            + ".\nEnter your name (1–30 characters), or Cancel to skip saving.",
                    "The picnic is over", JOptionPane.PLAIN_MESSAGE, null, null, name);
            if (name == null) { return; }
            try {
                repository.save(new HighScore(name, model.getScore(), model.getLevelNumber()));
                showTopTen();
                return;
            } catch (IllegalArgumentException exception) {
                JOptionPane.showMessageDialog(owner, exception.getMessage(), "Check your name", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException exception) {
                int choice = JOptionPane.showConfirmDialog(owner,
                        "Your score could not be saved.\nCheck that the score folder is writable and has free space.\nTry again?",
                        "Score database unavailable", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
                if (choice != JOptionPane.YES_OPTION) { return; }
            }
        }
    }

    void showTopTen() {
        try {
            List<HighScore> scores = repository.findTopTen();
            JPanel content = new JPanel(new BorderLayout(0, 12));
            content.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            content.add(new JLabel(scores.isEmpty() ? "No scores yet. Your next picnic could be the first!"
                    : "Most baskets wins. Equal scores keep the order in which they were saved."), BorderLayout.NORTH);
            JTable table = createTable(scores);
            JScrollPane scroll = new JScrollPane(table);
            scroll.setPreferredSize(new Dimension(540, 230));
            content.add(scroll, BorderLayout.CENTER);
            JOptionPane.showMessageDialog(owner, content, "Top 10 picnics", JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(owner,
                    "The high scores could not be loaded.\nCheck the score folder's permissions and available space, then try again.",
                    "Score database unavailable", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JTable createTable(List<HighScore> scores) {
        DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Rank", "Player", "Baskets", "Park"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (int index = 0; index < scores.size(); index++) {
            HighScore score = scores.get(index);
            tableModel.addRow(new Object[]{index + 1, score.playerName(), score.baskets(), score.level()});
        }
        JTable table = new JTable(tableModel);
        table.setRowHeight(25);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(1).setPreferredWidth(240);
        table.getAccessibleContext().setAccessibleName("Top ten players ranked by collected baskets");
        return table;
    }
}
