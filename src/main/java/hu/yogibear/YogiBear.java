package hu.yogibear;

import hu.yogibear.model.GameModel;
import hu.yogibear.model.SqliteScoreRepository;
import hu.yogibear.view.GameWindow;
import java.nio.file.Path;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Application entry point and the only place that wires model, storage and view together. */
public final class YogiBear {
    private YogiBear() { }

    public static void main(String[] arguments) {
        SwingUtilities.invokeLater(YogiBear::launch);
    }

    private static void launch() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            Path folder = Path.of(System.getProperty("yogibear.dataDir",
                    Path.of(System.getProperty("user.home"), ".yogibear").toString()));
            new GameWindow(new GameModel(), new SqliteScoreRepository(folder.resolve("scores.db"))).start();
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(null, "Yogi Bear could not start.\n" + exception.getMessage(),
                    "Startup error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
