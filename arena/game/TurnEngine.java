package arena.game;

import arena.exceptions.GameException;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/** Queues and dispatches game events in order. */
public class TurnEngine {

    private final Queue<GameEvent> events = new ArrayDeque<>();

    public void submit(GameEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("An event is required.");
        }
        events.add(event);
    }

    public List<String> process() throws GameException {
        List<String> messages = new ArrayList<>();
        while (!events.isEmpty()) {
            GameEvent event = events.remove();
            messages.add(event.execute());
        }
        return messages;
    }
}
