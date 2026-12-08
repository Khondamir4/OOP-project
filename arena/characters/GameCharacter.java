package arena.characters;

import arena.exceptions.GameException;
import arena.exceptions.InvalidActionException;
import arena.exceptions.InvalidMoveException;
import arena.game.Board;
import arena.game.Position;

/** Shared state and behavior for every playable character. */
public abstract class GameCharacter {

    // Fields
    private final CharacterType type;
    private final int maxHealth;
    private final int attack;
    private final int movement;
    private int health;

    // Constructor
    protected GameCharacter(CharacterType type, int maxHealth, int attack, int movement) {
        if (type == null) {
            throw new IllegalArgumentException("Character type is required.");
        }
        if (maxHealth <= 0 || attack <= 0 || movement <= 0) {
            throw new IllegalArgumentException("Character statistics must be positive.");
        }
        this.type = type;
        this.maxHealth = maxHealth;
        this.attack = attack;
        this.movement = movement;
        this.health = maxHealth;
    }

    // Getters
    public String getName() {
        return type.displayName();
    }

    public CharacterType getType() {
        return type;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getAttack() {
        return attack;
    }

    public int getMovement() {
        return movement;
    }

    // Character state
    public boolean isAlive() {
        return health > 0;
    }

    private void takeDamage(int amount) {
        health = Math.max(0, health - Math.max(0, amount));
    }

    // Movement and combat
    public void move(Board board, Position destination) throws GameException {
        ensureAlive();
        if (board == null) {
            throw new InvalidMoveException("A board is required.");
        }
        board.move(this, destination);
    }

    public int attack(GameCharacter target, Board board) throws GameException {
        ensureAlive();
        validateTarget(target);
        if (board == null) {
            throw new InvalidActionException("A board is required.");
        }
        validatePlacedOnBoard(this, board, "The attacker");
        validatePlacedOnBoard(target, board, "The target");
        validateRange(target, board);
        target.takeDamage(attack);
        return attack;
    }

    public boolean isInAttackRange(GameCharacter target, Board board) {
        if (target == null || board == null) {
            return false;
        }
        Position position = board.getPosition(this);
        Position targetPosition = board.getPosition(target);
        return position != null
                && targetPosition != null
                && position.distanceTo(targetPosition) <= getAttackRange();
    }

    // Polymorphic methods
    public int getAttackRange() {
        return 1;
    }

    // Private validation helpers
    private void validateRange(GameCharacter target, Board board) throws InvalidActionException {
        if (!isInAttackRange(target, board)) {
            throw new InvalidActionException(getName() + " is out of attack range. "
                    + getAttackRange() + " cell(s) maximum.");
        }
    }

    private void validatePlacedOnBoard(GameCharacter character, Board board, String role)
            throws InvalidActionException {
        if (board.getPosition(character) == null) {
            throw new InvalidActionException(role + " must be placed on the supplied board.");
        }
    }

    private void validateTarget(GameCharacter target) throws InvalidActionException {
        if (target == null) {
            throw new InvalidActionException("A target is required.");
        }
        if (!target.isAlive()) {
            throw new InvalidActionException(target.getName() + " is already defeated.");
        }
        if (target == this) {
            throw new InvalidActionException("A character cannot target itself.");
        }
    }

    // Object methods
    @Override
    public String toString() {
        return getName() + " (" + health + "/" + maxHealth + " HP)";
    }

    private void ensureAlive() throws InvalidActionException {
        if (!isAlive()) {
            throw new InvalidActionException(getName() + " is defeated and cannot act.");
        }
    }
}
