# Kairos RPG

**English** | [Português](README.pt-BR.md)

[![CI](https://github.com/willclbsn/kairos-rpg/actions/workflows/ci.yml/badge.svg)](https://github.com/willclbsn/kairos-rpg/actions/workflows/ci.yml)

A turn-based RPG played in the terminal, built with Core Java.

It started as an exercise from my programming course, written in Portugol: three actions a day, five activities and experience points rolled at random. Kairos RPG expands that idea into a real game, with in-game days, events, enemies, gold, items and a final boss waiting on the last day.

Everything runs in the terminal, on purpose.

## Status

Early development, started in December 2026. The first stage is done and can be played from start to finish: over 15 days, with three actions a day, you train, explore the forest and take on missions to face the dungeon and its boss. The [class guide](docs/classes.md) and the [bestiary](docs/bestiary.md) cover what is in the game so far.

## How to run

To just play, download `kairos-rpg.jar` from the [latest release](https://github.com/willclbsn/kairos-rpg/releases/latest) and, in a terminal opened in the folder where you saved it, run `java -jar kairos-rpg.jar`. It needs Java 21 or newer, and the JRE is enough.

To build it yourself, you need JDK 21 or newer. Maven doesn't need to be installed: the project comes with the Maven Wrapper, which downloads the right version the first time it runs. From the project root:

```bash
./mvnw package
java -jar target/kairos-rpg.jar
```

On Windows, replace `./mvnw` with `.\mvnw.cmd`. `package` compiles the game, runs the tests and builds the jar in `target`. If your terminal shows odd characters instead of colors, run the game with `--no-color` or set the `NO_COLOR` environment variable.

Every time it starts, the game asks you to choose between Portuguese and English. Your system's language comes first in the list, or English if the system is in another language, and the choice isn't saved, so the game writes nothing to your computer.

## Tests

```bash
./mvnw test
```

The tests use JUnit and cover the combat rules (turns, damage, hit chance, skills, items, escaping, buffs and debuffs, conditions and enemy behavior), the game rules (days, activities and their events, experience, levels, nights, the shop, the inventory and the dungeon), the game content (classes, equipment, items, enemies and the dungeon), the texts in both languages and the screens. In the tests, dice rolls are fixed or seeded, so every result is repeatable. `package` runs them too and stops if any fails. On GitHub, one workflow runs them on every push to `main` and on every pull request, and another builds the jar and drafts a release when a version tag is pushed.

## Combat simulation

The combat rules can be tested without playing. For each class, a simulated player, who uses skills and items with a simple strategy, fights a set of enemies hundreds of times and reports the win rate, the average number of rounds and, on wins, the health and mana left and the items used. It also runs the whole first dungeon, three encounters and the boss in a row, carrying health, mana and items from one fight to the next. It is used to balance each fight:

```bash
java -cp target/kairos-rpg.jar kairos.sim.Simulation --fights=1000 --seed=42
```

The same seed repeats the same run; without `--seed`, a random one is chosen and printed.

## Run simulation

The run simulation plays thousands of whole 15-day games with the real game rules and shows when the hero gets ready and how the first dungeon goes. It compares three kinds of player, each one waiting for a set level before going into the dungeon:

- attentive: rests when health drops below half, sleeps at the tavern when hurt, buys equipment, potions and, as a Warrior, stones of the element the boss is weak to, and fights like the simulated player of the combat simulation;
- hasty: takes the same care outside fights, but in them only uses the strongest attack or skill;
- careless: fights like the hasty player, never rests, buys no potions and always sleeps at the camp.

For each class and kind of player, it reports the day the hero reaches the levels it waits for, the deaths before the dungeon, the first visit to the dungeon and how the games end. This is how the numbers of the first stage were balanced:

```bash
java -cp target/kairos-rpg.jar kairos.sim.RunSimulation --runs=2000 --seed=42
```

Like the combat simulation, it picks and prints a random seed when `--seed` is missing.

## Test arena

The arena plays a single fight in the terminal, to try the combat by hand. You pick the class, the level, the equipment tier, the enemy and the items you carry, then fight turn by turn:

```bash
java -cp target/kairos-rpg.jar kairos.sim.Arena
```

Like the simulation, it accepts `--seed`, and like the game, `--no-color`. The simulations and the arena also use the system language, with no option to switch it.

## Project structure

```
src/main/java/kairos
├── Main.java    composition root
├── combat       actions, turns and battles
├── content      classes, skills, items, enemies and dungeons, as data
├── game         the hero, days, activities and events, the shop, the dungeon, and Dice
├── i18n         Language and Messages
├── sim          combat and run simulations and test arena
└── ui           Terminal, Style, the menus and the game, shop, inventory, level-up, dungeon and battle screens
```

The game texts, in Portuguese and English, live in `src/main/resources`, and the tests in `src/test/java`, in the same packages as the code they test. The guides live in `docs`.

## License

[MIT](LICENSE)
