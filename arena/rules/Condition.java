package arena.rules;

/** A condition written by the player and evaluated at runtime. */
public interface Condition {

    boolean test(RuleContext context);

    String describe();
}

