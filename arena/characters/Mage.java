package arena.characters;

import arena.exceptions.GameException;
import arena.game.Board;

/** Fragile character whose spell ignores the target's defense. */
public class Mage extends GameCharacter {

    public Mage(String name) {
        super(name, 80, 20, 24, 3, 2);
    }

    @Override
    public char getSymbol() {
        return 'M';
    }

    @Override
    public int getAttackRange() {
        return 3;
    }

    @Override
    public int useSpecialAbility(GameCharacter target, Board board) throws GameException {
        validateAbilityTarget(target, board);
        spendMana(20);
        return attackWithBonus(target, board, 8, true);
    }
}
