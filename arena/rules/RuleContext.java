package arena.rules;

import arena.characters.GameCharacter;

/** Read-only information available while a rule is evaluated. */
public record RuleContext(GameCharacter character, int turn) {
}
