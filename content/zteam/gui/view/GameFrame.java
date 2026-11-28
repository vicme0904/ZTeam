package zteam.gui.view;

import zteam.world.WorldMap;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Provides the main application window.
 */
public class GameFrame extends JFrame {

    /** Serialization version for this Swing window. */
    private static final long serialVersionUID = 1L;

    /** The panel displaying the world map. */
    private final MapPanel mapPanel;

    /**
     * Creates a window displaying the supplied map.
     *
     * @param map the world map to display
     * @throws IllegalArgumentException if the map is null
     * @throws IllegalStateException if the map images cannot be loaded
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

    /**
     * Returns the map panel used by this window.
     *
     * @return the map panel
     */
    public MapPanel getMapPanel() {
        return mapPanel;
    }

    /**
     * Displays a message to the player.
     *
     * @param message the message to display
     */
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "ZTeam",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Displays a screen and adjusts the window to its preferred size.
     *
     * @param panel the screen to display
     * @throws IllegalArgumentException if the panel is null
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
}

