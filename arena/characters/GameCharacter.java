package arena.characters;

import arena.exceptions.GameException;
import arena.exceptions.InvalidActionException;
import arena.game.Board;
import arena.game.Position;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Shared state and behavior for every playable character. */
public abstract class GameCharacter {

    public enum Stat {
        ATTACK, DEFENSE, MOVEMENT
    }

    private static final class Modifier {
        private final Stat stat;
        private final int amount;
        private int turns;

        private Modifier(Stat stat, int amount, int turns) {
            this.stat = stat;
            this.amount = amount;
            this.turns = turns;
        }
    }

    private final String name;
    private final int maxHealth;
    private final int maxMana;
    private final int baseAttack;
    private final int baseDefense;
    private final int baseMovement;
    private int health;
    private int mana;
    private Position position;
    private final List<Modifier> modifiers = new ArrayList<>();

    protected GameCharacter(String name, int maxHealth, int maxMana,
                            int attack, int defense, int movement) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Character name cannot be blank.");
        }
        this.name = name;
        this.maxHealth = maxHealth;
        this.maxMana = maxMana;
        this.baseAttack = attack;
        this.baseDefense = defense;
        this.baseMovement = movement;
        this.health = maxHealth;
        this.mana = maxMana;
    }

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getMana() {
        return mana;
    }

    public int getMaxMana() {
        return maxMana;
    }

    public int getEffectiveAttack() {
        return baseAttack + modifierTotal(Stat.ATTACK);
    }

    public int getEffectiveDefense() {
        return baseDefense + modifierTotal(Stat.DEFENSE);
    }

    public int getEffectiveMovement() {
        return baseMovement + modifierTotal(Stat.MOVEMENT);
    }

    private int modifierTotal(Stat stat) {
        return modifiers.stream()
                .filter(modifier -> modifier.stat == stat)
                .mapToInt(modifier -> modifier.amount)
                .sum();
    }

    public boolean isAlive() {
        return health > 0;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public char getSymbol() {
        return '?';
    }

    public void move(Board board, Position destination) throws GameException {
        ensureAlive();
        board.move(this, destination);
    }

    public int attack(GameCharacter target, Board board) throws GameException {
        ensureAlive();
        validateTarget(target);
        validateRange(target, board);
        return dealDamage(target, getEffectiveAttack(), false);
    }

    protected int attackWithBonus(GameCharacter target, Board board, int bonus,
                                  boolean ignoresDefense) throws GameException {
        ensureAlive();
        validateTarget(target);
        validateRange(target, board);
        return dealDamage(target, getEffectiveAttack() + bonus, ignoresDefense);
    }

    protected void validateAbilityTarget(GameCharacter target, Board board) throws GameException {
        ensureAlive();
        validateTarget(target);
        validateRange(target, board);
    }

    public int getAttackRange() {
        return 1;
    }

    public boolean isInAttackRange(GameCharacter target, Board board) {
        return target != null
                && position != null
                && target.position != null
                && position.distanceTo(target.position) <= getAttackRange();
    }

    private void validateRange(GameCharacter target, Board board) throws InvalidActionException {
        if (board == null || !isInAttackRange(target, board)) {
            throw new InvalidActionException(name + " is out of attack range. "
                    + getAttackRange() + " cell(s) maximum.");
        }
    }

    private int dealDamage(GameCharacter target, int amount, boolean ignoresDefense) {
        int damage = ignoresDefense ? amount : Math.max(1, amount - target.getEffectiveDefense());
        target.takeDamage(damage);
        return damage;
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

    public void takeDamage(int amount) {
        health = Math.max(0, health - Math.max(0, amount));
    }

    public int heal(int amount) {
        int oldHealth = health;
        health = Math.min(maxHealth, health + Math.max(0, amount));
        return health - oldHealth;
    }

    protected void spendMana(int amount) throws InvalidActionException {
        if (mana < amount) {
            throw new InvalidActionException(name + " does not have enough mana.");
        }
        mana -= amount;
    }

    public abstract int useSpecialAbility(GameCharacter target, Board board) throws GameException;

    public boolean addModifier(Stat stat, int amount, int turns) {
        if (turns <= 0) {
            return false;
        }
        boolean alreadyActive = modifiers.stream()
                .anyMatch(modifier -> modifier.stat == stat);
        if (alreadyActive) {
            return false;
        }
        modifiers.add(new Modifier(stat, amount, turns));
        return true;
    }

    public void tickModifiers() {
        Iterator<Modifier> iterator = modifiers.iterator();
        while (iterator.hasNext()) {
            Modifier modifier = iterator.next();
            modifier.turns--;
            if (modifier.turns <= 0) {
                iterator.remove();
            }
        }
    }

    @Override
    public String toString() {
        return name + " (" + health + "/" + maxHealth + " HP, " + mana + "/" + maxMana + " MP)";
    }

    private void ensureAlive() throws InvalidActionException {
        if (!isAlive()) {
            throw new InvalidActionException(name + " is defeated and cannot act.");
        }
    }
}
