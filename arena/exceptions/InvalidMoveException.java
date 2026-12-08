package arena.exceptions;

public class InvalidMoveException extends GameException {

    private static final long serialVersionUID = 1L;

    public InvalidMoveException(String message) {
        super(message);
    }
}

