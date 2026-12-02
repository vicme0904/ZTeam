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
 * Displays both teams, character statistics,
 * battle messages, and action controls.
 */
public class BattlePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color PAPER =
            new Color(248, 246, 235);

    private static final Color INK =
            new Color(28, 28, 30);

    private static final Font TEXT_FONT =
            new Font(Font.MONOSPACED, Font.PLAIN, 14);

    private static final int BAR_HEIGHT = 16;
    private static final int BAR_GAP = 3;

    private static final int STATUS_HEIGHT =
            3 * BAR_HEIGHT + 2 * BAR_GAP;

    private static final int DEFENSE_DISPLAY_SCALE = 20;

    private static final Color HEALTH_COLOR =
            new Color(103, 169, 109);

    private static final Color HEALTH_MEDIUM =
            new Color(222, 177, 86);

    private static final Color HEALTH_LOW =
            new Color(207, 112, 106);

    private static final Color MANA_COLOR =
            new Color(105, 160, 210);

    private static final Color DEFENSE_COLOR =
            new Color(198, 174, 112);

    private static final Color BAR_BACKGROUND =
            new Color(220, 217, 204);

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

    private final JTextArea battleLog =
            new JTextArea(4, 35);

    private final JComboBox<String> actionSelector =
            new JComboBox<>(
                    new String[]{"Attack", "Special ability"}
            );

    private final JComboBox<GameCharacter> targetSelector =
            new JComboBox<>();

    private final JButton confirmButton =
            new JButton("Confirm");

    private final JButton passButton =
            new JButton("Pass turn");

    private final JButton continueButton =
            new JButton("Continue");

    private final Map<String, SpriteSheets> spriteCache =
            new HashMap<>();

    private final Map<String, Integer> spriteTopCache =
            new HashMap<>();

    private final Timer animationTimer;

    private GameCharacter currentCharacter;
    private long animationTick;

    /**
     * Creates the battle interface.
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

        JScrollPane logScroll =
                new JScrollPane(battleLog);

        logScroll.setBorder(
                BorderFactory.createEmptyBorder()
        );
        logScroll.getViewport().setBackground(PAPER);

        JPanel messages =
                new JPanel(new BorderLayout());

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
     * Displays the current combatants.
     *
     * @param party the party members
     * @param enemies the enemy members
     * @param current the current actor, or null after combat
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
     * @param text the heading
     */
    public void setTurnText(String text) {
        turnLabel.setText(text);
    }

    /**
     * Updates accessible descriptions of both teams.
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
     * Updates the legal targets for the selected action.
     *
     * @param targets the targets supplied by the controller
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
     * Displays the final result and enables continuation.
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
     * Starts sprite animation when the screen joins the window.
     */
    @Override
    public void addNotify() {
        super.addNotify();
        animationTimer.start();
    }

    /**
     * Stops sprite animation when the screen leaves the window.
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
     * Finds the highest visible sprite pixel across all idle frames.
     */
    private static int findSpriteTop(SpriteSheets sprites) {
        int top = sprites.getFrame(0).getHeight();

        for (int frame = 0; frame < sprites.getFrameCount(); frame++) {
            BufferedImage image = sprites.getFrame(frame);

            frameRows:
            for (int y = 0; y < top; y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    if ((image.getRGB(x, y) >>> 24) != 0) {
                        top = y;
                        break frameRows;
                    }
                }
            }
        }

        return top;
    }

    /**
     * Draws a labeled bar using the current model value.
     */
    private static void drawStatBar(
            Graphics2D g,
            String label,
            int value,
            int maximum,
            Color color,
            int x,
            int y,
            int width
    ) {
        double ratio = maximum <= 0
                ? 0
                : Math.max(
                0,
                Math.min(1, value / (double) maximum)
        );

        g.setColor(BAR_BACKGROUND);
        g.fillRect(x, y, width, BAR_HEIGHT);

        if (maximum > 0) {
            g.setColor(color);

            g.fillRect(
                    x,
                    y,
                    (int) Math.round(width * ratio),
                    BAR_HEIGHT
            );
        }

        g.setColor(INK);
        g.drawRect(x, y, width, BAR_HEIGHT);

        g.setFont(
                TEXT_FONT.deriveFont(Font.BOLD, 11f)
        );

        FontMetrics metrics = g.getFontMetrics();

        g.drawString(
                label,
                x + 5,
                y + (BAR_HEIGHT - metrics.getHeight()) / 2
                        + metrics.getAscent()
        );
    }

    /**
     * Draws one character and its HP, MP, and defense.
     */
    private final class CombatantCard extends JPanel {

        private static final long serialVersionUID = 1L;

        private final GameCharacter character;
        private final SpriteSheets sprites;
        private final boolean enemy;
        private final int footBaseline;
        private final int visibleHeight;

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

            int top = spriteTopCache.computeIfAbsent(
                    key,
                    value -> findSpriteTop(sprites)
            );

            visibleHeight = Math.max(
                    1,
                    footBaseline - top
            );

            setBackground(PAPER);

            getAccessibleContext().setAccessibleName(
                    character.getName()
            );

            getAccessibleContext().setAccessibleDescription(
                    "HP " + character.getCurrHealth()
                            + "/" + character.getMaxHealth()
                            + ", MP " + character.getCurrMana()
                            + "/" + character.getMaxMana()
                            + ", defense " + character.getDefense()
            );
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g =
                    (Graphics2D) graphics.create();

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

                boolean alive = character.isAlive();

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

                FontMetrics metrics =
                        g.getFontMetrics();

                int nameWidth =
                        width - 16 - (alive ? 0 : 24);

                if (metrics.stringWidth(name) > nameWidth) {
                    while (
                            name.length() > 1
                                    && metrics.stringWidth(name + "...")
                                    > nameWidth
                    ) {
                        name = name.substring(
                                0,
                                name.length() - 1
                        );
                    }

                    name += "...";
                }

                g.drawString(name, 8, 20);

                if (!alive) {
                    g.setColor(HEALTH_LOW);

                    g.setFont(
                            TEXT_FONT.deriveFont(Font.BOLD, 11f)
                    );

                    g.drawString(
                            "KO",
                            width - 24,
                            20
                    );
                }

                int barTop =
                        height - STATUS_HEIGHT - 8;

                int spriteFoot =
                        barTop - 8;

                int availableHeight =
                        Math.max(1, spriteFoot - 26);

                int scale = Math.max(
                        1,
                        Math.min(
                                3,
                                availableHeight / visibleHeight
                        )
                );

                int index = alive
                        ? (int) (
                        animationTick
                                % sprites.getFrameCount()
                )
                        : 0;

                BufferedImage sprite =
                        sprites.getFrame(index);

                int spriteWidth =
                        sprite.getWidth() * scale;

                int spriteHeight =
                        sprite.getHeight() * scale;

                int x =
                        width / 2 - spriteWidth / 2;

                int y =
                        spriteFoot - footBaseline * scale;

                Composite original = g.getComposite();

                if (!alive) {
                    g.setComposite(
                            AlphaComposite.getInstance(
                                    AlphaComposite.SRC_OVER,
                                    0.3f
                            )
                    );
                }

                g.drawImage(
                        sprite,
                        enemy ? x + spriteWidth : x,
                        y,
                        enemy ? -spriteWidth : spriteWidth,
                        spriteHeight,
                        null
                );

                g.setComposite(original);

                double healthRatio =
                        character.getCurrHealth()
                                / (double) character.getMaxHealth();

                Color healthColor = healthRatio <= 0.25
                        ? HEALTH_LOW
                        : healthRatio <= 0.5
                        ? HEALTH_MEDIUM
                        : HEALTH_COLOR;

                int barWidth =
                        Math.max(1, width - 16);

                drawStatBar(
                        g,
                        "HP " + character.getCurrHealth()
                                + "/" + character.getMaxHealth(),
                        character.getCurrHealth(),
                        character.getMaxHealth(),
                        healthColor,
                        8,
                        barTop,
                        barWidth
                );

                int manaTop =
                        barTop + BAR_HEIGHT + BAR_GAP;

                String manaText =
                        character.getMaxMana() > 0
                                ? "MP " + character.getCurrMana()
                                + "/" + character.getMaxMana()
                                : "MP --";

                drawStatBar(
                        g,
                        manaText,
                        character.getCurrMana(),
                        character.getMaxMana(),
                        MANA_COLOR,
                        8,
                        manaTop,
                        barWidth
                );

                drawStatBar(
                        g,
                        "DEF " + character.getDefense(),
                        character.getDefense(),
                        DEFENSE_DISPLAY_SCALE,
                        DEFENSE_COLOR,
                        8,
                        manaTop + BAR_HEIGHT + BAR_GAP,
                        barWidth
                );

            } finally {
                g.dispose();
            }
        }
    }
}