# Blackjack – Virtual Points

CS2001 Object-Oriented Programming, term project

| | |
|---|---|
| Selected project | **87 – Blackjack Virtual Points** |
| Kayra Zaptiyeoğlu | 250201022, assigned number 87 |
| Ahmet Taha Berberoğlu | 230201002, assigned number 87 |
| Group | G87 |

A Java Swing application for one player at a time against an automatic dealer. It uses virtual points only.

## Requirements

- JDK 17 or newer. The final version was tested with JDK 25.0.4 and JDK 21.0.12 on Windows 11, and with
  Java 17.0.21.1 on macOS.
- No external libraries. The tests use the small runner in `test/`, not JUnit.

## Build and run

| | Windows | macOS / Linux |
|---|---|---|
| Build `dist/Blackjack.jar` | `build.bat` | `sh build.sh` |
| Start the application | `run.bat` | `sh run.sh` |
| Start with the sample data | `run.bat sample-data\demo-session.bjsave` | `sh run.sh sample-data/demo-session.bjsave` |
| Run all tests | `test.bat` | `sh test.sh` |

In PowerShell, write `.\` in front of the script name, for example `.\test.bat`.

The finished JAR can also be started directly: `java -jar dist/Blackjack.jar [save file]`.

**IntelliJ IDEA:** open this folder, mark `src` as *Sources Root* and `test` as *Test Sources Root*, choose a JDK, and
run `blackjack.Main` or `blackjack.test.TestRunner`.

The tests open no visible windows, but they need a desktop session. They rewrite `docs/test-results.md`.

## Sample workflow

1. Start with `sample-data/demo-session.bjsave`. The next cards in this file are prepared.
2. *Game*: enter the bet 100 and press *Deal*. You get 8 8 and the dealer shows a 6.
3. Press *Split*, *Double* on the first hand (11) and *Stand* on the second (18). The dealer busts and you win 300 points.
4. Press *Deal* again (10 6 against 10): *Hit* busts. The third deal is a blackjack. In the fourth deal, press *Stand*:
   the dealer stands on a soft 17 and your 18 wins.
5. *Players*: add a player, try the same name again (rejected), and try to delete Ada (rejected, because Ada has
   recorded rounds).
6. *History*: click the column *Net* to sort, select a round and delete it.
7. *Practice*: choose a move and compare it with the chances of all moves.
8. *Settings*: choose *Dealer hits soft 17* and press *Apply*. The *Rules* tab shows the new rule.
9. *File > Save as*, close the window, start again and open the new file.
10. Open `sample-data/broken.bjsave`: an error appears and the current session stays unchanged.

## Sample data

| File | Purpose |
|---|---|
| `demo-session.bjsave` | Four players, 12 rounds, prepared next cards |
| `unfinished-round.bjsave` | The same session in the middle of a split round |
| `broken.bjsave` | Incomplete file, must be rejected |

Save sample files under a new name if you want to keep the prepared cards.

## Where data is stored

Without an argument the application uses `BlackjackVirtualPoints/session.bjsave` in the user's home folder. The file is
created by the first *Save*. *Save as* and *Open* work with any other location. The format is described in
[docs/FILE_FORMAT.md](docs/FILE_FORMAT.md).

## Project structure

| Path | Content |
|---|---|
| `src/blackjack/model` | Cards, hands, deck, rule interfaces, players, round records |
| `src/blackjack/logic` | Game flow, session rules, practice mode |
| `src/blackjack/io` | Saving and loading |
| `src/blackjack/gui` | Swing window, tabs and dialogs |
| `test` | Test runner, core, file and GUI tests |
| `docs` | Report, UML diagrams, file format, test results, design-evaluation evidence |

## Known limitations

- No insurance and no surrender. A pair can be split once, and only cards of the same rank can be split.
- One player at the table at a time; several players can take turns between rounds.
- The practice chances are estimates from random rounds and do not evaluate *Split*.
- The save file is readable text. It contains the order of the undealt cards and is not protected against cheating.
