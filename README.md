# Arena Battle

Arena Battle is a small Java 17 Swing game designed to demonstrate object-oriented programming.
Two players choose two characters and take turns moving or attacking on a 5 x 5 board.

The project uses only the Java standard library and Swing. It has no external runtime dependencies.

## Build and run

Requirements: JDK 17-compatible tooling and Maven.

```text
mvn clean package
java -jar target/arena-battle.jar
```

The JAR entry point is `arena.gui.GuiMain`.

Run the smoke tests with assertions enabled:

```text
java -ea -cp target/classes arena.tests.SmokeTests
```

The project also compiles directly with Java 17 compatibility:

```text
javac --release 17 -d out $(find arena -name '*.java' -print)
java -ea -cp out arena.tests.SmokeTests
```

## Gameplay

Each player chooses two characters from the registered `CharacterType` values. Both players may
choose the same type; ownership is based on the character object and team, not its display name.

| Character | Health | Attack | Movement | Range |
|---|---:|---:|---:|---:|
| Warrior | 120 | 20 | 3 | 1 |
| Mage | 80 | 24 | 2 | 3 |
| Archer | 100 | 18 | 3 | 4 |

On each turn, the active player selects a living character and chooses Move or Attack. The GUI
creates a `MoveEvent` or `AttackEvent` and executes it through the `GameEvent` interface. The
session then removes defeated characters, checks victory, changes the active player and increments
the turn. A player loses when all of their characters are defeated.

`Board` is the single source of truth for positions. `Board.place(CharacterType, Position)` creates
a fresh character and returns it, so an existing session character cannot be placed on another board.

## Project structure

```text
arena/
  characters/   GameCharacter, Warrior, Mage, Archer, CharacterType
  exceptions/   GameException and checked subclasses
  game/         Board, Position, GameEvent, MoveEvent, AttackEvent
  gui/          GuiMain, ArenaFrame, GuiGameSession, GameIconFactory
  player/       Player
  tests/        SmokeTests
```

## OOP requirements demonstrated

1. **Modularity** — domain, GUI, player, event and exception responsibilities are separated into packages.
2. **Hierarchy** — `GameCharacter` and `GameException` define clear inheritance hierarchies.
3. **Composition** — `GuiGameSession` owns its `Board` and `Player` objects; `ArenaFrame` owns its Swing controls.
4. **Reuse** — common movement, attack, validation and character creation logic is centralized.
5. **Encapsulation** — fields and damage mutation are private; controlled methods enforce rules.
6. **Subtyping** — `Warrior`, `Mage` and `Archer` are used through `GameCharacter` references.
7. **Information hiding** — the session board and player objects are private, and team lists are unmodifiable.
8. **Abstraction** — `GameCharacter` is abstract and `GameEvent` is an interface.
9. **Inheritance** — concrete character classes extend `GameCharacter`; exception subclasses extend `GameException`.
10. **Polymorphism** — `GameEvent.execute()` and overridden character attack ranges use runtime dispatch.
11. **Exception handling** — invalid actions and movement use the checked `GameException` hierarchy.

## Adding a playable character

Only two production files are required:

1. Add a new `GameCharacter` subclass with its statistics.
2. Add one `CharacterType` enum entry with the subclass constructor reference.

The GUI selectors and session creation use `CharacterType.values()` and `CharacterType.create()`.
Future types receive the generic icon fallback automatically.
