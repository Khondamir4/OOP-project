# Arena Battle

Arena Battle is a small console-based Java game for demonstrating object-oriented programming.
Two players control two characters each on a 5 x 5 board. Players can choose Warriors, Mages, or
Archers. On a turn, a player chooses a character
and moves, attacks an opponent within range, or uses that character's one-time special ability.
Each action is represented by an event and processed in order by the `TurnEngine`.

## Build and run

Requirements: JDK 17 and Maven.

```text
mvn clean package
java -jar target/arena-battle.jar
```

The smoke tests can be run with:

```text
java -ea -cp target/classes arena.tests.SmokeTests
```

The project uses only the Java standard library. There is no database, web service, GUI framework,
or external runtime dependency.

## Simple project structure

The source root is the `arena` folder. It contains a small number of responsibility folders:

```text
arena/
  Main.java
  characters/
  game/
  exceptions/
  player/
  rules/
```

The folders are kept directly inside `arena/`; there is no additional `src/main/java` layer.
Maven's `target/` directory is generated build output and should not be edited.

## Player-defined rules

Before the match, each player may build one custom rule. Rules are not selected from a list of named
rules. The player chooses the condition statistic, comparison, value, effect statistic, bonus, and
duration.

Each rule has exactly one condition and one effect, keeping the game easy to understand. The
`RuleBuilder` creates a new `Condition` object and a new `Effect` object from the player's answers,
then composes them into a new `Rule` object at runtime. There is no list of named rules to select. Safe limits are
applied to bonuses and duration: attack and defense bonuses are at most 10, movement bonuses are at
most 2, and effects last at most 3 turns. Condition values use the natural range of the selected
statistic.

Empty board cells are shown as `-`. Movement costs only the number of cells between the starting and
destination positions. Warriors attack one cell away, Mages attack up to three cells away, and Archers
attack up to four cells away. Rules are checked at the beginning of each player's turn, and the game
reports when a rule affects a character.

The game uses a discrete-event model: each move, normal attack, or special ability is one event. The
turn engine stores the event in a queue and dispatches it, so new event types can be added without
putting all action logic inside the main game loop.

## OOP concepts demonstrated

- Encapsulation: character health, mana, position, and modifiers are private.
- Abstraction: `GameCharacter`, `Condition`, and `Effect` define common contracts.
- Inheritance: `Warrior` and `Mage` extend `GameCharacter`.
- Polymorphism: the game calls `useSpecialAbility` through a `GameCharacter` reference.
- Composition: `Game` contains players, a board, and a rule engine.
- Reuse: movement, combat, validation, and modifier handling are implemented once in `GameCharacter`.
- Overloading: `Board.place` accepts either a `Position` or separate row and column values.
- Exception handling: invalid actions, movement, and rule syntax use checked game exceptions.

The report should describe the classes from the bottom up, include a class diagram, and contain one
section for each required OOP concept with examples taken from this source code.
