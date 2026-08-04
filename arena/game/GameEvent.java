package arena.game;

import arena.exceptions.GameException;

/** One action waiting to be executed by the turn engine. */
public interface GameEvent {

    String execute() throws GameException;
}
