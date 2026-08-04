package arena.game;

import arena.characters.GameCharacter;
import arena.bonuses.Bonus;
import arena.exceptions.GameException;

/** A character movement event. */
public record MoveEvent(GameCharacter actor, Board board, Position destination)
        implements GameEvent {

    @Override
    public String execute() throws GameException {
        actor.move(board, destination);
        Bonus bonus = board.getBonus(destination);
        String message = actor.getName() + " moved to " + destination + ".";
        if (bonus != null) {
            if (bonus.canCollect(actor)) {
                board.takeBonus(destination);
                message += " " + bonus.collect(actor);
            } else {
                message += " " + actor.getName() + " cannot use the "
                        + bonus.getName().toLowerCase() + " yet.";
            }
        }
        return message;
    }
}
