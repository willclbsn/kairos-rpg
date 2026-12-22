# Kairos RPG

**English** | [Português](README.pt-BR.md)

[![CI](https://github.com/willclbsn/kairos-rpg/actions/workflows/ci.yml/badge.svg)](https://github.com/willclbsn/kairos-rpg/actions/workflows/ci.yml)

A turn-based RPG played in the terminal, built with Core Java. It started as a Portugol exercise from my programming course, with three actions a day and random experience points, and is growing into a real game, with in-game days, events, enemies, gold, items and a final boss on the last day.

The first stage is playable from start to finish: you have 15 days, with three actions each, to get ready for the dungeon and its boss. The [class guide](docs/classes.md) and the [bestiary](docs/bestiary.md) cover what is in the game so far.

## How to play

Download `kairos-rpg.jar` from the [latest release](https://github.com/willclbsn/kairos-rpg/releases/latest) and run it from a terminal in the same folder. It needs Java 21 or newer.

```bash
java -jar kairos-rpg.jar
```

The game asks for Portuguese or English every time it starts and saves nothing on your computer. If your terminal shows odd characters instead of colors, add `--no-color` or set `NO_COLOR`.

## Building and testing

You need JDK 21 or newer. Maven comes with the project, through the Maven Wrapper (on Windows, use `.\mvnw.cmd`):

```bash
./mvnw package
java -jar target/kairos-rpg.jar
```

`package` compiles the game, runs the tests and builds the jar, and `./mvnw test` runs only the tests. They use JUnit with fixed or seeded dice rolls, so every result repeats, and GitHub Actions runs them on every push to `main` and every pull request.

## Balancing tools

The numbers of the first stage were balanced with three tools that come in the jar:

```bash
java -cp target/kairos-rpg.jar kairos.sim.Simulation --fights=1000 --seed=42
java -cp target/kairos-rpg.jar kairos.sim.RunSimulation --runs=2000 --seed=42
java -cp target/kairos-rpg.jar kairos.sim.Arena
```

`Simulation` has a simulated player fight each matchup many times, including the whole first dungeon, and reports the win rates. `RunSimulation` plays thousands of full games with attentive, hasty and careless players. `Arena` sets up a single fight for you to play by hand. All three accept `--seed` to repeat a run.

## Project structure

```
src/main/java/kairos
├── Main.java    composition root
├── combat       actions, turns and battles
├── content      classes, skills, items, enemies and dungeons, as data
├── game         the hero, days, activities, events, the shop and the dungeon
├── i18n         languages and texts
├── sim          simulations and test arena
└── ui           terminal, menus and screens
```

The texts are in `src/main/resources`, the tests in `src/test/java` and the guides in `docs`.

## License

[MIT](LICENSE)
