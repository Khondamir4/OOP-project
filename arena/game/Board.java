package arena.game;

import arena.characters.GameCharacter;
import arena.exceptions.InvalidMoveException;
import arena.bonuses.Bonus;

/** Owns the board dimensions and character positions. */
public class Board {

    private final int width;
    private final int height;
    private final GameCharacter[][] occupants;
    private final Bonus[][] bonuses;

    public Board(int width, int height) {
        if (width < 3 || height < 3) {
            throw new IllegalArgumentException("The board must be at least 3 x 3.");
        }
        this.width = width;
        this.height = height;
        this.occupants = new GameCharacter[height][width];
        this.bonuses = new Bonus[height][width];
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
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

    public Bonus getBonus(Position position) {
        if (!isValid(position)) {
            throw new IllegalArgumentException("Invalid board position: " + position);
        }
        return bonuses[position.row()][position.column()];
    }

    public void place(GameCharacter character, Position position) throws InvalidMoveException {
        validateDestination(position);
        if (getCharacter(position) != null) {
            throw new InvalidMoveException("Position " + position + " is occupied.");
        }
        if (getBonus(position) != null) {
            throw new InvalidMoveException("Position " + position + " contains a bonus.");
        }
        occupants[position.row()][position.column()] = character;
        character.setPosition(position);
    }

    /** Convenience overload for callers that already have row and column values. */
    public void place(GameCharacter character, int row, int column) throws InvalidMoveException {
        place(character, new Position(row, column));
    }

    public void placeBonus(Bonus bonus, Position position) throws InvalidMoveException {
        if (bonus == null) {
            throw new IllegalArgumentException("A bonus is required.");
        }
        validateDestination(position);
        if (getCharacter(position) != null || getBonus(position) != null) {
            throw new InvalidMoveException("Position " + position + " is occupied.");
        }
        bonuses[position.row()][position.column()] = bonus;
    }

    public Bonus takeBonus(Position position) {
        Bonus bonus = getBonus(position);
        if (bonus != null) {
            bonuses[position.row()][position.column()] = null;
        }
        return bonus;
    }

    public void move(GameCharacter character, Position destination) throws InvalidMoveException {
        Position origin = character.getPosition();
        if (origin == null || getCharacter(origin) != character) {
            throw new InvalidMoveException(character.getName() + " is not placed on this board.");
        }
        validateDestination(destination);
        if (getCharacter(destination) != null) {
            throw new InvalidMoveException("Position " + destination + " is occupied.");
        }

        int cost = origin.distanceTo(destination);
        if (cost > character.getEffectiveMovement()) {
            throw new InvalidMoveException(character.getName() + " needs " + cost
                    + " movement points but has " + character.getEffectiveMovement() + ".");
        }

        occupants[origin.row()][origin.column()] = null;
        occupants[destination.row()][destination.column()] = character;
        character.setPosition(destination);
    }

    /** Removes defeated characters so their cells become available again. */
    public void removeDefeatedCharacters() {
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                GameCharacter character = occupants[row][column];
                if (character != null && !character.isAlive()) {
                    occupants[row][column] = null;
                    character.setPosition(null);
                }
            }
        }
    }

    private void validateDestination(Position position) throws InvalidMoveException {
        if (!isValid(position)) {
            throw new InvalidMoveException("Position " + position + " is outside the board.");
        }
    }

    public String render() {
        StringBuilder result = new StringBuilder("   ");
        for (int column = 0; column < width; column++) {
            result.append(column).append(' ');
        }
        result.append('\n');

        for (int row = 0; row < height; row++) {
            result.append(row).append("  ");
            for (int column = 0; column < width; column++) {
                GameCharacter character = occupants[row][column];
                Bonus bonus = bonuses[row][column];
                result.append(character != null ? character.getSymbol()
                                : bonus != null ? bonus.getSymbol() : '-')
                        .append(' ');
            }
            result.append('\n');
        }
        return result.toString();
    }
}
