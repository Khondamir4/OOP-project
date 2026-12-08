package arena.exceptions;

/** Base checked exception for invalid game operations. */
public class GameException extends Exception {

    private static final long serialVersionUID = 1L;

    public GameException(String message) {
        super(message);
    }
}

