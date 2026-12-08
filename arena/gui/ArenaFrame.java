package arena.gui;

import arena.characters.CharacterType;
import arena.characters.GameCharacter;
import arena.exceptions.GameException;
import arena.game.Position;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Main Swing window for the optional GUI version of Arena Battle. */
public final class ArenaFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final Color WINDOW_BACKGROUND = new Color(244, 246, 249);
    private static final Color BOARD_BACKGROUND = new Color(224, 229, 236);
    private static final Color EMPTY_CELL = new Color(250, 251, 253);
    private static final Color PLAYER_ONE_CELL = new Color(224, 238, 250);
    private static final Color PLAYER_TWO_CELL = new Color(251, 230, 231);
    private static final Color ACTIVE_BLUE = new Color(46, 111, 181);
    private static final Color VALID_GREEN = new Color(53, 145, 92);
    private static final Color VALID_RED = new Color(190, 76, 76);

    private enum ActionMode {
        NONE, MOVE, ATTACK
    }

    private static final String MENU = "menu";
    private static final String SETUP = "setup";
    private static final String GAME = "game";
    private static final String VICTORY = "victory";

    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private final JPanel gameBoard = new JPanel(new GridLayout(5, 5, 4, 4));
    private final JButton[][] boardButtons = new JButton[5][5];
    private final JLabel turnLabel = new JLabel(" ");
    private final JLabel playerIndicator = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel selectedStats = new JLabel("Select a character on the board.");
    private final JProgressBar hpBar = createProgressBar(new Color(66, 155, 93));
    private final JTextArea teamsArea = createTextArea(8);
    private final JTextArea logArea = createTextArea(12);
    private final JButton moveButton = new JButton("Move");
    private final JButton attackButton = new JButton("Attack");
    private final JLabel victoryLabel = new JLabel(" ", SwingConstants.CENTER);

    private SetupPanel playerOneSetup;
    private SetupPanel playerTwoSetup;
    private transient GuiGameSession session;
    private ActionMode actionMode = ActionMode.NONE;

    public ArenaFrame() {
        super("Arena Battle");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 720));
        setSize(1150, 780);
        setLocationRelativeTo(null);
        cardPanel.setBackground(WINDOW_BACKGROUND);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                if (session != null) {
                    refreshBoard();
                }
            }
        });

        cardPanel.add(createMenuPanel(), MENU);
        cardPanel.add(createSetupPanel(), SETUP);
        cardPanel.add(createGamePanel(), GAME);
        cardPanel.add(createVictoryPanel(), VICTORY);
        setContentPane(cardPanel);
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.insets = new Insets(10, 10, 10, 10);

        JLabel title = new JLabel("Arena Battle");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 34f));
        constraints.gridy = 0;
        panel.add(title, constraints);

        JButton newGame = new JButton("New game");
        newGame.setPreferredSize(new Dimension(180, 36));
        newGame.addActionListener(event -> showSetup());
        constraints.gridy = 1;
        panel.add(newGame, constraints);

        JButton exit = new JButton("Exit");
        exit.setPreferredSize(new Dimension(180, 36));
        exit.addActionListener(event -> dispose());
        constraints.gridy = 2;
        panel.add(exit, constraints);
        return panel;
    }

    private JPanel createSetupPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Set up the match", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        panel.add(title, BorderLayout.NORTH);

        JPanel players = new JPanel(new GridLayout(1, 2, 15, 0));
        playerOneSetup = new SetupPanel("Player 1");
        playerTwoSetup = new SetupPanel("Player 2");
        players.add(playerOneSetup);
        players.add(playerTwoSetup);
        panel.add(players, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton back = new JButton("Back");
        back.addActionListener(event -> showCard(MENU));
        JButton start = new JButton("Start match");
        start.addActionListener(event -> startMatch());
        buttons.add(back);
        buttons.add(start);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createGamePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(WINDOW_BACKGROUND);

        turnLabel.setFont(turnLabel.getFont().deriveFont(Font.BOLD, 20f));
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.add(turnLabel, BorderLayout.CENTER);
        playerIndicator.setOpaque(true);
        playerIndicator.setFont(playerIndicator.getFont().deriveFont(Font.BOLD, 12f));
        playerIndicator.setPreferredSize(new Dimension(110, 30));
        header.add(playerIndicator, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        createBoardButtons();
        gameBoard.setBorder(BorderFactory.createEmptyBorder(7, 7, 7, 7));
        gameBoard.setBackground(BOARD_BACKGROUND);
        panel.add(gameBoard, BorderLayout.CENTER);
        panel.add(createSidePanel(), BorderLayout.EAST);
        return panel;
    }

    private JPanel createSidePanel() {
        JPanel side = new JPanel(new BorderLayout(8, 8));
        side.setPreferredSize(new Dimension(350, 0));
        side.setOpaque(false);

        JPanel controls = new JPanel();
        controls.setLayout(new javax.swing.BoxLayout(controls, javax.swing.BoxLayout.Y_AXIS));
        controls.setBorder(BorderFactory.createTitledBorder("Selected character"));
        controls.setBackground(Color.WHITE);
        selectedStats.setVerticalAlignment(SwingConstants.TOP);
        selectedStats.setAlignmentX(LEFT_ALIGNMENT);
        selectedStats.setBorder(BorderFactory.createEmptyBorder(4, 4, 5, 4));
        controls.add(selectedStats);
        hpBar.setAlignmentX(LEFT_ALIGNMENT);
        controls.add(hpBar);
        controls.add(javax.swing.Box.createVerticalStrut(5));

        moveButton.addActionListener(event -> chooseAction(ActionMode.MOVE));
        attackButton.addActionListener(event -> chooseAction(ActionMode.ATTACK));
        styleActionButton(moveButton);
        styleActionButton(attackButton);
        JPanel actionButtons = new JPanel(new GridLayout(1, 2, 6, 0));
        actionButtons.setOpaque(false);
        actionButtons.setAlignmentX(LEFT_ALIGNMENT);
        actionButtons.add(moveButton);
        actionButtons.add(attackButton);
        controls.add(actionButtons);
        side.add(controls, BorderLayout.NORTH);

        teamsArea.setBorder(BorderFactory.createTitledBorder("Teams"));
        teamsArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        teamsArea.setMargin(new Insets(7, 8, 7, 8));
        teamsArea.setBackground(Color.WHITE);
        side.add(new JScrollPane(teamsArea), BorderLayout.CENTER);

        logArea.setBorder(BorderFactory.createTitledBorder("Game log"));
        logArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        logArea.setMargin(new Insets(7, 8, 7, 8));
        logArea.setBackground(Color.WHITE);
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setPreferredSize(new Dimension(0, 190));
        side.add(logScroll, BorderLayout.SOUTH);
        return side;
    }

    private JPanel createVictoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        victoryLabel.setFont(victoryLabel.getFont().deriveFont(Font.BOLD, 30f));
        panel.add(victoryLabel, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton newGame = new JButton("New game");
        newGame.addActionListener(event -> showSetup());
        JButton menu = new JButton("Main menu");
        menu.addActionListener(event -> showCard(MENU));
        buttons.add(newGame);
        buttons.add(menu);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private void createBoardButtons() {
        for (int row = 0; row < 5; row++) {
            for (int column = 0; column < 5; column++) {
                int selectedRow = row;
                int selectedColumn = column;
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(125, 105));
                button.setFont(button.getFont().deriveFont(Font.BOLD, 16f));
                button.setFocusPainted(false);
                button.setRolloverEnabled(false);
                button.setMargin(new Insets(5, 4, 5, 4));
                button.setVerticalTextPosition(SwingConstants.BOTTOM);
                button.setHorizontalTextPosition(SwingConstants.CENTER);
                button.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent event) {
                        button.setBackground(button.getBackground().brighter());
                    }

                    @Override
                    public void mouseExited(MouseEvent event) {
                        if (session != null) {
                            refreshBoard();
                        }
                    }
                });
                button.addActionListener(event -> handleBoardClick(
                        new Position(selectedRow, selectedColumn)));
                boardButtons[row][column] = button;
                gameBoard.add(button);
            }
        }
    }

    private void showSetup() {
        playerOneSetup.reset();
        playerTwoSetup.reset();
        showCard(SETUP);
    }

    private void startMatch() {
        try {
            session = new GuiGameSession(
                    playerOneSetup.getCharacters(), playerTwoSetup.getCharacters());
            actionMode = ActionMode.NONE;
            logArea.setText("Match started. Select a character on the board.\n");
            refreshGame();
            showCard(GAME);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showError(exception.getMessage());
        }
    }

    private void handleBoardClick(Position position) {
        if (session == null || session.isGameOver()) {
            return;
        }
        try {
            if (actionMode == ActionMode.NONE) {
                GameCharacter character = session.getCharacter(position);
                if (session.isActiveCharacter(character)) {
                    session.selectCharacter(character);
                    refreshGame();
                } else {
                    appendLog("Select a living character belonging to the active player.");
                }
                return;
            }

            List<String> messages;
            if (actionMode == ActionMode.MOVE) {
                messages = session.move(position);
            } else {
                GameCharacter target = session.getCharacter(position);
                messages = session.attack(target);
            }
            appendMessages(messages);
            actionMode = ActionMode.NONE;
            refreshGame();
            if (session.isGameOver()) {
                showVictory();
            }
        } catch (GameException | IllegalArgumentException exception) {
            appendLog("Invalid action: " + exception.getMessage());
        }
    }

    private void chooseAction(ActionMode mode) {
        if (session == null || !session.hasSelectedCharacter()) {
            appendLog("Select a character first.");
            return;
        }
        actionMode = mode;
        refreshBoard();
        if (mode == ActionMode.MOVE) {
            appendLog("Click a destination cell.");
        } else {
            appendLog("Click an opponent within attack range.");
        }
    }

    private void refreshGame() {
        if (session == null) {
            return;
        }
        turnLabel.setText("Turn " + session.getTurn() + " — "
                + session.getActivePlayerName() + "'s turn");
        boolean playerOneTurn = session.isPlayerOneActive();
        playerIndicator.setText(playerOneTurn ? "PLAYER 1" : "PLAYER 2");
        playerIndicator.setForeground(playerOneTurn
                ? new Color(35, 82, 130) : new Color(135, 50, 55));
        playerIndicator.setBackground(playerOneTurn
                ? new Color(220, 236, 250) : new Color(250, 224, 226));
        refreshBoard();
        refreshStats();
        refreshTeams();
        boolean enabled = session.hasSelectedCharacter() && !session.isGameOver();
        moveButton.setEnabled(enabled);
        attackButton.setEnabled(enabled);
    }

    private void refreshBoard() {
        for (int row = 0; row < 5; row++) {
            for (int column = 0; column < 5; column++) {
                Position position = new Position(row, column);
                GameCharacter character = session.getCharacter(position);
                JButton button = boardButtons[row][column];
                button.setIcon(null);
                button.setText("");
                if (character != null) {
                    boolean playerOneCharacter = session.isPlayerOneCharacter(character);
                    String playerMark = playerOneCharacter ? "P1" : "P2";
                    button.setIcon(GameIconFactory.character(
                            character.getType(), boardIconSize(button)));
                    button.setText("<html><center>" + playerMark + " · "
                            + escape(character.getName()) + "</center></html>");
                    button.setToolTipText(character.toString());
                    button.setBackground(playerOneCharacter
                            ? PLAYER_ONE_CELL : PLAYER_TWO_CELL);
                } else {
                    button.setToolTipText("Empty cell (" + row + ", " + column + ")");
                    button.setBackground(EMPTY_CELL);
                }
                button.setBorder(boardBorder(position, character));
            }
        }
    }

    private void refreshStats() {
        GameCharacter character = session.getSelectedCharacter();
        if (character == null) {
            selectedStats.setText("Select a character on the board.");
            hpBar.setVisible(false);
            return;
        }
        String html = "<html><b>" + escape(character.getName()) + " ("
                + character.getType().displayName() + ")</b><br>"
                + "HP: " + character.getHealth() + "/" + character.getMaxHealth() + "<br>"
                + "Attack: " + character.getAttack() + "<br>"
                + "Movement: " + character.getMovement() + "<br>"
                + "Attack range: " + character.getAttackRange() + "</html>";
        selectedStats.setText(html);
        hpBar.setVisible(true);
        hpBar.setMaximum(character.getMaxHealth());
        hpBar.setValue(character.getHealth());
        hpBar.setString("HP " + character.getHealth() + "/" + character.getMaxHealth());
    }

    private void refreshTeams() {
        teamsArea.setText(formatTeam(session.getActivePlayerName(), session.getActiveTeam())
                + "\n" + formatTeam(session.getOpponentName(), session.getOpponentTeam()));
    }

    private javax.swing.border.Border boardBorder(Position position, GameCharacter character) {
        if (actionMode == ActionMode.MOVE && session.isValidMoveDestination(position)) {
            return BorderFactory.createLineBorder(VALID_GREEN, 3);
        }
        if (actionMode == ActionMode.ATTACK
                && character != null && session.getAvailableTargets().contains(character)) {
            return BorderFactory.createLineBorder(VALID_RED, 3);
        }
        if (character != null && character == session.getSelectedCharacter()) {
            return BorderFactory.createLineBorder(ACTIVE_BLUE, 3);
        }
        if (character != null) {
            Color playerColor = session.isPlayerOneCharacter(character)
                    ? new Color(93, 145, 193) : new Color(193, 102, 106);
            return BorderFactory.createLineBorder(playerColor, 2);
        }
        return BorderFactory.createLineBorder(new Color(204, 211, 220), 1);
    }

    private int boardIconSize(JButton button) {
        int available = Math.min(button.getWidth(), button.getHeight());
        if (available <= 0) {
            return 58;
        }
        return Math.max(42, Math.min(72, available / 2));
    }

    private String formatTeam(String playerName, List<GameCharacter> team) {
        StringBuilder result = new StringBuilder(playerName).append("\n");
        for (GameCharacter character : team) {
            result.append("  ").append(character);
            if (!character.isAlive()) {
                result.append(" [DEFEATED]");
            }
            result.append('\n');
        }
        return result.toString();
    }

    private void showVictory() {
        victoryLabel.setText(session.getWinnerName() + " wins the match!");
        showCard(VICTORY);
    }

    private void appendMessages(List<String> messages) {
        for (String message : messages) {
            appendLog(message);
        }
    }

    private void appendLog(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void showCard(String card) {
        cards.show(cardPanel, card);
    }

    private void showError(String message) {
        javax.swing.JOptionPane.showMessageDialog(this, message,
                "Invalid setup", javax.swing.JOptionPane.WARNING_MESSAGE);
    }

    private static JTextArea createTextArea(int rows) {
        JTextArea area = new JTextArea(rows, 24);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    private static JProgressBar createProgressBar(Color foreground) {
        JProgressBar bar = new JProgressBar();
        bar.setStringPainted(true);
        bar.setForeground(foreground);
        bar.setPreferredSize(new Dimension(0, 22));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        bar.setVisible(false);
        return bar;
    }

    private static void styleActionButton(JButton button) {
        button.setFocusPainted(false);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 12f));
        button.setPreferredSize(new Dimension(100, 34));
        button.setMinimumSize(new Dimension(88, 32));
        button.setMargin(new Insets(4, 5, 4, 5));
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private final class SetupPanel extends JPanel {

        private static final long serialVersionUID = 1L;

        private final transient CharacterRow[] rows = {new CharacterRow(), new CharacterRow()};

        private SetupPanel(String title) {
            setBorder(BorderFactory.createTitledBorder(title));
            setLayout(new GridBagLayout());
            addLabelAndComponent(0, "Player", new JLabel(title));
            for (int index = 0; index < rows.length; index++) {
                addLabelAndComponent(1 + index, "Character " + (index + 1), rows[index].type);
            }
            reset();
        }

        private void reset() {
            rows[0].type.setSelectedItem(CharacterType.WARRIOR);
            rows[1].type.setSelectedItem(CharacterType.MAGE);
        }

        private List<GuiGameSession.CharacterSetup> getCharacters() {
            List<GuiGameSession.CharacterSetup> result = new ArrayList<>();
            for (CharacterRow row : rows) {
                CharacterType type = (CharacterType) row.type.getSelectedItem();
                result.add(new GuiGameSession.CharacterSetup(type));
            }
            return result;
        }

        private void addLabelAndComponent(int row, String label, java.awt.Component component) {
            GridBagConstraints labelConstraints = constraints(row);
            labelConstraints.gridx = 0;
            add(new JLabel(label), labelConstraints);

            GridBagConstraints componentConstraints = constraints(row);
            componentConstraints.gridx = 1;
            componentConstraints.weightx = 1;
            componentConstraints.fill = GridBagConstraints.HORIZONTAL;
            add(component, componentConstraints);
        }

        private GridBagConstraints constraints(int row) {
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridy = row;
            constraints.anchor = GridBagConstraints.LINE_START;
            constraints.insets = new Insets(5, 5, 5, 5);
            return constraints;
        }
    }

    private static final class CharacterRow {
        private final JComboBox<CharacterType> type =
                new JComboBox<>(CharacterType.values());
    }
}
