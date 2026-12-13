# Kairos RPG

**English** | [Português](README.pt-BR.md)

A turn-based RPG played in the terminal, built with Core Java.

It started as an exercise from my programming course, written in Portugol: three actions a day, five activities and experience points rolled at random. Kairos RPG expands that idea into a real game, with in-game days, events, enemies, gold, items and a final boss waiting on the last day.

No frameworks or external libraries, on purpose.

## Status

Early development, started in December 2026. The project skeleton is in place, and the first stage, a playable base, is being built.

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

## Project structure

```
src/kairos
├── Main.java    composition root
├── i18n         Messages and the language files
└── ui           Terminal, Style and the menus
```

## License

[MIT](LICENSE)
