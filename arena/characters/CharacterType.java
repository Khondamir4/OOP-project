package arena.characters;

/** Registered playable character types and their factories. */
public enum CharacterType {
    WARRIOR("Warrior"),
    MAGE("Mage"),
    ARCHER("Archer");

    private final String displayName;

    CharacterType(String displayName) {
        this.displayName = displayName;
    }

    public GameCharacter create() {
        switch (this) {
            case WARRIOR:
                return new Warrior();
            case MAGE:
                return new Mage();
            case ARCHER:
                return new Archer();
            default:
                throw new IllegalStateException("Unsupported character type: " + this);
        }
    }

    public String displayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
