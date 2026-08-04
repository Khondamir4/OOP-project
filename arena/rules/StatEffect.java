package arena.rules;

import arena.characters.GameCharacter;

/** Adds a temporary attack, defense, or movement modifier. */
public class StatEffect implements Effect {

    private static final int MAX_ATTACK_OR_DEFENSE_BONUS = 10;
    private static final int MAX_MOVEMENT_BONUS = 2;
    private static final int MAX_DURATION = 3;

    private final GameCharacter.Stat stat;
    private final int amount;
    private final int duration;

    public StatEffect(GameCharacter.Stat stat, int amount, int duration) {
        if (stat == null) {
            throw new IllegalArgumentException("An effect statistic is required.");
        }
        int maximumAmount = stat == GameCharacter.Stat.MOVEMENT
                ? MAX_MOVEMENT_BONUS : MAX_ATTACK_OR_DEFENSE_BONUS;
        if (amount < 1 || amount > maximumAmount) {
            throw new IllegalArgumentException("The effect amount must be between 1 and "
                    + maximumAmount + ".");
        }
        if (duration < 1 || duration > MAX_DURATION) {
            throw new IllegalArgumentException("The effect duration must be between 1 and "
                    + MAX_DURATION + " turns.");
        }
        this.stat = stat;
        this.amount = amount;
        this.duration = duration;
    }

    @Override
    public boolean apply(RuleContext context) {
        return context.character().addModifier(stat, amount, duration);
    }

    @Override
    public String describe() {
        return stat.name().toLowerCase() + " += " + amount + " for " + duration + " turn(s)";
    }
}
