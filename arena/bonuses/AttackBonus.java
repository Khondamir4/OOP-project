package arena.bonuses;

import arena.characters.GameCharacter;

/** Temporarily increases a character's attack. */
public final class AttackBonus implements Bonus {

    private final int amount;
    private final int duration;

    public AttackBonus(int amount, int duration) {
        if (amount <= 0 || duration <= 0) {
            throw new IllegalArgumentException("Attack bonus values must be positive.");
        }
        this.amount = amount;
        this.duration = duration;
    }

    @Override
    public char getSymbol() {
        return '+';
    }

    @Override
    public String getName() {
        return "Attack bonus";
    }

    @Override
    public String collect(GameCharacter character) {
        boolean applied = character.addModifier(GameCharacter.Stat.ATTACK, amount, duration);
        if (!applied) {
            return character.getName() + " found an attack bonus, but already has an attack bonus active.";
        }
        return character.getName() + " collected an attack bonus: +" + amount
                + " attack for " + duration + " turns.";
    }
}
