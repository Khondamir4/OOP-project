package arena.rules;

import arena.player.Player;

import java.util.ArrayList;
import java.util.List;

/** Applies only a player's rules to that player's team. */
public class RuleEngine {

    public List<String> evaluate(Player player, int turn) {
        List<String> triggered = new ArrayList<>();
        for (var character : player.getAliveCharacters()) {
            RuleContext context = new RuleContext(character, turn);
            for (Rule rule : player.getRules()) {
                if (rule.evaluate(context)) {
                    triggered.add(rule.getName() + " affects " + character.getName());
                }
            }
        }
        return triggered;
    }
}
