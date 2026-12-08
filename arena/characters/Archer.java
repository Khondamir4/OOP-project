package arena.characters;

/** Balanced character with the longest attack range. */
public class Archer extends GameCharacter {

    public Archer() {
        super(CharacterType.ARCHER, 100, 18, 3);
    }

    @Override
    public int getAttackRange() {
        return 4;
    }
}
