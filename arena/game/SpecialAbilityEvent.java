package arena.game;

import arena.characters.GameCharacter;
import arena.exceptions.GameException;

/** A special ability event. */
public record SpecialAbilityEvent(GameCharacter actor, GameCharacter target, Board board)
        implements GameEvent {

    @Override
    public String execute() throws GameException {
        int damage = actor.useSpecialAbility(target, board);
        return actor.getName() + " dealt " + damage
                + " special damage to " + target.getName()
                + " (" + actor.getMana() + " MP remaining).";
    }
}
