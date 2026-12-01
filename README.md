# Pokémon Fight Simulator

Ben Javier and Sopy Thann · Java 21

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

## Tests

```sh
./gradlew test
```

## Required design patterns

| Pattern | Interfaces | Implementations and use |
| --- | --- | --- |
| Factory | `PokemonFactory`, `TeamFactory` | `JsonPokemonFactory` creates independent Pokémon; `ChosenTeamFactory` and `RandomTeamFactory` select team members. |
| Observer | `PokemonObserver`, `TeamObserver` | `BattleLog` records events; `BattlePresenter` updates the view when HP, status, active Pokémon, or battle results change. |
| State | `StatusCondition` | `Healthy`, `Burned`, `Poisoned`, `Paralyzed`, and `Asleep` control status behavior. |
| Strategy | `MoveStrategy`, `TurnOrder` | CPU move strategies and `SpeedTurnOrder` supply interchangeable battle rules. |

Additional patterns  
**Adapter** (`BattleMatchup` implements `Matchup`),
**Model-View-Presenter** (`BattlePresenter`, `BattleView`, `JavaFxBattleView`),
**Null Object** (`Healthy`),  
**Repository** (`BattleHistoryRepository` and its JSON-file/in-memory implementations).
