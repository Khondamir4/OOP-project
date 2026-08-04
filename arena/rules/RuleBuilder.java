package arena.rules;

import arena.characters.GameCharacter;

import java.util.List;
import java.util.Scanner;

/** Builds one player-defined rule through simple questions. */
public class RuleBuilder {

    private static final int MAX_ATTACK_OR_DEFENSE_BONUS = 10;
    private static final int MAX_MOVEMENT_BONUS = 2;
    private static final int MAX_DURATION = 3;

    private final Scanner scanner;

    public RuleBuilder(Scanner scanner) {
        this.scanner = scanner;
    }

    public Rule build() {
        String name = readLine("Rule name: ");
        if (name.isBlank()) {
            name = "Custom rule";
        }

        ConditionChoice condition = buildCondition("Condition");
        EffectChoice effect = buildEffect("Effect");
        Rule rule = new Rule(name, condition.condition(), effect.effect());
        String generatedExpression = "IF " + condition.expression()
                + " THEN " + effect.expression();

        System.out.println("Rule created successfully.");
        System.out.println("The program created: " + generatedExpression);
        return rule;
    }

    private ConditionChoice buildCondition(String label) {
        System.out.println("\n" + label + ": choose a statistic.");
        ConditionField field = chooseConditionField();
        OperatorChoice operator = chooseOperator();
        int value = readInt("Value (" + field.minimum() + "-" + field.maximum() + "): ",
                field.minimum(), field.maximum());
        Condition condition = new ComparisonCondition(field.field(), operator.operator(),
                Integer.toString(value));
        String expression = field.token() + " " + operator.symbol() + " " + value;
        return new ConditionChoice(condition, expression);
    }

    private ConditionField chooseConditionField() {
        List<ConditionField> fields = List.of(
                new ConditionField("HP", "hp", 0, 120, ComparisonCondition.Field.HP),
                new ConditionField("maximum HP", "maxhp", 1, 120,
                        ComparisonCondition.Field.MAX_HP),
                new ConditionField("MP", "mana", 0, 20, ComparisonCondition.Field.MANA),
                new ConditionField("maximum MP", "maxmana", 1, 20,
                        ComparisonCondition.Field.MAX_MANA),
                new ConditionField("attack", "attack", 0, 40, ComparisonCondition.Field.ATTACK),
                new ConditionField("defense", "defense", 0, 20,
                        ComparisonCondition.Field.DEFENSE),
                new ConditionField("movement", "movement", 0, 5,
                        ComparisonCondition.Field.MOVEMENT),
                new ConditionField("turn", "turn", 1, 100, ComparisonCondition.Field.TURN));

        for (int index = 0; index < fields.size(); index++) {
            System.out.println((index + 1) + ") " + fields.get(index).label());
        }
        return fields.get(readInt("Statistic: ", 1, fields.size()) - 1);
    }

    private OperatorChoice chooseOperator() {
        System.out.println("Comparison:");
        System.out.println("1) Less than (<)");
        System.out.println("2) Less than or equal to (<=)");
        System.out.println("3) Equal to (==)");
        System.out.println("4) Greater than or equal to (>=)");
        System.out.println("5) Greater than (>)");
        System.out.println("6) Not equal to (!=)");
        return switch (readInt("Comparison: ", 1, 6)) {
            case 1 -> new OperatorChoice(ComparisonCondition.Operator.LESS_THAN, "<");
            case 2 -> new OperatorChoice(ComparisonCondition.Operator.LESS_OR_EQUAL, "<=");
            case 3 -> new OperatorChoice(ComparisonCondition.Operator.EQUAL, "==");
            case 4 -> new OperatorChoice(ComparisonCondition.Operator.GREATER_OR_EQUAL, ">=");
            case 5 -> new OperatorChoice(ComparisonCondition.Operator.GREATER_THAN, ">");
            case 6 -> new OperatorChoice(ComparisonCondition.Operator.NOT_EQUAL, "!=");
            default -> throw new IllegalStateException("Unexpected comparison");
        };
    }

    private EffectChoice buildEffect(String label) {
        System.out.println("\n" + label + ": choose a statistic to increase.");
        EffectField field = chooseEffectField();
        int maximumBonus = field.token().equals("movement")
                ? MAX_MOVEMENT_BONUS : MAX_ATTACK_OR_DEFENSE_BONUS;
        int amount = readInt("Increase amount (1-" + maximumBonus + "): ", 1, maximumBonus);
        int duration = readInt("Duration in turns (1-" + MAX_DURATION + "): ", 1, MAX_DURATION);
        String turns = duration == 1 ? "TURN" : "TURNS";
        Effect effect = new StatEffect(field.stat(), amount, duration);
        String expression = field.token() + " += " + amount + " FOR " + duration + " " + turns;
        return new EffectChoice(effect, expression);
    }

    private EffectField chooseEffectField() {
        List<EffectField> fields = List.of(
                new EffectField("attack", "Attack", GameCharacter.Stat.ATTACK),
                new EffectField("defense", "Defense", GameCharacter.Stat.DEFENSE),
                new EffectField("movement", "Movement", GameCharacter.Stat.MOVEMENT));

        for (int index = 0; index < fields.size(); index++) {
            System.out.println((index + 1) + ") " + fields.get(index).label());
        }
        return fields.get(readInt("Effect statistic: ", 1, fields.size()) - 1);
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Input ended before the game finished.");
        }
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt, int minimum, int maximum) {
        while (true) {
            String raw = readLine(prompt);
            try {
                int value = Integer.parseInt(raw);
                if (value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // The message below handles both non-numbers and out-of-range values.
            }
            System.out.println("Enter a number from " + minimum + " to " + maximum + ".");
        }
    }

    private record ConditionField(String label, String token, int minimum, int maximum,
                                  ComparisonCondition.Field field) {
    }

    private record ConditionChoice(Condition condition, String expression) {
    }

    private record OperatorChoice(ComparisonCondition.Operator operator, String symbol) {
    }

    private record EffectField(String token, String label, GameCharacter.Stat stat) {
    }

    private record EffectChoice(Effect effect, String expression) {
    }
}
