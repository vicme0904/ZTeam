package zteam.gui.controller;

import zteam.characters.GameCharacter;
import zteam.game.Battle;
import zteam.gui.view.BattlePanel;
import zteam.gui.view.GameFrame;

import javax.swing.Timer;
import java.util.List;

/**
 * Connects the battle interface to the existing combat rules.
 */
public class BattleController {

    /** The delay between automatic enemy actions, in milliseconds. */
    private static final int ENEMY_DELAY_MS = 600;

    /** The battle controlled by this screen. */
    private final Battle battle;

    /** The view displaying combat information and actions. */
    private final BattlePanel view;

    /** The application window used to display messages. */
    private final GameFrame frame;

    /** The callback executed after leaving the finished battle. */
    private final Runnable onContinue;

    /** Schedules one enemy action at a time. */
    private final Timer enemyTimer;

    /** Whether this controller has completed its continuation callback. */
    private boolean closed;

    /**
     * Connects the view, starts the battle when necessary, and refreshes it.
     *
     * @param battle the battle to control
     * @param view the battle interface
     * @param frame the application window
     * @param onContinue the action performed after the battle is finished
     * @throws IllegalArgumentException if any argument is null
     * @throws IllegalStateException if the battle cannot start
     */
    public BattleController(
            Battle battle,
            BattlePanel view,
            GameFrame frame,
            Runnable onContinue
    ) {
        if (battle == null || view == null
                || frame == null || onContinue == null) {
            throw new IllegalArgumentException(
                    "The battle, view, window, and continuation are required."
            );
        }

        this.battle = battle;
        this.view = view;
        this.frame = frame;
        this.onContinue = onContinue;

        enemyTimer = new Timer(
                ENEMY_DELAY_MS,
                event -> performEnemyAction()
        );

        enemyTimer.setRepeats(false);

        if (battle.getRoundNumber() == 0) {
            battle.start();
        }

        view.bindActions(
                event -> updateTargets(),
                event -> performPlayerAction(false),
                event -> performPlayerAction(true),
                event -> continueAfterBattle()
        );

        view.appendLog("Battle started.");

        refreshBattle();
    }

    /**
     * Updates status, available actions, targets, and enemy turns.
     */
    private void refreshBattle() {
        enemyTimer.stop();

        if (closed) {
            return;
        }

        view.setCombatants(
                battle.getParty().getMembers(),
                battle.getEnemies(),
                battle.isFinished()
                        ? null
                        : battle.getCurrentCharacter()
        );
        view.setStatusText(
                formatCharacters(battle.getParty().getMembers()),
                formatCharacters(battle.getEnemies())
        );

        if (battle.isFinished()) {
            view.setTargets(List.of());

            boolean defeated = battle.getParty().isDefeated();

            String result = defeated ? "Defeat!" : "Victory!";

            view.appendLog(result);

            view.showResult(
                    result,
                    defeated ? "Exit game" : "Return to map"
            );

            return;
        }

        GameCharacter current = battle.getCurrentCharacter();
        boolean playerTurn = battle.isPlayerTurn();

        view.setTurnText(
                "Round " + battle.getRoundNumber()
                        + " - " + current.getName()
                        + (playerTurn ? " (your turn)" : " (enemy turn)")
        );

        updateTargets();
        view.setPlayerControlsEnabled(playerTurn);

        if (!playerTurn) {
            enemyTimer.restart();
        }
    }

    /**
     * Displays the targets permitted for the selected player action.
     */
    private void updateTargets() {
        if (closed || battle.isFinished() || !battle.isPlayerTurn()) {
            view.setTargets(List.of());
            return;
        }

        view.setTargets(
                view.isSpecialSelected()
                        ? battle.getSpecialAbilityTargets()
                        : battle.getAliveEnemies()
        );
    }

    /**
     * Executes a player action and updates the display.
     *
     * @param pass whether to pass instead of performing the selected action
     */
    private void performPlayerAction(boolean pass) {
        if (closed || battle.isFinished() || !battle.isPlayerTurn()) {
            return;
        }

        try {
            GameCharacter actor = battle.getCurrentCharacter();

            if (pass) {
                battle.endTurn();

                view.appendLog(
                        actor.getName() + " passed the turn."
                );
            } else {
                GameCharacter target = view.getSelectedTarget();
                boolean special = view.isSpecialSelected();

                int healthBefore = target == null
                        ? 0
                        : target.getCurrHealth();

                int amount = special
                        ? battle.useSpecialAbility(target)
                        : battle.attack(target);

                view.appendLog(describeAction(
                        actor,
                        target,
                        amount,
                        healthBefore,
                        special
                ));
            }
        } catch (IllegalArgumentException | IllegalStateException exception) {
            view.appendLog(
                    "Action rejected: " + exception.getMessage()
            );

            frame.showMessage(exception.getMessage());
        }

        refreshBattle();
    }

    /**
     * Describes a successful player action using its actual health effect.
     *
     * @param actor the character that performed the action
     * @param target the affected character, or null for summoning
     * @param amount the result returned by the battle
     * @param healthBefore the target's health before the action
     * @param special whether a special ability was used
     * @return the action description
     */
    private String describeAction(
            GameCharacter actor,
            GameCharacter target,
            int amount,
            int healthBefore,
            boolean special
    ) {
        if (target == null) {
            return actor.getName()
                    + " summoned " + amount + " allies.";
        }

        String message;

        if (target.getCurrHealth() > healthBefore) {
            message = actor.getName()
                    + " restored " + amount
                    + " HP to " + target.getName() + ".";
        } else {
            message = actor.getName()
                    + (special ? " used a special ability on " : " attacked ")
                    + target.getName()
                    + " for " + amount + " damage.";
        }

        if (!target.isAlive()) {
            message += "\n" + target.getName() + " was defeated.";
        }

        return message;
    }

    /**
     * Executes one automatic enemy action and updates the interface.
     */
    private void performEnemyAction() {
        if (closed || battle.isFinished()) {
            return;
        }

        if (!battle.isPlayerTurn()) {
            view.appendLog(battle.performEnemyTurn());
        }

        refreshBattle();
    }

    /**
     * Stops automatic actions and continues after a finished battle.
     */
    private void continueAfterBattle() {
        if (closed || !battle.isFinished()) {
            return;
        }

        closed = true;

        enemyTimer.stop();
        onContinue.run();
    }

    /**
     * Formats health, mana, and defeat status for a group of characters.
     *
     * @param characters the characters whose status will be displayed
     * @return the formatted status text
     */
    private String formatCharacters(List<GameCharacter> characters) {
        StringBuilder text = new StringBuilder();

        for (GameCharacter character : characters) {
            text.append(character.getName())
                    .append("  HP ")
                    .append(character.getCurrHealth())
                    .append("/")
                    .append(character.getMaxHealth());

            if (character.getMaxMana() > 0) {
                text.append("  MP ")
                        .append(character.getCurrMana())
                        .append("/")
                        .append(character.getMaxMana());
            }

            if (!character.isAlive()) {
                text.append("  [Defeated]");
            }

            text.append("\n");
        }

        return text.toString();
    }
}