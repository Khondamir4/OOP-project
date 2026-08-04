package arena.tests;

import arena.bonuses.AttackBonus;
import arena.bonuses.HealingBonus;
import arena.characters.Archer;
import arena.characters.GameCharacter;
import arena.characters.Mage;
import arena.characters.Warrior;
import arena.game.Board;
import arena.game.MoveEvent;
import arena.game.Position;
import arena.game.TurnEngine;
import arena.player.Player;
import arena.rules.Rule;
import arena.rules.RuleBuilder;
import arena.rules.ComparisonCondition;
import arena.rules.RuleEngine;
import arena.rules.StatEffect;

/** Small standard-library checks for the most important game behaviors. */
public final class SmokeTests {

    private SmokeTests() {
    }

    public static void main(String[] args) throws Exception {
        testNormalAttackAndSpecialAbility();
        testArcherRangeAndSpecialAbility();
        testDefeatedCellIsReleased();
        testOneUseBonuses();
        testPlayerDefinedRules();
        testRuleLimits();
        testRuleActivationAndDuration();
        testEventEngine();
        System.out.println("All smoke tests passed.");
    }

    private static void testNormalAttackAndSpecialAbility() throws Exception {
        Board board = new Board(5, 5);
        Warrior warrior = new Warrior("warrior");
        Mage mage = new Mage("mage");
        board.place(warrior, new Position(0, 0));
        board.place(mage, new Position(0, 1));

        check(warrior.attack(mage, board) == 17, "Warrior normal damage should be 17.");

        Board specialBoard = new Board(5, 5);
        Warrior specialWarrior = new Warrior("special warrior");
        Mage specialMage = new Mage("special mage");
        specialBoard.place(specialWarrior, new Position(0, 0));
        specialBoard.place(specialMage, new Position(0, 1));
        check(specialWarrior.useSpecialAbility(specialMage, specialBoard) == 27,
                "Warrior special damage should be 27 against a Mage.");
        check(specialWarrior.getMana() == 0, "Warrior special should use all mana.");
    }

    private static void testDefeatedCellIsReleased() throws Exception {
        Board board = new Board(5, 5);
        Mage mage = new Mage("mage");
        Position position = new Position(0, 0);
        board.place(mage, position);
        mage.takeDamage(mage.getMaxHealth());
        board.removeDefeatedCharacters();
        check(board.getCharacter(position) == null, "A defeated character must leave its cell.");
    }

    private static void testArcherRangeAndSpecialAbility() throws Exception {
        Board board = new Board(5, 5);
        Archer archer = new Archer("archer");
        Warrior warrior = new Warrior("warrior");
        board.place(archer, new Position(0, 0));
        board.place(warrior, new Position(0, 4));

        check(archer.getAttackRange() == 4, "Archer range should be 4 cells.");
        check(archer.attack(warrior, board) == 10, "Archer normal damage should be 10.");
        check(archer.useSpecialAbility(warrior, board) == 28,
                "Archer special damage should ignore defense.");
        check(archer.getMana() == 0, "Archer special should use all mana.");
    }

    private static void testRuleActivationAndDuration() throws Exception {
        Board board = new Board(5, 5);
        Player player = new Player("player");
        Warrior warrior = new Warrior("warrior");
        board.place(warrior, new Position(0, 0));
        player.addCharacter(warrior);
        Rule rule = new Rule("Turn attack",
                new ComparisonCondition(ComparisonCondition.Field.TURN,
                        ComparisonCondition.Operator.EQUAL, "1"),
                new StatEffect(GameCharacter.Stat.ATTACK, 5, 2));
        player.addRule(rule);
        RuleEngine engine = new RuleEngine();

        check(engine.evaluate(player, 1).size() == 1, "The rule should trigger on turn 1.");
        check(warrior.getEffectiveAttack() == 25, "The rule should add 5 attack.");
        check(engine.evaluate(player, 1).isEmpty(),
                "An active rule effect should not be reported as newly applied.");
        warrior.tickModifiers();
        check(engine.evaluate(player, 2).isEmpty(), "The rule should not trigger on turn 2.");
        warrior.tickModifiers();
        check(warrior.getEffectiveAttack() == 20, "The modifier should expire after two turns.");
    }

    private static void testPlayerDefinedRules() throws Exception {
        String firstRuleInput = "low-health\n1\n2\n60\n1\n5\n2\n";
        String secondRuleInput = "zero-mana\n3\n3\n0\n1\n5\n2\n";
        Rule firstRule = new RuleBuilder(new java.util.Scanner(firstRuleInput)).build();
        Rule secondRule = new RuleBuilder(new java.util.Scanner(secondRuleInput)).build();

        check(!firstRule.toString().equals(secondRule.toString()),
                "Different player choices should create different rules.");
        check(firstRule.toString().contains("hp <= 60"),
                "The first player-defined rule should contain its chosen condition.");
        check(secondRule.toString().contains("mana == 0"),
                "The second player-defined rule should contain its chosen condition.");
    }

    private static void testRuleLimits() throws Exception {
        boolean rejected = false;
        try {
            new StatEffect(GameCharacter.Stat.ATTACK, 11, 2);
        } catch (IllegalArgumentException exception) {
            rejected = true;
        }
        check(rejected, "An attack bonus above the safe limit must be rejected.");
    }

    private static void testOneUseBonuses() throws Exception {
        Board board = new Board(5, 5);
        Warrior warrior = new Warrior("warrior");
        board.place(warrior, new Position(0, 0));
        board.placeBonus(new AttackBonus(5, 2), new Position(0, 1));

        String attackMessage = new MoveEvent(warrior, board, new Position(0, 1)).execute();
        check(attackMessage.contains("attack bonus"), "Movement should collect an attack bonus.");
        check(board.getBonus(new Position(0, 1)) == null, "An attack bonus must be used once.");
        check(warrior.getEffectiveAttack() == 25, "An attack bonus should increase attack by 5.");

        board.placeBonus(new HealingBonus(20), new Position(0, 2));
        String fullHealthMessage = new MoveEvent(warrior, board, new Position(0, 2)).execute();
        check(fullHealthMessage.contains("cannot use the healing bonus yet"),
                "A full-health character should not use a healing bonus.");
        check(board.getBonus(new Position(0, 2)) != null,
                "A healing bonus should remain when HP is full.");

        new MoveEvent(warrior, board, new Position(0, 3)).execute();
        warrior.takeDamage(30);
        new MoveEvent(warrior, board, new Position(0, 2)).execute();
        check(warrior.getHealth() == 110, "A healing bonus should restore 20 HP.");
        check(board.getBonus(new Position(0, 2)) == null, "A healing bonus must be used once.");
    }

    private static void testEventEngine() throws Exception {
        Board board = new Board(5, 5);
        Warrior warrior = new Warrior("warrior");
        board.place(warrior, 0, 0);
        TurnEngine engine = new TurnEngine();
        engine.submit(new MoveEvent(warrior, board, new Position(0, 1)));
        engine.submit(new MoveEvent(warrior, board, new Position(0, 2)));
        check(engine.process().size() == 2, "The event engine should process events in order.");
        check(warrior.getPosition().equals(new Position(0, 2)),
                "The queued move events should be processed in FIFO order.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
