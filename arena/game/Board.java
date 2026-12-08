package arena.game;

import arena.characters.CharacterType;
import arena.characters.GameCharacter;
import arena.exceptions.InvalidMoveException;

/** Owns the board dimensions and character positions. */
public class Board {

    private final int width;
    private final int height;
    private final GameCharacter[][] occupants;

    public Board(int width, int height) {
        if (width < 3 || height < 3) {
            throw new IllegalArgumentException("The board must be at least 3 x 3.");
        }
        this.width = width;
        this.height = height;
        this.occupants = new GameCharacter[height][width];
    }

    public boolean isValid(Position position) {
        return position != null
                && position.row() >= 0 && position.row() < height
                && position.column() >= 0 && position.column() < width;
    }

    public GameCharacter getCharacter(Position position) {
        if (!isValid(position)) {
            throw new IllegalArgumentException("Invalid board position: " + position);
        }
        return occupants[position.row()][position.column()];
    }

    public Position getPosition(GameCharacter character) {
        if (character == null) {
            return null;
        }
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                if (occupants[row][column] == character) {
                    return new Position(row, column);
                }
            }
        }
        return null;
    }

    public GameCharacter place(CharacterType type, Position position) throws InvalidMoveException {
        if (type == null) {
            throw new InvalidMoveException("A character type is required.");
        }
        validateDestination(position);
        if (getCharacter(position) != null) {
            throw new InvalidMoveException("Position " + position + " is occupied.");
        }
        GameCharacter character = type.create();
        occupants[position.row()][position.column()] = character;
        return character;
    }

    /** Returns whether a move is valid without changing the board. */
    public boolean isValidMove(GameCharacter character, Position destination) {
        return movementError(character, destination) == null;
    }

    public void move(GameCharacter character, Position destination) throws InvalidMoveException {
        String error = movementError(character, destination);
        if (error != null) {
            throw new InvalidMoveException(error);
        }

        Position origin = getPosition(character);
        occupants[origin.row()][origin.column()] = null;
        occupants[destination.row()][destination.column()] = character;
    }

    /** Removes defeated characters so their cells become available again. */
    public void removeDefeatedCharacters() {
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                GameCharacter character = occupants[row][column];
                if (character != null && !character.isAlive()) {
                    occupants[row][column] = null;
                }
            }
        }
    }

    private void validateDestination(Position position) throws InvalidMoveException {
        if (!isValid(position)) {
            throw new InvalidMoveException("Position " + position + " is outside the board.");
        }
    }

    private String movementError(GameCharacter character, Position destination) {
        if (character == null) {
            return "A character is required.";
        }
        if (!character.isAlive()) {
            return character.getName() + " is defeated and cannot move.";
        }

        Position origin = getPosition(character);
        if (origin == null) {
            return character.getName() + " is not placed on this board.";
        }
        if (!isValid(destination)) {
            return "Position " + destination + " is outside the board.";
        }
        if (getCharacter(destination) != null) {
            return "Position " + destination + " is occupied.";
        }

        int cost = origin.distanceTo(destination);
        if (cost > character.getMovement()) {
            return character.getName() + " needs " + cost
                    + " movement points but has " + character.getMovement() + ".";
        }
        return null;
    }

}
