package zteam.gui.view;

import zteam.world.WorldMap;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Hosts exploration and combat screens. */
public class GameFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private MapPanel mapPanel;

    /**
     * Creates the application window with its initial map.
     *
     * @param map the initial world map
     */
    public GameFrame(WorldMap map) {
        super("ZTeam - Dungeon Adventure");
        mapPanel = new MapPanel(map);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(mapPanel);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    /** @return the current exploration panel */
    public MapPanel getMapPanel() {
        return mapPanel;
    }

    /**
     * Displays an exploration map with the appropriate encounter artwork.
     *
     * @param map the world map to display
     * @param bossPhase whether to use the boss marker
     */
    public void showMap(WorldMap map, boolean bossPhase) {
        mapPanel = bossPhase
                ? new BossMapPanel(map)
                : new MapPanel(map);

        showScreen(mapPanel);
    }

    /**
     * Displays a screen and adjusts the window to its preferred size.
     *
     * @param panel the screen to display
     */
    public void showScreen(JPanel panel) {
        if (panel == null) {
            throw new IllegalArgumentException(
                    "The screen cannot be null."
            );
        }

        setContentPane(panel);
        setMinimumSize(null);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
        panel.revalidate();
        panel.repaint();
    }

    /**
     * Displays an exploration message.
     *
     * @param message the message to display
     */
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(
                this, message, "ZTeam",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Displays the final result and asks whether to start a new game.
     *
     * @param victory whether the adventure was completed
     * @return true for a new game, false for exit or a closed dialog
     */
    public boolean showGameResult(boolean victory) {
        String message = victory
                ? "The Necromancer and his forces were defeated!\n"
                + "You completed the dungeon."
                : "The party was defeated.";

        Object[] options = {"New game", "Exit"};

        int choice = JOptionPane.showOptionDialog(
                this,
                message,
                victory ? "ZTeam - Victory!" : "ZTeam - Defeat",
                JOptionPane.DEFAULT_OPTION,
                victory ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[0]
        );

        return choice == 0;
    }
}
