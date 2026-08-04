package arena.rules;

/** A generic comparison such as hp < 50 or turn >= 1. */
public class ComparisonCondition implements Condition {

    public enum Field {
        HP, MAX_HP, MANA, MAX_MANA, ATTACK, DEFENSE, MOVEMENT, TURN
    }

    public enum Operator {
        LESS_THAN, LESS_OR_EQUAL, GREATER_THAN, GREATER_OR_EQUAL, EQUAL, NOT_EQUAL
    }

    private final Field field;
    private final Operator operator;
    private final String value;

    public ComparisonCondition(Field field, Operator operator, String value) {
        this.field = field;
        this.operator = operator;
        this.value = value;
    }

    @Override
    public boolean test(RuleContext context) {
        double actual = numericValue(context);
        double expected = Double.parseDouble(value);
        return switch (operator) {
            case LESS_THAN -> actual < expected;
            case LESS_OR_EQUAL -> actual <= expected;
            case GREATER_THAN -> actual > expected;
            case GREATER_OR_EQUAL -> actual >= expected;
            case EQUAL -> actual == expected;
            case NOT_EQUAL -> actual != expected;
        };
    }

    private double numericValue(RuleContext context) {
        return switch (field) {
            case HP -> context.character().getHealth();
            case MAX_HP -> context.character().getMaxHealth();
            case MANA -> context.character().getMana();
            case MAX_MANA -> context.character().getMaxMana();
            case ATTACK -> context.character().getEffectiveAttack();
            case DEFENSE -> context.character().getEffectiveDefense();
            case MOVEMENT -> context.character().getEffectiveMovement();
            case TURN -> context.turn();
        };
    }

    @Override
    public String describe() {
        String symbol = switch (operator) {
            case LESS_THAN -> "<";
            case LESS_OR_EQUAL -> "<=";
            case GREATER_THAN -> ">";
            case GREATER_OR_EQUAL -> ">=";
            case EQUAL -> "==";
            case NOT_EQUAL -> "!=";
        };
        return field.name().toLowerCase() + " " + symbol + " " + value;
    }
}
