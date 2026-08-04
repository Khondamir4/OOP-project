package arena.rules;

/** A new rule composed at runtime from a player's condition and effect choices. */
public class Rule {

    private final String name;
    private final Condition condition;
    private final Effect effect;

    public Rule(String name, Condition condition, Effect effect) {
        this.name = name;
        this.condition = condition;
        this.effect = effect;
    }

    public String getName() {
        return name;
    }

    public boolean evaluate(RuleContext context) {
        if (!condition.test(context)) {
            return false;
        }
        return effect.apply(context);
    }

    @Override
    public String toString() {
        return name + ": IF " + condition.describe() + " THEN "
                + effect.describe();
    }
}
