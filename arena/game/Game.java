package arena.game;

import arena.bonuses.AttackBonus;
import arena.bonuses.HealingBonus;
import arena.characters.GameCharacter;
import arena.characters.Archer;
import arena.characters.Mage;
import arena.characters.Warrior;
import arena.exceptions.GameException;
import arena.player.Player;
import arena.rules.Rule;
import arena.rules.RuleBuilder;
import arena.rules.RuleEngine;

import java.util.List;
import java.util.Scanner;

/** The small, synchronous game loop used by the console application. */
public class Game {

    private final Scanner scanner;
    private final Board board = new Board(5, 5);
    private final Player playerOne;
    private final Player playerTwo;
    private final RuleEngine ruleEngine = new RuleEngine();
    private final TurnEngine turnEngine = new TurnEngine();
    private int turn = 1;

    public Game(Scanner scanner) {
        this.scanner = scanner;
        this.playerOne = new Player(readName("Player 1"));
        this.playerTwo = new Player(readName("Player 2"));
    }

    public void run() {
        printIntroduction();
        createTeam(playerOne, List.of(new Position(0, 0), new Position(1, 0)));
        createTeam(playerTwo, List.of(new Position(4, 4), new Position(3, 4)));
        placeBonuses();
        createRule(playerOne);
        createRule(playerTwo);

        Player active = playerOne;
        while (!playerOne.isDefeated() && !playerTwo.isDefeated()) {
            playTurn(active, active == playerOne ? playerTwo : playerOne);
            active = active == playerOne ? playerTwo : playerOne;
            turn++;
        }

        Player winner = playerOne.isDefeated() ? playerTwo : playerOne;
        System.out.println("\n" + winner.getName() + " wins the match!");
    }

    private void playTurn(Player active, Player opponent) {
        System.out.println("\n===== Turn " + turn + ": " + active.getName() + " =====");
        System.out.println(board.render());
        printTeam(active);
        printTeam(opponent);

        GameCharacter actor = chooseCharacter(active);
        for (GameCharacter character : active.getAliveCharacters()) {
            character.tickModifiers();
        }
        for (String message : ruleEngine.evaluate(active, turn)) {
            System.out.println("Rule triggered: " + message);
        }
        boolean completed = false;
        while (!completed) {
            try {
                chooseAction(actor, opponent);
                completed = true;
            } catch (GameException exception) {
                System.out.println("Invalid action: " + exception.getMessage());
            }
        }

    }

    private void chooseAction(GameCharacter actor, Player opponent) throws GameException {
        System.out.println("Choose an action for " + actor.getName() + ":");
        System.out.println("1) Move");
        System.out.println("2) Attack");
        System.out.println("3) Special ability");
        int choice = readInt("Action: ", 1, 3);

        GameEvent event = switch (choice) {
            case 1 -> {
                int row = readInt("Destination row: ", 0, board.getHeight() - 1);
                int column = readInt("Destination column: ", 0, board.getWidth() - 1);
                yield new MoveEvent(actor, board, new Position(row, column));
            }
            case 2 -> new AttackEvent(actor, chooseTarget(actor, opponent), board);
            case 3 -> new SpecialAbilityEvent(actor, chooseTarget(actor, opponent), board);
            default -> throw new IllegalStateException("Unexpected action");
        };
        turnEngine.submit(event);
        for (String message : turnEngine.process()) {
            System.out.println(message);
        }
        board.removeDefeatedCharacters();
        System.out.println(actor.getName() + " completed the action.");
    }

    private GameCharacter chooseTarget(GameCharacter actor, Player opponent) throws GameException {
        List<GameCharacter> targets = opponent.getAliveCharacters().stream()
                .filter(target -> actor.isInAttackRange(target, board))
                .toList();
        if (targets.isEmpty()) {
            throw new GameException(actor.getName() + " has no opponent within "
                    + actor.getAttackRange() + " cell(s). Move closer first.");
        }
        System.out.println("Choose a target:");
        for (int index = 0; index < targets.size(); index++) {
            System.out.println((index + 1) + ") " + targets.get(index));
        }
        return targets.get(readInt("Target: ", 1, targets.size()) - 1);
    }

    private GameCharacter chooseCharacter(Player player) {
        List<GameCharacter> characters = player.getAliveCharacters();
        System.out.println("Choose a character:");
        for (int index = 0; index < characters.size(); index++) {
            System.out.println((index + 1) + ") " + characters.get(index));
        }
        return characters.get(readInt("Character: ", 1, characters.size()) - 1);
    }

    private void createTeam(Player player, List<Position> positions) {
        System.out.println("\n" + player.getName() + ", create your two-character team.");
        for (int index = 0; index < positions.size(); index++) {
            int type = readInt("Character " + (index + 1)
                    + " (1 = Warrior, 2 = Mage, 3 = Archer): ", 1, 3);
            String name = readLine("Name: ");
            GameCharacter character = switch (type) {
                case 1 -> new Warrior(name);
                case 2 -> new Mage(name);
                case 3 -> new Archer(name);
                default -> throw new IllegalStateException("Unexpected character type");
            };
            player.addCharacter(character);
            try {
                board.place(character, positions.get(index));
            } catch (GameException exception) {
                throw new IllegalStateException("Could not place a starting character.", exception);
            }
        }
    }

    private void createRule(Player player) {
        System.out.println("\n" + player.getName() + ": build one custom rule (optional).");
        System.out.println("1) Build a rule");
        System.out.println("2) Play without a rule");
        if (readInt("Choice: ", 1, 2) == 2) {
            return;
        }

        try {
            Rule rule = new RuleBuilder(scanner).build();
            player.addRule(rule);
        } catch (GameException exception) {
            throw new IllegalStateException("The rule builder could not add the rule.", exception);
        }
    }

    private void placeBonuses() {
        try {
            board.placeBonus(new AttackBonus(5, 2), new Position(2, 1));
            board.placeBonus(new HealingBonus(20), new Position(2, 3));
        } catch (GameException exception) {
            throw new IllegalStateException("Could not place starting bonuses.", exception);
        }
        System.out.println("\nBonuses: + = +5 attack for 2 turns, H = restore up to 20 HP.");
        System.out.println("Move onto a bonus to collect it. Each bonus is used once.");
    }

    private void printIntroduction() {
        System.out.println("=== Arena Battle ===");
        System.out.println("W = Warrior, M = Mage, A = Archer, - = empty cell");
        System.out.println("+ = attack bonus, H = healing bonus");
        System.out.println("Movement costs only the number of cells between the two positions.");
        System.out.println("Warriors attack 1 cell away; Mages attack up to 3; Archers up to 4.");
        System.out.println("Each special ability can be used once, so move into range and choose carefully.");
    }

    private void printTeam(Player player) {
        System.out.println(player.getName() + " team:");
        for (GameCharacter character : player.getTeam()) {
            String status = character.isAlive() ? "" : " [DEFEATED]";
            System.out.println("  " + character + status);
        }
    }

    private String readName(String label) {
        String name = readLine(label + " name: ");
        return name.isBlank() ? label : name;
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
}
