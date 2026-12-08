package arena.characters;

/** Fragile character with a medium attack range. */
public class Mage extends GameCharacter {

    public Mage() {
        super(CharacterType.MAGE, 80, 24, 2);
    }

    @Override
    public int getAttackRange() {
        return 3;
    }
}
