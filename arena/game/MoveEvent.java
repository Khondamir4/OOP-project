package arena.game;

import arena.characters.GameCharacter;
import arena.exceptions.GameException;

/** A character movement event. */
public record MoveEvent(GameCharacter actor, Board board, Position destination)
        implements GameEvent {

    @Override
    public String execute() throws GameException {
        actor.move(board, destination);
        return actor.getName() + " moved to " + destination + ".";
    }
}
