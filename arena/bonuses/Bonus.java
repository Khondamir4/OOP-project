package arena.bonuses;

import arena.characters.GameCharacter;

/** A one-use object that a character collects by moving onto its cell. */
public interface Bonus {

    char getSymbol();

    String getName();

    default boolean canCollect(GameCharacter character) {
        return true;
    }

    String collect(GameCharacter character);
}
