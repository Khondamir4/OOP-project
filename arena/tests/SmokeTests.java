package arena.tests;

import arena.characters.CharacterType;
import arena.characters.GameCharacter;
import arena.characters.Mage;
import arena.characters.Warrior;
import arena.exceptions.InvalidActionException;
import arena.exceptions.InvalidMoveException;
import arena.game.AttackEvent;
import arena.game.Board;
import arena.game.GameEvent;
import arena.game.MoveEvent;
import arena.game.Position;
import arena.gui.GuiGameSession;
import arena.player.Player;

import java.util.List;

/** Small standard-library checks for the simplified GUI game model. */
public final class SmokeTests {

    private SmokeTests() {
    }

    public static void main(String[] args) throws Exception {
        testCharacterHierarchyAndPolymorphism();
        testPlayerValidation();
        testBoardIsSinglePositionSource();
        testGuiBoardQueries();
        testDuplicateCharacterNamesDoNotAffectOwnership();
        testOccupiedPlacementIsRejected();
        testInvalidPlacementIsRejected();
        testDefeatedCharactersCannotBeMoved();
        testMovementRequiresBoardMembership();
        testNullBoardsAreRejected();
        testAttackRequiresSuppliedBoardPlacement();
        testSessionCharactersCannotBePlacedOnAnotherBoard();
        testGuiMovementValidation();
        testMovement();
        testInvalidMovement();
        testAttackAndRange();
        testAttackEvent();
        testDefeatedCellIsReleased();
        testEventExecutionThroughInterface();
        testVictoryCondition();
        System.out.println("All smoke tests passed.");
    }

    private static void testCharacterHierarchyAndPolymorphism() {
        List<GameCharacter> characters = List.of(
                CharacterType.WARRIOR.create(),
                CharacterType.MAGE.create(),
                CharacterType.ARCHER.create());

        check(characters.get(0).getType() == CharacterType.WARRIOR,
                "Warrior should be registered with CharacterType.");
        check(characters.get(1).getType() == CharacterType.MAGE,
                "Mage should be registered with CharacterType.");
        check(characters.get(2).getType() == CharacterType.ARCHER,
                "Archer should be registered with CharacterType.");
        check(characters.get(0).getAttackRange() == 1, "Warrior range should be 1.");
        check(characters.get(1).getAttackRange() == 3, "Mage range should be 3.");
        check(characters.get(2).getAttackRange() == 4, "Archer range should be 4.");

        for (CharacterType type : CharacterType.values()) {
            GameCharacter character = type.create();
            check(character.getName().equals(type.displayName()),
                    "Character name should come from its registered type.");
        }
    }

    private static void testPlayerValidation() {
        boolean nullNameRejected = false;
        try {
            new Player(null);
        } catch (IllegalArgumentException exception) {
            nullNameRejected = true;
        }
        check(nullNameRejected, "A player name cannot be null.");

        boolean blankNameRejected = false;
        try {
            new Player("   ");
        } catch (IllegalArgumentException exception) {
            blankNameRejected = true;
        }
        check(blankNameRejected, "A player name cannot be blank.");

        Player player = new Player("player");
        Warrior warrior = new Warrior();
        player.addCharacter(warrior);

        boolean nullCharacterRejected = false;
        try {
            player.addCharacter(null);
        } catch (IllegalArgumentException exception) {
            nullCharacterRejected = true;
        }
        check(nullCharacterRejected, "A player cannot receive a null character.");

        boolean duplicateRejected = false;
        try {
            player.addCharacter(warrior);
        } catch (IllegalArgumentException exception) {
            duplicateRejected = true;
        }
        check(duplicateRejected, "A player cannot receive the same character twice.");
    }

    private static void testBoardIsSinglePositionSource() throws Exception {
        Board board = new Board(5, 5);
        Position origin = new Position(0, 0);
        Position destination = new Position(0, 1);
        GameCharacter warrior = board.place(CharacterType.WARRIOR, origin);

        check(board.getPosition(warrior).equals(origin),
                "The board should report the character's position.");
        check(board.getCharacter(origin) == warrior,
                "The board should contain the character at its reported position.");
        check(board.getCharacter(destination) == null,
                "The destination should initially be empty.");

        board.move(warrior, destination);
        check(board.getPosition(warrior).equals(destination),
                "A board move must update the reported position.");
        check(board.getCharacter(destination) == warrior,
                "A board move must update the board occupant.");
        check(board.getCharacter(origin) == null,
                "A board move must clear the original occupant.");
    }

    private static void testGuiBoardQueries() throws Exception {
        GuiGameSession session = new GuiGameSession(
                List.of(new GuiGameSession.CharacterSetup(CharacterType.WARRIOR),
                        new GuiGameSession.CharacterSetup(CharacterType.MAGE)),
                List.of(new GuiGameSession.CharacterSetup(CharacterType.WARRIOR),
                        new GuiGameSession.CharacterSetup(CharacterType.ARCHER)));
        Position origin = new Position(0, 0);
        Position destination = new Position(0, 2);
        GameCharacter warrior = session.getCharacter(origin);

        check(warrior != null, "The GUI should be able to query a board character.");
        session.selectCharacter(warrior);
        session.move(destination);
        check(session.getCharacter(destination) == warrior,
                "The GUI should observe the character after a session move.");
        check(session.getCharacter(origin) == null,
                "The GUI should observe the cleared origin cell.");
    }

    private static void testDuplicateCharacterNamesDoNotAffectOwnership() {
        GuiGameSession session = new GuiGameSession(
                List.of(new GuiGameSession.CharacterSetup(CharacterType.WARRIOR),
                        new GuiGameSession.CharacterSetup(CharacterType.MAGE)),
                List.of(new GuiGameSession.CharacterSetup(CharacterType.WARRIOR),
                        new GuiGameSession.CharacterSetup(CharacterType.ARCHER)));

        GameCharacter playerOneWarrior = session.getCharacter(new Position(0, 0));
        GameCharacter playerTwoWarrior = session.getCharacter(new Position(4, 4));

        check("Warrior".equals(playerOneWarrior.getName())
                        && "Warrior".equals(playerTwoWarrior.getName()),
                "Characters selected by the same type should use the type as their name.");
        check(session.isPlayerOneCharacter(playerOneWarrior),
                "Player 1 ownership should use the character object, not its name.");
        check(!session.isPlayerOneCharacter(playerTwoWarrior),
                "Player 2 ownership should remain distinct with an identical name.");
        check(session.isActiveCharacter(playerOneWarrior),
                "The active player should be able to select its own character.");
        check(!session.isActiveCharacter(playerTwoWarrior),
                "The active player should not select the opponent's same-named character.");
    }

    private static void testOccupiedPlacementIsRejected() throws Exception {
        Board board = new Board(5, 5);
        Position occupied = new Position(0, 0);
        GameCharacter warrior = board.place(CharacterType.WARRIOR, occupied);

        boolean rejected = false;
        try {
            board.place(CharacterType.MAGE, occupied);
        } catch (InvalidMoveException exception) {
            rejected = true;
        }

        check(rejected, "A character cannot be placed on an occupied cell.");
        check(board.getCharacter(occupied) == warrior,
                "The original character position must remain unchanged.");
        check(board.getCharacter(new Position(0, 1)) == null,
                "A rejected placement must not occupy the requested cell.");
    }

    private static void testInvalidPlacementIsRejected() throws Exception {
        Board board = new Board(5, 5);

        boolean nullRejected = false;
        try {
            board.place(null, new Position(0, 0));
        } catch (InvalidMoveException exception) {
            nullRejected = true;
        }
        check(nullRejected, "A null character type cannot be placed.");

        boolean positionRejected = false;
        try {
            board.place(CharacterType.MAGE, new Position(-1, 0));
        } catch (InvalidMoveException exception) {
            positionRejected = true;
        }
        check(positionRejected, "A character cannot be placed outside the board.");
    }

    private static void testDefeatedCharactersCannotBeMoved() throws Exception {
        Board movementBoard = new Board(5, 5);
        GameCharacter movementAttacker = movementBoard.place(
                CharacterType.MAGE, new Position(0, 1));
        GameCharacter defeatedBeforeMovement = movementBoard.place(
                CharacterType.WARRIOR, new Position(0, 0));
        for (int hit = 0; hit < 5; hit++) {
            movementAttacker.attack(defeatedBeforeMovement, movementBoard);
        }

        boolean movementRejected = false;
        try {
            movementBoard.move(defeatedBeforeMovement, new Position(0, 1));
        } catch (InvalidMoveException exception) {
            movementRejected = true;
        }
        check(movementRejected, "A defeated character cannot be moved.");
    }

    private static void testMovementRequiresBoardMembership() throws Exception {
        Board board = new Board(5, 5);
        Warrior warrior = new Warrior();

        check(!board.isValidMove(warrior, new Position(0, 1)),
                "An unplaced character cannot have a valid move.");

        boolean rejected = false;
        try {
            board.move(warrior, new Position(0, 1));
        } catch (InvalidMoveException exception) {
            rejected = true;
        }
        check(rejected, "An unplaced character cannot be moved.");
    }

    private static void testNullBoardsAreRejected() throws Exception {
        Warrior warrior = new Warrior();

        boolean moveRejected = false;
        try {
            warrior.move(null, new Position(0, 0));
        } catch (InvalidMoveException exception) {
            moveRejected = true;
        }
        check(moveRejected, "Movement with a null board must be rejected.");

        boolean attackRejected = false;
        try {
            warrior.attack(new Mage(), null);
        } catch (InvalidActionException exception) {
            attackRejected = true;
        }
        check(attackRejected, "An attack with a null board must be rejected.");
    }

    private static void testAttackRequiresSuppliedBoardPlacement() throws Exception {
        Board board = new Board(5, 5);
        Board otherBoard = new Board(5, 5);
        Warrior attacker = new Warrior();
        Mage target = new Mage();
        board.place(CharacterType.WARRIOR, new Position(0, 0));
        otherBoard.place(CharacterType.MAGE, new Position(0, 1));

        boolean targetRejected = false;
        try {
            attacker.attack(target, board);
        } catch (InvalidActionException exception) {
            targetRejected = true;
        }
        check(targetRejected, "The target must be placed on the supplied board.");

        GameCharacter placedTarget = board.place(CharacterType.MAGE, new Position(0, 1));
        Warrior unplacedAttacker = new Warrior();

        boolean attackerRejected = false;
        try {
            unplacedAttacker.attack(placedTarget, board);
        } catch (InvalidActionException exception) {
            attackerRejected = true;
        }
        check(attackerRejected, "The attacker must be placed on the supplied board.");
    }

    private static void testSessionCharactersCannotBePlacedOnAnotherBoard() throws Exception {
        GuiGameSession session = new GuiGameSession(
                List.of(new GuiGameSession.CharacterSetup(CharacterType.WARRIOR),
                        new GuiGameSession.CharacterSetup(CharacterType.MAGE)),
                List.of(new GuiGameSession.CharacterSetup(CharacterType.WARRIOR),
                        new GuiGameSession.CharacterSetup(CharacterType.ARCHER)));
        GameCharacter sessionCharacter = session.getCharacter(new Position(0, 0));
        int originalHealth = sessionCharacter.getHealth();

        Board externalBoard = new Board(5, 5);
        // Board.place accepts a CharacterType, so it cannot receive this existing object.
        GameCharacter externalCharacter = externalBoard.place(
                sessionCharacter.getType(), new Position(0, 0));

        check(externalCharacter != sessionCharacter,
                "A board placement must create a fresh character instance.");

        boolean rejected = false;
        try {
            externalCharacter.attack(sessionCharacter, externalBoard);
        } catch (InvalidActionException exception) {
            rejected = true;
        }

        check(rejected, "An external board cannot attack a session character.");
        check(sessionCharacter.getHealth() == originalHealth,
                "External board actions must not damage session characters.");
    }

    private static void testGuiMovementValidation() throws Exception {
        GuiGameSession session = new GuiGameSession(
                List.of(new GuiGameSession.CharacterSetup(CharacterType.WARRIOR),
                        new GuiGameSession.CharacterSetup(CharacterType.MAGE)),
                List.of(new GuiGameSession.CharacterSetup(CharacterType.WARRIOR),
                        new GuiGameSession.CharacterSetup(CharacterType.ARCHER)));
        GameCharacter warrior = session.getCharacter(new Position(0, 0));
        session.selectCharacter(warrior);

        check(session.isValidMoveDestination(new Position(0, 2)),
                "The GUI should identify a valid movement destination.");
        check(!session.isValidMoveDestination(new Position(0, 4)),
                "The GUI should reject movement beyond the character limit.");
        check(!session.isValidMoveDestination(new Position(1, 0)),
                "The GUI should reject an occupied destination.");

        List<String> messages = session.move(new Position(0, 2));
        check(messages.size() == 1 && messages.get(0).contains("moved"),
                "The GUI session should execute a move event directly.");
        check(session.getCharacter(new Position(0, 2)) == warrior,
                "The GUI session should update the board after the move event.");
    }

    private static void testMovement() throws Exception {
        Board board = new Board(5, 5);
        GameCharacter warrior = board.place(CharacterType.WARRIOR, new Position(0, 0));

        new MoveEvent(warrior, board, new Position(0, 2)).execute();

        check(board.getPosition(warrior).equals(new Position(0, 2)),
                "A valid move should update the board position.");
    }

    private static void testInvalidMovement() throws Exception {
        Board board = new Board(5, 5);
        GameCharacter warrior = board.place(CharacterType.WARRIOR, new Position(0, 0));

        boolean rejected = false;
        try {
            board.move(warrior, new Position(4, 4));
        } catch (InvalidMoveException exception) {
            rejected = true;
        }
        check(rejected, "Movement beyond the character limit must be rejected.");
    }

    private static void testAttackAndRange() throws Exception {
        Board board = new Board(5, 5);
        GameCharacter archer = board.place(CharacterType.ARCHER, new Position(0, 0));
        GameCharacter warrior = board.place(CharacterType.WARRIOR, new Position(0, 4));

        check(archer.attack(warrior, board) == 18,
                "Attack damage should equal the attack statistic.");
        check(warrior.getHealth() == 102, "Attack should reduce the target's health.");

        boolean rejected = false;
        try {
            warrior.attack(archer, board);
        } catch (InvalidActionException exception) {
            rejected = true;
        }
        check(rejected, "An attack outside the character's range must be rejected.");
    }

    private static void testAttackEvent() throws Exception {
        Board board = new Board(5, 5);
        GameCharacter warrior = board.place(CharacterType.WARRIOR, new Position(0, 0));
        GameCharacter mage = board.place(CharacterType.MAGE, new Position(0, 1));

        String message = new AttackEvent(warrior, mage, board).execute();

        check(message.contains("dealt 20 damage"),
                "AttackEvent should report the calculated damage.");
        check(mage.getHealth() == 60, "AttackEvent should apply the attack.");
    }

    private static void testDefeatedCellIsReleased() throws Exception {
        Board board = new Board(5, 5);
        GameCharacter attacker = board.place(CharacterType.WARRIOR, new Position(0, 1));
        Position position = new Position(0, 0);
        GameCharacter mage = board.place(CharacterType.MAGE, position);
        for (int hit = 0; hit < 4; hit++) {
            attacker.attack(mage, board);
        }

        board.removeDefeatedCharacters();

        check(board.getCharacter(position) == null,
                "A defeated character must leave its cell.");
    }

    private static void testEventExecutionThroughInterface() throws Exception {
        Board board = new Board(5, 5);
        GameCharacter warrior = board.place(CharacterType.WARRIOR, new Position(0, 0));
        GameEvent firstMove = new MoveEvent(warrior, board, new Position(0, 1));
        GameEvent secondMove = new MoveEvent(warrior, board, new Position(0, 2));

        check(firstMove.execute().contains("moved"),
                "A MoveEvent should execute through the GameEvent interface.");
        check(secondMove.execute().contains("moved"),
                "A second MoveEvent should execute through the GameEvent interface.");
        check(board.getPosition(warrior).equals(new Position(0, 2)),
                "Direct event execution should update the board position.");
    }

    private static void testVictoryCondition() throws Exception {
        Player defeatedPlayer = new Player("defeated");
        Board board = new Board(5, 5);
        GameCharacter attacker = board.place(CharacterType.MAGE, new Position(0, 0));
        GameCharacter warrior = board.place(CharacterType.WARRIOR, new Position(0, 1));
        defeatedPlayer.addCharacter(warrior);
        for (int hit = 0; hit < 5; hit++) {
            attacker.attack(warrior, board);
        }

        check(defeatedPlayer.isDefeated(),
                "A player with no living characters must be defeated.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
