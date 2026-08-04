package arena.exceptions;

/** Base checked exception for invalid game operations. */
public class GameException extends Exception {

    public GameException(String message) {
        super(message);
    }
}

