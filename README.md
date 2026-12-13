# Kairos RPG

**English** | [Português](README.pt-BR.md)

A turn-based RPG played in the terminal, built with Core Java.

It started as an exercise from my programming course, written in Portugol: three actions a day, five activities and experience points rolled at random. Kairos RPG expands that idea into a real game, with in-game days, events, enemies, gold, items and a final boss waiting on the last day.

No frameworks or external libraries, on purpose.

## Status

Early development, started in December 2026. The project skeleton and most of the combat system, with attacks, skills, items and escaping, are in place, and fights can already be played in a test arena. The first stage, a playable base, is being built.

## How to run

Requires JDK 21 or newer. From the project root:

```bash
javac -d out $(find src -name "*.java")
java -cp out:src kairos.Main
```

On Windows PowerShell:

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "out;src" kairos.Main
```

The game texts live in `src`, which is why it is on the class path. If your terminal shows odd characters instead of colors, run the game with `--no-color` or set the `NO_COLOR` environment variable.

## Combat simulation

The combat rules can be tested without playing. For each class, a simulated player, who uses skills and items with a simple strategy, fights a set of enemies hundreds of times and reports the win rate, the average number of rounds and, on wins, the health and mana left and the items used. It also runs the whole first dungeon, three encounters and the boss in a row, carrying health, mana and items from one fight to the next. This is how the numbers get balanced:

```bash
java -cp out:src kairos.sim.Simulation --fights=1000 --seed=42
```

On Windows PowerShell, use `"out;src"` as the class path. The same seed repeats the same run; without `--seed`, a random one is chosen and printed.

## Test arena

The arena plays a single fight in the terminal, to try the combat by hand. You pick the class, the level, the equipment tier, the enemy and the items you carry, then fight turn by turn:

```bash
java -cp out:src kairos.sim.Arena
```

On Windows PowerShell, use `"out;src"` as the class path. Like the simulation, it accepts `--seed`, and like the game, `--no-color`.

## Project structure

```
src/kairos
├── Main.java    composition root
├── combat       actions, turns and battles
├── content      classes, skills, items, enemies and dungeons, as data
├── game         Dice
├── i18n         Messages and the language files
├── sim          combat simulation and test arena
└── ui           Terminal, Style, the menus and the battle screen
```

## License

[MIT](LICENSE)
