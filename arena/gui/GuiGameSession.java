package arena.gui;

import arena.characters.CharacterType;
import arena.characters.GameCharacter;
import arena.exceptions.GameException;
import arena.game.AttackEvent;
import arena.game.Board;
import arena.game.GameEvent;
import arena.game.MoveEvent;
import arena.game.Position;
import arena.player.Player;

import java.util.List;

/** GUI-facing orchestration for one two-player match. */
public final class GuiGameSession {

    public record CharacterSetup(CharacterType type) {
    }

    private static final List<Position> PLAYER_ONE_POSITIONS = List.of(
            new Position(0, 0), new Position(1, 0));
    private static final List<Position> PLAYER_TWO_POSITIONS = List.of(
            new Position(4, 4), new Position(3, 4));

    private static final String PLAYER_ONE_NAME = "Player 1";
    private static final String PLAYER_TWO_NAME = "Player 2";

    private final Board board = new Board(5, 5);
    private final Player playerOne;
    private final Player playerTwo;

    private Player activePlayer;
    private int turn = 1;
    private GameCharacter selectedCharacter;
    private boolean gameOver;

    public GuiGameSession(List<CharacterSetup> playerOneCharacters,
                          List<CharacterSetup> playerTwoCharacters) {
        playerOne = new Player(PLAYER_ONE_NAME);
        playerTwo = new Player(PLAYER_TWO_NAME);

        createTeam(playerOne, playerOneCharacters, PLAYER_ONE_POSITIONS);
        createTeam(playerTwo, playerTwoCharacters, PLAYER_TWO_POSITIONS);
        activePlayer = playerOne;
    }

    public GameCharacter getCharacter(Position position) {
        return board.getCharacter(position);
    }

    public String getActivePlayerName() {
        return activePlayer.getName();
    }

    public List<GameCharacter> getActiveTeam() {
        return activePlayer.getTeam();
    }

    private Player getOpponent() {
        return activePlayer == playerOne ? playerTwo : playerOne;
    }

    public String getOpponentName() {
        return getOpponent().getName();
    }

    public List<GameCharacter> getOpponentTeam() {
        return getOpponent().getTeam();
    }

    public boolean isPlayerOneActive() {
        return activePlayer == playerOne;
    }

    public boolean isPlayerOneCharacter(GameCharacter character) {
        return character != null && playerOne.getTeam().contains(character);
    }

    public int getTurn() {
        return turn;
    }

    public GameCharacter getSelectedCharacter() {
        return selectedCharacter;
    }

    public boolean hasSelectedCharacter() {
        return selectedCharacter != null;
    }

    public boolean isActiveCharacter(GameCharacter character) {
        return character != null && activePlayer.getTeam().contains(character)
                && character.isAlive();
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public String getWinnerName() {
        if (!gameOver) {
            return null;
        }
        return (playerOne.isDefeated() ? playerTwo : playerOne).getName();
    }

    public void selectCharacter(GameCharacter character) throws GameException {
        if (gameOver) {
            throw new GameException("The match has already ended.");
        }
        if (!isActiveCharacter(character)) {
            throw new GameException("Choose a living character from the active player's team.");
        }
        selectedCharacter = character;
    }

    public List<GameCharacter> getAvailableTargets() {
        if (selectedCharacter == null) {
            return List.of();
        }
        return getOpponent().getAliveCharacters().stream()
                .filter(target -> selectedCharacter.isInAttackRange(target, board))
                .toList();
    }

    public boolean isValidMoveDestination(Position destination) {
        return board.isValidMove(selectedCharacter, destination);
    }

    public List<String> move(Position destination) throws GameException {
        requireSelectedCharacter();
        return execute(new MoveEvent(selectedCharacter, board, destination));
    }

    public List<String> attack(GameCharacter target) throws GameException {
        requireSelectedCharacter();
        requireTarget(target);
        return execute(new AttackEvent(selectedCharacter, target, board));
    }

    private List<String> execute(GameEvent event) throws GameException {
        String message = event.execute();
        board.removeDefeatedCharacters();
        Player opponent = getOpponent();

        if (activePlayer.isDefeated() || opponent.isDefeated()) {
            gameOver = true;
        } else {
            activePlayer = opponent;
            turn++;
        }
        selectedCharacter = null;
        return List.of(message);
    }

    private void requireSelectedCharacter() throws GameException {
        if (selectedCharacter == null) {
            throw new GameException("Select one of the active player's characters first.");
        }
    }

    private void requireTarget(GameCharacter target) throws GameException {
        if (!getAvailableTargets().contains(target)) {
            throw new GameException("Choose a living opponent within attack range.");
        }
    }

    private void createTeam(Player player, List<CharacterSetup> setup,
                            List<Position> positions) {
        if (setup == null || setup.size() != positions.size()) {
            throw new IllegalArgumentException("Each player must choose exactly two characters.");
        }
        for (int index = 0; index < setup.size(); index++) {
            CharacterSetup choice = setup.get(index);
            if (choice == null || choice.type() == null) {
                throw new IllegalArgumentException("Character type is required.");
            }
            try {
                GameCharacter character = board.place(choice.type(), positions.get(index));
                player.addCharacter(character);
            } catch (GameException exception) {
                throw new IllegalStateException("Could not place a starting character.", exception);
            }
        }
    }
}
