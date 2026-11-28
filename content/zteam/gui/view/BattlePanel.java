package zteam.gui.view;

import zteam.characters.GameCharacter;
import zteam.gui.assets.SpriteSheets;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import javax.swing.border.Border;

import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Displays both teams, individual health, battle messages,
 * and action controls.
 */
public class BattlePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color PAPER = new Color(248, 246, 235);
    private static final Color INK = new Color(28, 28, 30);

    private static final Font TEXT_FONT =
            new Font(Font.MONOSPACED, Font.PLAIN, 14);

    private static final Map<String, String> SPRITE_PATHS =
            Map.ofEntries(
                    Map.entry(
                            "warrior",
                            "player/warrior/Soldier_Idle.png"
                    ),
                    Map.entry(
                            "archer",
                            "player/archer/Archer_Idle.png"
                    ),
                    Map.entry(
                            "lancer",
                            "player/lancer/Lancer_Idle.png"
                    ),
                    Map.entry(
                            "wizard",
                            "player/wizard/Wizard_Idle.png"
                    ),
                    Map.entry(
                            "priest",
                            "player/priest/Priest_Idle.png"
                    ),
                    Map.entry(
                            "eliteOrc",
                            "enemies/eliteOrc/Elite Orc_Idle.png"
                    ),
                    Map.entry(
                            "necromancer",
                            "enemies/necromancer/Necromancer_Idle.png"
                    ),
                    Map.entry(
                            "orcBase",
                            "enemies/orcBase/Orc_Idle.png"
                    ),
                    Map.entry(
                            "skeletonArcher",
                            "enemies/skeletonArcher/Skeleton Archer_Idle.png"
                    ),
                    Map.entry(
                            "skeletonBase",
                            "enemies/skeletonBase/Skeleton_Idle.png"
                    ),
                    Map.entry(
                            "werebear",
                            "enemies/werebear/Werebear_Idle.png"
                    )
            );

    private final JLabel turnLabel =
            new JLabel("Battle", JLabel.CENTER);

    private final JPanel partyCards = new JPanel();
    private final JPanel enemyCards = new JPanel();

    private final JTextArea battleLog = new JTextArea(4, 35);

    private final JComboBox<String> actionSelector =
            new JComboBox<>(
                    new String[]{"Attack", "Special ability"}
            );

    private final JComboBox<GameCharacter> targetSelector =
            new JComboBox<>();

    private final JButton confirmButton = new JButton("Confirm");
    private final JButton passButton = new JButton("Pass turn");
    private final JButton continueButton = new JButton("Continue");

    private final Map<String, SpriteSheets> spriteCache =
            new HashMap<>();

    private final Timer animationTimer;

    private GameCharacter currentCharacter;
    private long animationTick;

    /**
     * Creates the battle screen without changing the combat model.
     */
    public BattlePanel() {
        super(new BorderLayout(12, 12));

        setPreferredSize(new Dimension(1060, 700));
        setBackground(PAPER);
        setBorder(
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );

        turnLabel.setFont(
                TEXT_FONT.deriveFont(Font.BOLD, 18)
        );
        turnLabel.setForeground(INK);

        JPanel teams = new JPanel(
                new GridLayout(1, 2, 16, 0)
        );

        teams.setOpaque(false);
        teams.add(createTeam("PARTY", partyCards));
        teams.add(createTeam("ENEMIES", enemyCards));

        battleLog.setEditable(false);
        battleLog.setLineWrap(true);
        battleLog.setWrapStyleWord(true);
        battleLog.setFont(TEXT_FONT);
        battleLog.setBackground(PAPER);
        battleLog.setForeground(INK);

        JScrollPane logScroll = new JScrollPane(battleLog);
        logScroll.setBorder(
                BorderFactory.createEmptyBorder()
        );
        logScroll.getViewport().setBackground(PAPER);

        JPanel messages = new JPanel(new BorderLayout());
        messages.setBackground(PAPER);
        messages.setBorder(retroBorder());
        messages.add(logScroll, BorderLayout.CENTER);

        targetSelector.setRenderer(
                new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(
                            JList<?> list,
                            Object value,
                            int index,
                            boolean selected,
                            boolean focused
                    ) {
                        super.getListCellRendererComponent(
                                list,
                                value,
                                index,
                                selected,
                                focused
                        );

                        if (value instanceof GameCharacter) {
                            setText(
                                    ((GameCharacter) value).getName()
                            );
                        }

                        return this;
                    }
                }
        );

        for (JComponent component : List.of(
                actionSelector,
                targetSelector,
                confirmButton,
                passButton,
                continueButton
        )) {
            component.setFont(TEXT_FONT);
            component.setBackground(PAPER);
            component.setForeground(INK);
        }

        JPanel selectors = new JPanel(
                new GridLayout(2, 1, 0, 6)
        );

        selectors.setOpaque(false);
        selectors.add(
                createSelectorRow("Action", actionSelector)
        );
        selectors.add(
                createSelectorRow("Target", targetSelector)
        );

        JPanel buttons = new JPanel(
                new GridLayout(2, 2, 6, 6)
        );

        buttons.setOpaque(false);
        buttons.add(confirmButton);
        buttons.add(passButton);
        buttons.add(continueButton);
        buttons.add(new JLabel());

        JPanel commands = new JPanel(
                new BorderLayout(0, 8)
        );

        commands.setBackground(PAPER);
        commands.setBorder(retroBorder());
        commands.setPreferredSize(new Dimension(350, 155));
        commands.add(selectors, BorderLayout.NORTH);
        commands.add(buttons, BorderLayout.CENTER);

        JPanel footer = new JPanel(
                new BorderLayout(12, 0)
        );

        footer.setOpaque(false);
        footer.add(messages, BorderLayout.CENTER);
        footer.add(commands, BorderLayout.EAST);

        add(turnLabel, BorderLayout.NORTH);
        add(teams, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        targetSelector.addActionListener(event -> {
            partyCards.repaint();
            enemyCards.repaint();
        });

        animationTimer = new Timer(120, event -> {
            animationTick++;
            partyCards.repaint();
            enemyCards.repaint();
        });

        setPlayerControlsEnabled(false);
        continueButton.setEnabled(false);
    }

    /**
     * Displays every combatant, including defeated and newly summoned ones.
     *
     * @param party the party members
     * @param enemies the enemy members
     * @param current the current actor, or null after the battle
     */
    public void setCombatants(
            List<GameCharacter> party,
            List<GameCharacter> enemies,
            GameCharacter current
    ) {
        if (party == null || enemies == null) {
            throw new IllegalArgumentException(
                    "Both teams are required."
            );
        }

        currentCharacter = current;

        rebuildTeam(partyCards, party, false);
        rebuildTeam(enemyCards, enemies, true);
    }

    /**
     * Updates the turn heading.
     *
     * @param text the heading to display
     */
    public void setTurnText(String text) {
        turnLabel.setText(text);
    }

    /**
     * Preserves detailed status descriptions for assistive technology.
     *
     * @param partyText the party status
     * @param enemyText the enemy status
     */
    public void setStatusText(
            String partyText,
            String enemyText
    ) {
        partyCards.getAccessibleContext()
                .setAccessibleDescription(partyText);

        enemyCards.getAccessibleContext()
                .setAccessibleDescription(enemyText);
    }

    /**
     * Updates the targets supplied by the battle controller.
     *
     * @param targets the legal targets for the selected action
     */
    public void setTargets(List<GameCharacter> targets) {
        if (targets == null) {
            throw new IllegalArgumentException(
                    "Targets cannot be null."
            );
        }

        GameCharacter previous = getSelectedTarget();

        targetSelector.removeAllItems();

        for (GameCharacter target : targets) {
            targetSelector.addItem(target);
        }

        if (previous != null && targets.contains(previous)) {
            targetSelector.setSelectedItem(previous);
        }
    }

    /**
     * @return the selected target, or null when none is available
     */
    public GameCharacter getSelectedTarget() {
        return (GameCharacter) targetSelector.getSelectedItem();
    }

    /**
     * @return whether the special ability is selected
     */
    public boolean isSpecialSelected() {
        return actionSelector.getSelectedIndex() == 1;
    }

    /**
     * Appends a message and scrolls to the latest action.
     *
     * @param message the battle message
     */
    public void appendLog(String message) {
        battleLog.append(message + "\n");

        battleLog.setCaretPosition(
                battleLog.getDocument().getLength()
        );
    }

    /**
     * Enables or disables player input.
     *
     * @param enabled whether the player can act
     */
    public void setPlayerControlsEnabled(boolean enabled) {
        actionSelector.setEnabled(enabled);
        targetSelector.setEnabled(enabled);
        confirmButton.setEnabled(enabled);
        passButton.setEnabled(enabled);
    }

    /**
     * Displays the final result and enables the continuation button.
     *
     * @param resultText the battle result
     * @param buttonText the continuation label
     */
    public void showResult(
            String resultText,
            String buttonText
    ) {
        currentCharacter = null;

        setTurnText(resultText);
        setPlayerControlsEnabled(false);

        continueButton.setText(buttonText);
        continueButton.setEnabled(true);

        repaint();
    }

    /**
     * Connects user actions to the controller.
     *
     * @param selectionListener handles action selection
     * @param confirmListener handles action confirmation
     * @param passListener handles passing
     * @param continueListener handles leaving the finished battle
     */
    public void bindActions(
            ActionListener selectionListener,
            ActionListener confirmListener,
            ActionListener passListener,
            ActionListener continueListener
    ) {
        actionSelector.addActionListener(selectionListener);
        confirmButton.addActionListener(confirmListener);
        passButton.addActionListener(passListener);
        continueButton.addActionListener(continueListener);
    }

    /**
     * Starts sprite animation when the battle screen joins the window.
     */
    @Override
    public void addNotify() {
        super.addNotify();
        animationTimer.start();
    }

    /**
     * Stops sprite animation when the battle screen leaves the window.
     */
    @Override
    public void removeNotify() {
        animationTimer.stop();
        super.removeNotify();
    }

    private static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);

        label.setFont(TEXT_FONT);
        label.setForeground(INK);

        return label;
    }

    private static JPanel createSelectorRow(
            String text,
            JComponent selector
    ) {
        JPanel row = new JPanel(
                new BorderLayout(6, 0)
        );

        row.setOpaque(false);

        JLabel label = createLabel(text);
        label.setPreferredSize(new Dimension(55, 24));

        row.add(label, BorderLayout.WEST);
        row.add(selector, BorderLayout.CENTER);

        return row;
    }

    private static Border retroBorder() {
        Border outline = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INK, 2),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(2, 2, 2, 2),
                        BorderFactory.createLineBorder(INK)
                )
        );

        return BorderFactory.createCompoundBorder(
                outline,
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        );
    }

    private JPanel createTeam(
            String title,
            JPanel cards
    ) {
        JPanel side = new JPanel(
                new BorderLayout(0, 8)
        );

        side.setBackground(PAPER);
        side.setBorder(retroBorder());

        JLabel heading = createLabel(title);

        heading.setFont(
                TEXT_FONT.deriveFont(Font.BOLD, 16)
        );
        heading.setHorizontalAlignment(JLabel.CENTER);

        cards.setBackground(PAPER);

        side.add(heading, BorderLayout.NORTH);
        side.add(cards, BorderLayout.CENTER);

        return side;
    }

    private void rebuildTeam(
            JPanel panel,
            List<GameCharacter> characters,
            boolean enemy
    ) {
        panel.removeAll();

        int columns = characters.size() > 4 ? 3 : 2;

        int rows = Math.max(
                2,
                (characters.size() + columns - 1) / columns
        );

        panel.setLayout(
                new GridLayout(rows, columns, 8, 8)
        );

        for (GameCharacter character : characters) {
            panel.add(
                    new CombatantCard(character, enemy)
            );
        }

        for (
                int index = characters.size();
                index < rows * columns;
                index++
        ) {
            JPanel space = new JPanel();
            space.setOpaque(false);
            panel.add(space);
        }

        panel.revalidate();
        panel.repaint();
    }

    private String spriteKey(GameCharacter character) {
        Class<?> type = character.getClass();

        while (type != null) {
            if (SPRITE_PATHS.containsKey(type.getSimpleName())) {
                return type.getSimpleName();
            }

            type = type.getSuperclass();
        }

        throw new IllegalArgumentException(
                "No sprite mapping for: "
                        + character.getClass().getName()
        );
    }

    /**
     * Draws one character and its individual status.
     */
    private final class CombatantCard extends JPanel {

        private static final long serialVersionUID = 1L;

        private final GameCharacter character;
        private final SpriteSheets sprites;
        private final boolean enemy;
        private final int footBaseline;

        private CombatantCard(
                GameCharacter character,
                boolean enemy
        ) {
            this.character = character;
            this.enemy = enemy;

            String key = spriteKey(character);

            sprites = spriteCache.computeIfAbsent(
                    key,
                    value -> new SpriteSheets(
                            "/assets/characters/"
                                    + SPRITE_PATHS.get(value),
                            100,
                            100
                    )
            );

            footBaseline = key.equals("lancer") ? 57 : 60;

            setBackground(PAPER);

            getAccessibleContext().setAccessibleName(
                    character.getName()
            );
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            try {
                g.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
                );

                int width = getWidth();
                int height = getHeight();

                boolean current =
                        character == currentCharacter;

                boolean selected =
                        character == getSelectedTarget();

                g.setColor(
                        current
                                ? new Color(237, 230, 203)
                                : PAPER
                );

                g.fillRect(0, 0, width, height);

                g.setColor(INK);
                g.drawRect(0, 0, width - 1, height - 1);

                if (selected) {
                    g.drawRect(
                            3,
                            3,
                            width - 7,
                            height - 7
                    );
                }

                g.setFont(
                        TEXT_FONT.deriveFont(
                                Font.BOLD,
                                width < 170 ? 12f : 14f
                        )
                );

                String name =
                        (current ? "> " : "")
                                + character.getName();

                FontMetrics metrics = g.getFontMetrics();

                if (metrics.stringWidth(name) > width - 16) {
                    while (
                            name.length() > 1
                                    && metrics.stringWidth(name + "...")
                                    > width - 16
                    ) {
                        name = name.substring(
                                0,
                                name.length() - 1
                        );
                    }

                    name += "...";
                }

                g.drawString(name, 8, 20);

                int index = character.isAlive()
                        ? (int) (
                        animationTick
                                % sprites.getFrameCount()
                )
                        : 0;

                BufferedImage sprite = sprites.getFrame(index);

                int scale =
                        height >= 155 && width >= 170 ? 3 : 2;

                int spriteSize = 100 * scale;

                int x =
                        width / 2 - spriteSize / 2;

                int y =
                        height - 46 - footBaseline * scale;

                Composite original = g.getComposite();

                if (!character.isAlive()) {
                    g.setComposite(
                            AlphaComposite.getInstance(
                                    AlphaComposite.SRC_OVER,
                                    0.3f
                            )
                    );
                }

                g.drawImage(
                        sprite,
                        enemy ? x + spriteSize : x,
                        y,
                        enemy ? -spriteSize : spriteSize,
                        spriteSize,
                        null
                );

                g.setComposite(original);

                g.setFont(TEXT_FONT.deriveFont(12f));
                g.setColor(INK);

                g.drawString(
                        "HP " + character.getCurrHealth()
                                + "/" + character.getMaxHealth(),
                        8,
                        height - 29
                );

                int barWidth = Math.max(1, width - 16);

                int filled = (int) (
                        barWidth
                                * (double) character.getCurrHealth()
                                / character.getMaxHealth()
                );

                g.setColor(
                        new Color(211, 208, 196)
                );

                g.fillRect(
                        8,
                        height - 24,
                        barWidth,
                        7
                );

                g.setColor(INK);

                g.fillRect(
                        8,
                        height - 24,
                        filled,
                        7
                );

                g.drawRect(
                        8,
                        height - 24,
                        barWidth,
                        7
                );

                g.setFont(TEXT_FONT.deriveFont(11f));

                if (!character.isAlive()) {
                    g.drawString(
                            "Defeated",
                            8,
                            height - 4
                    );

                } else if (character.getMaxMana() > 0) {
                    g.drawString(
                            "MP " + character.getCurrMana()
                                    + "/" + character.getMaxMana(),
                            8,
                            height - 4
                    );
                }

            } finally {
                g.dispose();
            }
        }
    }
}