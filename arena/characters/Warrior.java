package arena.characters;

import arena.exceptions.GameException;
import arena.game.Board;

/** Strong close-range character with a powerful physical strike. */
public class Warrior extends GameCharacter {

    public Warrior(String name) {
        super(name, 120, 10, 20, 8, 3);
    }

    @Override
    public char getSymbol() {
        return 'W';
    }

    @Override
    public int useSpecialAbility(GameCharacter target, Board board) throws GameException {
        validateAbilityTarget(target, board);
        spendMana(10);
        return attackWithBonus(target, board, 10, false);
    }
}
