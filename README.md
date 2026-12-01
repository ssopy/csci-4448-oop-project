# Pokémon Fight Simulator

Ben Javier and Sopy Thann · Java 21

![Battle screen showing active Pokémon, HP bars, move choices, CPU difficulty, and the battle log](docs/images/battle-screen.png)

## Run

```sh
./gradlew run
```

Enter a trainer name and select one to six Pokémon. The first selection leads
your team. **Start battle** uses those selections; **Random team** starts a battle
with six distinct random species. The CPU also receives six Pokémon.

Choose **CPU difficulty** before starting either kind of team. Easy chooses random
moves, Medium mixes type-aware choices with random moves, and Hard prioritizes
type effectiveness and then move power. The CPU card shows the selected difficulty
during battle.

Choose a move to play one turn. HP bars, status labels, and the battle log update
as the turn resolves. Fainted Pokémon are replaced automatically. A win or draw
ends the battle; **New battle** returns to team selection.

## Battle history

Completed battles are saved automatically to `data/battle-history.json` in the
directory where the app is launched. Each result includes both trainers, the
winner (or `DRAW`), turn count, CPU difficulty, and completion time. Leaving an
unfinished battle does not save a result. Trainer names `CPU` and `DRAW` are
reserved so win counts remain unambiguous.

Open **Battle history** from team selection or the battle screen to see past
results. **Back** returns to the same team selection or battle.

If history cannot be read, the screen shows an error and a **Retry** button.
If saving fails, the battle still finishes and displays an error; existing history
is preserved.

## Tests

```sh
./gradlew test
```

Integration tests play complete six-Pokémon team battles on Easy, Medium, and Hard
with seeded randomness. They check automatic replacements, repeatable battle
results, and history saved to and reloaded from temporary JSON files.

## Required design patterns

| Pattern | Interfaces | Implementations and use |
| --- | --- | --- |
| Factory | `PokemonFactory`, `TeamFactory` | `JsonPokemonFactory` creates independent Pokémon; `ChosenTeamFactory` and `RandomTeamFactory` select team members. |
| Observer | `PokemonObserver`, `TeamObserver` | `BattleLog` records events; `BattlePresenter` updates the view; `HistoryRecordingObserver` saves each completed battle once. |
| State | `StatusCondition` | `Healthy`, `Burned`, `Poisoned`, `Paralyzed`, and `Asleep` control status behavior. |
| Strategy | `MoveStrategy`, `TurnOrder` | CPU move strategies and `SpeedTurnOrder` supply interchangeable battle rules. |

Additional patterns  
**Adapter** (`BattleMatchup` implements `Matchup`),
**Model-View-Presenter** (`BattlePresenter`, `BattleView`, `JavaFxBattleView`),
**Null Object** (`Healthy`),  
**Repository** (`BattleHistoryRepository` and its JSON-file/in-memory implementations).

AI Usage:
Sopy: Used AI for writing the code for the visuals.