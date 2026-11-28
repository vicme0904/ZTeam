package zteam.gui.controller;

import zteam.game.Adventure;
import zteam.gui.view.BattlePanel;
import zteam.gui.view.GameFrame;

import javax.swing.AbstractAction;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.Timer;

import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Connects exploration input and roaming updates to the adventure model.
 */
public class ExplorationController {

    private static final int ENCOUNTER_DELAY_MS = 1000;

    private final Adventure adventure;
    private final GameFrame frame;
    private final Timer encounterTimer;

    /**
     * Connects movement keys and starts automatic encounter movement.
     *
     * @param adventure the adventure to control
     * @param frame the window displaying the adventure
     * @throws IllegalArgumentException if either argument is null
     */
    public ExplorationController(
            Adventure adventure,
            GameFrame frame
    ) {
        if (adventure == null || frame == null) {
            throw new IllegalArgumentException(
                    "The adventure and game window are required."
            );
        }

        this.adventure = adventure;
        this.frame = frame;

        encounterTimer = new Timer(
                ENCOUNTER_DELAY_MS,
                event -> updateEncounters()
        );

        bindMovement("moveUp", -1, 0, "W", "UP");
        bindMovement("moveDown", 1, 0, "S", "DOWN");
        bindMovement("moveLeft", 0, -1, "A", "LEFT");
        bindMovement("moveRight", 0, 1, "D", "RIGHT");

        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                encounterTimer.stop();
            }
        });

        if (adventure.getCurrentBattle() != null) {
            openBattle();
        } else {
            encounterTimer.start();
        }
    }

    private void bindMovement(
            String actionName,
            int deltaRow,
            int deltaColumn,
            String... keys
    ) {
        JComponent component = frame.getRootPane();

        InputMap inputMap = component.getInputMap(
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        for (String key : keys) {
            inputMap.put(
                    KeyStroke.getKeyStroke("pressed " + key),
                    actionName
            );
        }

        component.getActionMap().put(
                actionName,
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent event) {
                        move(deltaRow, deltaColumn);
                    }
                }
        );
    }

    private void move(int deltaRow, int deltaColumn) {
        if (adventure.isGameOver()
                || adventure.getCurrentBattle() != null) {
            return;
        }

        try {
            boolean moved =
                    adventure.move(deltaRow, deltaColumn);

            if (!moved) {
                return;
            }

            frame.getMapPanel().playWalkAnimation();
            frame.getMapPanel().repaint();

            openBattle();

        } catch (
                IllegalArgumentException
                | IllegalStateException exception
        ) {
            frame.showMessage(exception.getMessage());
        }
    }

    private void updateEncounters() {
        if (adventure.isGameOver()
                || adventure.getCurrentBattle() != null) {
            encounterTimer.stop();
            return;
        }

        if (!frame.getMapPanel().isShowing()) {
            return;
        }

        try {
            adventure.updateEncounters();

            frame.getMapPanel().repaint();
            openBattle();

        } catch (
                IllegalArgumentException
                | IllegalStateException exception
        ) {
            encounterTimer.stop();
            frame.showMessage(exception.getMessage());
        }
    }

    private void openBattle() {
        if (adventure.getCurrentBattle() == null) {
            return;
        }

        encounterTimer.stop();

        BattlePanel battlePanel = new BattlePanel();

        new BattleController(
                adventure.getCurrentBattle(),
                battlePanel,
                frame,
                this::finishEncounter
        );

        frame.showScreen(battlePanel);
    }

    private void finishEncounter() {
        adventure.finishBattle();

        if (adventure.isGameOver()) {
            encounterTimer.stop();
            frame.dispose();

        } else {
            frame.showScreen(frame.getMapPanel());
            encounterTimer.restart();
        }
    }
}