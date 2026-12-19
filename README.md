# Kairos RPG

**English** | [Português](README.pt-BR.md)

A turn-based RPG played in the terminal, built with Core Java.

It started as an exercise from my programming course, written in Portugol: three actions a day, five activities and experience points rolled at random. Kairos RPG expands that idea into a real game, with in-game days, events, enemies, gold, items and a final boss waiting on the last day.

Everything runs in the terminal, on purpose.

## Status

Early development, started in December 2026. Most of the combat system, with attacks, skills, items, escaping, buffs and debuffs and conditions such as poison and sleep, is in place, and fights can be played in a test arena. A new game already runs day by day: you pick a class, spend three actions a day in the village, the training ground, the tavern, the forest and the guild, fight what you find, earn experience, gold and levels, and choose where to spend the night. Without spending actions, you can buy and sell at the village shop, which restocks every day, drink potions between fights and change your weapon and armor. Some enemies leave weapons behind, which go to the inventory and can be sold. The dungeon takes a whole day: three fights in a row, with a chance of a chest after each one, and then the boss, unless you leave first. Rumors in the village and guild investigations leave notes in the inventory that hint at the boss's weak spot without spelling it out. The game lasts 15 days: on the last one, you go down to the dungeon with whatever you have, and there is no way out. If your hero falls, the game is over, and beating the boss wins it. That closes the first stage, a base of the game that can be played from start to finish, with its numbers balanced by a simulation of whole runs.

## How to run

Requires JDK 21 or newer. Maven doesn't need to be installed: the project comes with the Maven Wrapper, which downloads the right version the first time it runs. From the project root:

```bash
./mvnw package
java -jar target/kairos-rpg.jar
```

On Windows, replace `./mvnw` with `.\mvnw.cmd`. `package` compiles the game, runs the tests and builds the jar in `target`. If your terminal shows odd characters instead of colors, run the game with `--no-color` or set the `NO_COLOR` environment variable.

## Tests

```bash
./mvnw test
```

The tests use JUnit and cover the combat rules (turns, damage, hit chance, skills, items, escaping, buffs and debuffs, conditions and enemy behavior), the game rules (days, activities and their events, experience, levels, nights, the shop, the inventory and the dungeon), the game content (classes, equipment, items, enemies and the dungeon) and the screens. In the tests, dice rolls are fixed or seeded, so every result is repeatable. `package` runs them too and stops if any fails.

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

Like the simulation, it accepts `--seed`, and like the game, `--no-color`.

## Project structure

```
src/main/java/kairos
├── Main.java    composition root
├── combat       actions, turns and battles
├── content      classes, skills, items, enemies and dungeons, as data
├── game         the hero, days, activities and events, the shop, the dungeon, and Dice
├── i18n         Messages
├── sim          combat and run simulations and test arena
└── ui           Terminal, Style, the menus and the game, shop, inventory, level-up, dungeon and battle screens
```

The game texts live in `src/main/resources`, and the tests in `src/test/java`, in the same packages as the code they test.

## License

[MIT](LICENSE)
