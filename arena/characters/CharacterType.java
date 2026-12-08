package arena.characters;

import java.util.function.Supplier;

/** Registered playable character types and their factories. */
public enum CharacterType {
    WARRIOR("Warrior", Warrior::new),
    MAGE("Mage", Mage::new),
    ARCHER("Archer", Archer::new);

    private final String displayName;
    private final Supplier<GameCharacter> creator;

    CharacterType(String displayName, Supplier<GameCharacter> creator) {
        this.displayName = displayName;
        this.creator = creator;
    }

    public GameCharacter create() {
        return creator.get();
    }

    public String displayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
