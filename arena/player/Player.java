package arena.player;

import arena.characters.GameCharacter;

import java.util.ArrayList;
import java.util.List;

/** A player owns a team of characters. */
public class Player {

    private final String name;
    private final List<GameCharacter> team = new ArrayList<>();

    public Player(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be blank.");
        }
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addCharacter(GameCharacter character) {
        if (character == null) {
            throw new IllegalArgumentException("A character is required.");
        }
        if (team.contains(character)) {
            throw new IllegalArgumentException("A character cannot be added twice.");
        }
        team.add(character);
    }

    public List<GameCharacter> getTeam() {
        return List.copyOf(team);
    }

    public List<GameCharacter> getAliveCharacters() {
        return team.stream().filter(GameCharacter::isAlive).toList();
    }

    public boolean isDefeated() {
        return getAliveCharacters().isEmpty();
    }
}
