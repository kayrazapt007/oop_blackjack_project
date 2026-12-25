# Save file format (`.bjsave`, version 1)

A save file is UTF-8 text with one record per line. Fields are separated by `|`. The first field is the record type.

**Special characters:** inside a field, `|` is written as `\p` and `\` as `\\`. Control characters are not allowed in
names, so a name can never break a line. All other Unicode characters are stored unchanged.

**Cards:** rank (`A 2 … 10 J Q K`) and suit (`C D H S`), for example `AS` or `10H`, separated by spaces.

| Line | Fields | Number |
|---|---|---|
| `BLACKJACK-SAVE` | format version | first line |
| `DEALER` | dealer policy: `S17` (stands on soft 17) or `H17` (hits soft 17) | 1 |
| `NEXT` | next player number, next round number | 1 |
| `PLAYER` | id, name, points | 0 or more |
| `CURRENT` | id of the current player | 0 or 1 |
| `ROUND` | id, player id, end time (ISO 8601), one `bet:result` per hand | 0 or more |
| `DECK` | undealt cards, next card first | 1 |
| `TABLE` | index of the active hand (from 0), dealer cards; only for an unfinished round | 0 or 1 |
| `HAND` | bet, stood, doubled, from split, cards; only together with `TABLE` | 1 or 2 |
| `END` | number of lines before this one | last line |

## Checks when a file is opened

The file is read into a new session. The open session is replaced only if all checks succeed:

- header, version, line count, number and type of all fields
- known dealer policy, valid cards, no card twice (deck and table together)
- unique player ids, player names and round ids; every round belongs to an existing player
- an unfinished round is a legal position: valid bets, finished earlier hands, an active hand that can still be played

## Writing

The program writes a temporary file in the same folder and then moves it over the old file. If writing fails, the old
file stays as it was and the temporary file is deleted.
