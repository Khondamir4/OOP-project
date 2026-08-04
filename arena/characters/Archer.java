package arena.characters;

import arena.exceptions.GameException;
import arena.game.Board;

/** Ranged character with a defense-ignoring long shot. */
public class Archer extends GameCharacter {

    public Archer(String name) {
        super(name, 100, 15, 18, 5, 3);
    }

    @Override
    public char getSymbol() {
        return 'A';
    }

    @Override
    public int getAttackRange() {
        return 4;
    }

    @Override
    public int useSpecialAbility(GameCharacter target, Board board) throws GameException {
        validateAbilityTarget(target, board);
        spendMana(15);
        return attackWithBonus(target, board, 10, true);
    }
}
