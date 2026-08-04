package arena.rules;

/** A change performed when a player-defined rule matches. */
public interface Effect {

    boolean apply(RuleContext context);

    String describe();
}
