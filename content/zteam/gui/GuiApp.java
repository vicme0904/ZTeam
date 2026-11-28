package zteam.gui;

import zteam.game.Adventure;
import zteam.game.AdventureFactory;
import zteam.gui.controller.ExplorationController;
import zteam.gui.view.GameFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Starts the graphical version of the adventure game.
 */
public final class GuiApp {

    /**
     * Prevents instantiation of the graphical launcher.
     */
    private GuiApp() {
    }

    /**
     * Creates the adventure, connects its controller,
     * and displays the application on Swing's event thread.
     *
     * @param args command-line arguments, currently unused
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Adventure adventure =
                        AdventureFactory.createDefaultAdventure();

                GameFrame frame =
                        new GameFrame(adventure.getMap());

                new ExplorationController(adventure, frame);

                frame.setVisible(true);
            } catch (RuntimeException exception) {
                exception.printStackTrace();

                JOptionPane.showMessageDialog(
                        null,
                        exception.getMessage(),
                        "ZTeam - Startup error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}