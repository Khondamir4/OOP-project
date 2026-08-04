package arena.bonuses;

import arena.characters.GameCharacter;

/** Restores a limited amount of health once. */
public final class HealingBonus implements Bonus {

    private final int amount;

    public HealingBonus(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Healing amount must be positive.");
        }
        this.amount = amount;
    }

    @Override
    public char getSymbol() {
        return 'H';
    }

    @Override
    public String getName() {
        return "Healing bonus";
    }

    @Override
    public boolean canCollect(GameCharacter character) {
        return character.getHealth() < character.getMaxHealth();
    }

    @Override
    public String collect(GameCharacter character) {
        int healed = character.heal(amount);
        return character.getName() + " collected a healing bonus and recovered "
                + healed + " HP.";
    }
}
