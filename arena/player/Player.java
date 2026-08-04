package arena.player;

import arena.characters.GameCharacter;
import arena.exceptions.InvalidActionException;
import arena.rules.Rule;

import java.util.ArrayList;
import java.util.List;

/** A player owns a team and the rules that player defines. */
public class Player {

    private final String name;
    private final List<GameCharacter> team = new ArrayList<>();
    private final List<Rule> rules = new ArrayList<>();

    public Player(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addCharacter(GameCharacter character) {
        team.add(character);
    }

    public List<GameCharacter> getTeam() {
        return List.copyOf(team);
    }

    public List<GameCharacter> getAliveCharacters() {
        return team.stream().filter(GameCharacter::isAlive).toList();
    }

    public void addRule(Rule rule) throws InvalidActionException {
        boolean duplicate = rules.stream()
                .anyMatch(existing -> existing.getName().equalsIgnoreCase(rule.getName()));
        if (duplicate) {
            throw new InvalidActionException("A rule with that name already exists.");
        }
        rules.add(rule);
    }

    public List<Rule> getRules() {
        return List.copyOf(rules);
    }

    public boolean isDefeated() {
        return getAliveCharacters().isEmpty();
    }
}

