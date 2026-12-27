# Test results

Java 17.0.21.1, Mac OS X

| ID | Test | Setup and input | Expected result | Actual result | Status |
|---|---|---|---|---|---|
| C01 | Flexible ace values | A 6; A 6 K; A A 9; K Q 2 | soft 17; 17; soft 21; 22 | soft 17; 17; soft 21; 22 | PASS |
| C02 | Both HandValueRule implementations | A 6 through the interface | FlexibleAceRule soft 17; HardTotalRule 7;  | FlexibleAceRule soft 17; HardTotalRule 7;  | PASS |
| C03 | Overridden methods of both Hand subclasses | The same cards 10 7 in both hands | You: Total: 17, second card visible true, may draw true; Dealer: Showing 10, second card visible false, may draw false;  | You: Total: 17, second card visible true, may draw true; Dealer: Showing 10, second card visible false, may draw false;  | PASS |
| C04 | StandOnSoft17Policy | Hit on 16, soft 17, hard 17? | true false false | true false false | PASS |
| C05 | Encapsulated card list | Add a card through getCards() | rejected, 0 cards | rejected, 0 cards | PASS |
| C06 | Deck contents | New deck, deal one card, shuffle | 52 different cards, 51 after dealing, 52 after shuffling | 52 different cards, 51 after dealing, 52 after shuffling | PASS |
| C07 | Normal win | Bet 50; 10 9 against 10 8, stand | Win, net 50, balance 1050 | Win, net 50, balance 1050 | PASS |
| C08 | Blackjack pays 3:2 and ends the round | Bet 50; A K against 9 5 | Blackjack, net 75, balance 1075 | Blackjack, net 75, balance 1075 | PASS |
| C09 | Equal totals | 10 8 against 10 8, stand; then blackjack against blackjack | Push, net 0, balance 1000; Push, net 0, balance 1000 | Push, net 0, balance 1000; Push, net 0, balance 1000 | PASS |
| C10 | Bust | Bet 50; 10 6 hits a K | Bust, net -50, balance 950 | Bust, net -50, balance 950 | PASS |
| C11 | Double | Bet 100; 6 5 doubles and gets a 10; dealer 10 7 | Win, net 200, balance 1200 | Win, net 200, balance 1200 | PASS |
| C12 | Double without enough points | 1000 points; bet 500, split 8 8, then double | Not enough points: 500 needed, 0 available. Bet 500, 2 cards | Not enough points: 500 needed, 0 available. Bet 500, 2 cards | PASS |
| C13 | Split | 8 8 against 10 9: first hand hits to 21, second stands on 18; A A against 10 7: gets K and 5 | Win / Lose, net 0, balance 1000; Win / Lose, net 0, balance 1000 | Win / Lose, net 0, balance 1000; Win / Lose, net 0, balance 1000 | PASS |
| C14 | Split limits | 10 K; 8 8 split into 8 8 and 8 8 | false; false | false; false | PASS |
| C15 | Invalid bets | Bets 0, 510 and 15 | The bet must be between 10 and 500 points. The bet must be between 10 and 500 points. The bet must be a multiple of 10. Balance 1000 | The bet must be between 10 and 500 points. The bet must be between 10 and 500 points. The bet must be a multiple of 10. Balance 1000 | PASS |
| C16 | Invalid order of actions | Hit before Deal; Deal during a round | There is no hand to play. Deal first. Finish the current round first. Balance 950 | There is no hand to play. Deal first. Finish the current round first. Balance 950 | PASS |
| C17 | Many random rounds | 20 sessions with up to 500 rounds and random moves for each policy | all balances are correct | all balances are correct | PASS |
| C18 | Player names | "ada", "  " and 21 letters while Ada exists | A player named "Ada" already exists. Please enter a player name. The name can have at most 20 characters. 1 player | A player named "Ada" already exists. Please enter a player name. The name can have at most 20 characters. 1 player | PASS |
| C19 | Players with rounds are protected | Delete Ada; clear the history; delete again | Ada has recorded rounds. Clear the history of this player first. Then 0 players | Ada has recorded rounds. Clear the history of this player first. Then 0 players | PASS |
| C20 | Best moves and bust chance in the practice mode | 11 against 6; 11 against K; 12 against K; 16 against 6; next card on 16 (29 of 49 cards bust) | Double Double Hit Stand 59% | Double Double Hit Stand 59% | PASS |
| C21 | HitSoft17Policy | Hit on 16, soft 17, hard 17? | true true false | true true false | PASS |
| C22 | The dealer policy changes a round | Same cards: 10 8 against A 6, next card 4 | S17: Win, net 50, balance 1050; H17: Lose, net -50, balance 950;  | S17: Win, net 50, balance 1050; H17: Lose, net -50, balance 950;  | PASS |
| C23 | Longest player name | A name with exactly 20 letters | accepted, 2 players | accepted, 2 players | PASS |
| C24 | Clear an empty history | Clear the history of Ada, who has no rounds | Ada has no recorded rounds. | Ada has no recorded rounds. | PASS |
| C25 | Change the player during a round | Ada plays a round; select Ece | Finish the current round before changing the player. Current player: Ada | Finish the current round before changing the player. Current player: Ada | PASS |
| F01 | Save and reload | Two players, one named Şule \| \p "Ç", and two rounds | same content: true, Şule \| \p "Ç", 2 rounds | same content: true, Şule \| \p "Ç", 2 rounds | PASS |
| F02 | Continue a saved round | 8 8 split, first hand finished; save, reload, stand in both | Win / Lose, net 0, balance 1000; Win / Lose, net 0, balance 1000 | Win / Lose, net 0, balance 1000; Win / Lose, net 0, balance 1000 | PASS |
| F03 | Missing file | Load a file that does not exist | rejected | rejected | PASS |
| F04 | Malformed files | Empty, other text, version 2, cut off, one round missing, bad card, card twice, unknown player, duplicate id, text as points, negative points, unknown policy | 12 of 12 rejected | 12 of 12 rejected | PASS |
| F05 | Failed save | The target name belongs to a folder that is not empty | error, unsaved changes: true, 1 file in the folder | error, unsaved changes: true, 1 file in the folder | PASS |
| G01 | First start | No save file; press Deal without a player | No saved session yet. Add a player on the Players tab to start. / Add a player on the Players tab first. | No saved session yet. Add a player on the Players tab to start. / Add a player on the Players tab first. | PASS |
| G02 | Add players in the form | Ada, then ada, then an empty name | none / A player named "Ada" already exists. / Please enter a player name. / 1 row | none / A player named "Ada" already exists. / Please enter a player name. / 1 row | PASS |
| G03 | Invalid bets in the text field | Empty, abc, 15 | Please enter a bet. / "abc" is not a valid whole number. / The bet must be a multiple of 10. / 1000 points | Please enter a bet. / "abc" is not a valid whole number. / The bet must be a multiple of 10. / 1000 points | PASS |
| G04 | Play a round with the buttons | Bet 50; 10 9 against 10 8: Deal, Stand | Your turn: 19, bet 50 / Round over: Ada +50 points / 1050 points / history: R0001 Win | Your turn: 19, bet 50 / Round over: Ada +50 points / 1050 points / history: R0001 Win | PASS |
| G05 | Only legal moves are enabled | Before Deal; pair 8 8; after Hit | deal / hit stand double split / hit stand | deal / hit stand double split / hit stand | PASS |
| G06 | Actions without a selection | Delete player, delete round | Please select a player in the table first. / Please select a round in the table first. | Please select a player in the table first. / Please select a round in the table first. | PASS |
| G07 | Cancel and confirm a deletion | Delete Ada: answer No, then Yes | No: 1 player, Nothing was deleted. / Yes: 0 players, Ada deleted. | No: 1 player, Nothing was deleted. / Yes: 0 players, Ada deleted. | PASS |
| G08 | Delete in a sorted table | Rounds +50, -50, +50; sort by net, delete the first row | first row R0002, left R0001 R0003 | first row R0002, left R0001 R0003 | PASS |
| G09 | Close with unsaved changes | Close the window: Cancel, then Save | Cancel: open true, file false / Save: open false, file true | Cancel: open true, file false / Save: open false, file true | PASS |
| G10 | Open a malformed file | Ada is in the session; open a text file | Could not open bad.bjsave. This is not a supported Blackjack save file. / still Ada | Could not open bad.bjsave. This is not a supported Blackjack save file. / still Ada | PASS |
| G11 | Change the dealer policy | Apply during a round; then choose the last policy and apply | Finish the current round before changing the rules. / true | Finish the current round before changing the rules. / true | PASS |
| G12 | Smallest window | Resize the window to its minimum size | all buttons can be reached | all buttons can be reached | PASS |
| G13 | Practice with a background calculation | 11 against 6: answer Stand and wait | Not the best move. Better: Double. / chances shown: true | Not the best move. Better: Double. / chances shown: true | PASS |

43 of 43 tests passed.
