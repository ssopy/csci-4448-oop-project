package oop.pokemon.team;

import oop.pokemon.battle.AttackResult;
import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TeamBattle {
    private final Team player;
    private final Team cpu;
    private final MatchupFactory matchups;
    private final List<TeamObserver> observers = new ArrayList<>();
    private Matchup matchup;
    private int turnCount;
    private boolean over;
    private Optional<Team> winner = Optional.empty();

    public TeamBattle(Team player, Team cpu, MatchupFactory matchups) {
        this.player = Objects.requireNonNull(player);
        this.cpu = Objects.requireNonNull(cpu);
        this.matchups = Objects.requireNonNull(matchups);
        if (player == cpu) {
            throw new IllegalArgumentException("Each side needs its own team.");
        }
        if (player.getActive().isFainted() || cpu.getActive().isFainted()) {
            throw new IllegalArgumentException("Both teams must start with a non-fainted active Pokemon.");
        }
        matchup = createMatchup();
    }

    public List<AttackResult> playTurn(Move playerMove) {
        if (over) {
            throw new IllegalStateException("The team battle is already over.");
        }
        List<AttackResult> results = matchup.playTurn(playerMove);
        turnCount++;

        Optional<Pokemon> playerReplacement = player.getActive().isFainted()
                ? player.sendOutNext() : Optional.empty();
        Optional<Pokemon> cpuReplacement = cpu.getActive().isFainted()
                ? cpu.sendOutNext() : Optional.empty();

        boolean playerUsable = player.hasUsablePokemon();
        boolean cpuUsable = cpu.hasUsablePokemon();
        over = !playerUsable || !cpuUsable;
        if (over) {
            winner = playerUsable ? Optional.of(player)
                    : cpuUsable ? Optional.of(cpu) : Optional.empty();
        } else if (playerReplacement.isPresent() || cpuReplacement.isPresent()) {
            matchup = createMatchup();
        }

        List<TeamObserver> listeners = List.copyOf(observers);
        playerReplacement.ifPresent(pokemon ->
                listeners.forEach(observer -> observer.onSwitchIn(player, pokemon)));
        cpuReplacement.ifPresent(pokemon ->
                listeners.forEach(observer -> observer.onSwitchIn(cpu, pokemon)));
        if (over) {
            for (TeamObserver observer : listeners) {
                if (winner.isPresent()) {
                    Team winningTeam = winner.orElseThrow();
                    observer.onBattleEnded(winningTeam, winningTeam == player ? cpu : player, turnCount);
                } else {
                    observer.onBattleDraw(player, cpu, turnCount);
                }
            }
        }
        return results;
    }

    public boolean isOver() {
        return over;
    }

    /** Empty while the battle is in progress or when both teams draw. */
    public Optional<Team> getWinner() {
        return winner;
    }

    public int getTurnCount() {
        return turnCount;
    }

    public Pokemon getPlayerActive() {
        return player.getActive();
    }

    public Pokemon getCpuActive() {
        return cpu.getActive();
    }

    public Team getPlayerTeam() {
        return player;
    }

    public Team getCpuTeam() {
        return cpu;
    }

    public void addObserver(TeamObserver observer) {
        Objects.requireNonNull(observer);
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    private Matchup createMatchup() {
        return Objects.requireNonNull(matchups.create(player.getActive(), cpu.getActive()));
    }
}
