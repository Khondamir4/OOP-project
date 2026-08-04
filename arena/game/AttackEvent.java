package arena.game;

import arena.characters.GameCharacter;
import arena.exceptions.GameException;

/** A normal attack event. */
public record AttackEvent(GameCharacter actor, GameCharacter target, Board board)
        implements GameEvent {

    @Override
    public String execute() throws GameException {
        int damage = actor.attack(target, board);
        return actor.getName() + " dealt " + damage
                + " damage to " + target.getName() + ".";
    }
}
