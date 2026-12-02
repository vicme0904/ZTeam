package zteam.gui.controller;

import zteam.game.Adventure;
import zteam.game.AdventureFactory;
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

/** Connects exploration, phase transitions, combat, and restarting. */
public class ExplorationController {

    private static final int ENCOUNTER_DELAY_MS = 1000;

    private Adventure adventure;
    private final GameFrame frame;
    private final Timer encounterTimer;

    /**
     * Connects the adventure to its window.
     *
     * @param adventure the adventure to control
     * @param frame the application window
     */
    public ExplorationController(Adventure adventure, GameFrame frame) {
        if (adventure == null || frame == null) {
            throw new IllegalArgumentException(
                    "The adventure and game window are required."
            );
        }

        this.adventure = adventure;
        this.frame = frame;

        encounterTimer = new Timer(
                ENCOUNTER_DELAY_MS, event -> updateEncounters()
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

        configureMapPreview();
        updateTitle();

        if (adventure.getCurrentBattle() != null) {
            openBattle();
        } else {
            resumeEncounters();
        }
    }

    private void bindMovement(
            String actionName, int deltaRow, int deltaColumn,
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
        if (adventure.isGameOver() || adventure.isCompleted()
                || adventure.getCurrentBattle() != null) {
            return;
        }

        try {
            int previousPhase = adventure.getPhase();

            if (!adventure.move(deltaRow, deltaColumn)) {
                return;
            }

            if (previousPhase != adventure.getPhase()) {
                encounterTimer.stop();

                frame.showMap(
                        adventure.getMap(),
                        adventure.getPhase() == Adventure.BOSS_PHASE
                );
                configureMapPreview();
                updateTitle();
            } else {
                frame.getMapPanel().playWalkAnimation();
                frame.getMapPanel().repaint();
            }

            openBattle();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showExplorationMessage(exception.getMessage());
        }
    }

    private void updateEncounters() {
        if (adventure.isGameOver() || adventure.isCompleted()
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
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showExplorationMessage(exception.getMessage());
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

        if (adventure.isGameOver() || adventure.isCompleted()) {
            encounterTimer.stop();

            if (frame.showGameResult(adventure.isCompleted())) {
                startNewGame();
            } else {
                frame.dispose();
            }
            return;
        }

        frame.showScreen(frame.getMapPanel());
        resumeEncounters();
    }

    private void startNewGame() {
        encounterTimer.stop();
        adventure = AdventureFactory.createDefaultAdventure();
        frame.showMap(adventure.getMap(), false);
        configureMapPreview();
        updateTitle();
        resumeEncounters();
    }

    private void resumeEncounters() {
        if (frame.isDisplayable()
                && adventure.getPhase() == Adventure.PRISON_PHASE
                && !adventure.isGameOver()
                && !adventure.isCompleted()
                && adventure.getCurrentBattle() == null) {
            encounterTimer.restart();
        }
    }

    private void showExplorationMessage(String message) {
        encounterTimer.stop();
        frame.showMessage(message);
        resumeEncounters();
    }

    private void configureMapPreview() {
        if (adventure.getPhase() == Adventure.PRISON_PHASE) {
            frame.getMapPanel().setEncounterPreviewProvider(
                    adventure::getEncounterRepresentative
            );
        } else {
            frame.getMapPanel().setEncounterPreviewProvider(null);
        }
    }

    private void updateTitle() {
        frame.setTitle(
                "ZTeam - Phase " + adventure.getPhase()
                        + ": " + adventure.getPhaseName()
        );
    }
}

