package oop.pokemon.ui;

import oop.pokemon.battle.AttackResult;
import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;
import oop.pokemon.observer.HealthChangedEvent;
import oop.pokemon.observer.PokemonObserver;
import oop.pokemon.observer.StatusEvent;
import oop.pokemon.team.Team;
import oop.pokemon.team.TeamBattle;
import oop.pokemon.team.TeamObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class BattlePresenter implements TeamObserver {
    private final TeamBattle battle;
    private final BattleView view;
    private final AttackResultFormatter formatter;

    private final List<Runnable> pendingEvents = new ArrayList<>();
    private boolean started;
    private boolean playingTurn;
    private boolean resultShown;

    public BattlePresenter(TeamBattle battle, BattleView view, AttackResultFormatter formatter) {
        this.battle = Objects.requireNonNull(battle);
        this.view = Objects.requireNonNull(view);
        this.formatter = Objects.requireNonNull(formatter);
    }

    public void start() {
        if (started) {
            return;
        }
        started = true;
        battle.addObserver(this);
        battle.getPlayerTeam().getMembers().forEach(this::observePokemon);
        battle.getCpuTeam().getMembers().forEach(this::observePokemon);
        showPlayer(battle.getPlayerActive());
        showCpu(battle.getCpuActive());
        if (battle.isOver()) {
            battle.getWinner().ifPresentOrElse(this::showWin, this::showDraw);
        }
    }

    public void onMoveSelected(Move move) {
        if (!started) {
            throw new IllegalStateException("Start the presenter before selecting a move.");
        }
        if (battle.isOver()) {
            return;
        }
        if (playingTurn) {
            throw new IllegalStateException("A turn is already being played.");
        }
        playingTurn = true;
        try {
            for (AttackResult result : battle.playTurn(move)) {
                view.appendLog(formatter.format(result));
            }
        } finally {
            playingTurn = false;
            List<Runnable> events = List.copyOf(pendingEvents);
            pendingEvents.clear();
            events.forEach(Runnable::run);
        }
    }

    @Override
    public void onSwitchIn(Team team, Pokemon pokemon) {
        dispatch(() -> {
            if (team == battle.getPlayerTeam()) {
                showPlayer(pokemon);
            } else {
                showCpu(pokemon);
            }
            view.appendLog(team.getTrainerName() + " sent out " + pokemon.getName() + ".");
        });
    }

    @Override
    public void onBattleEnded(Team winner, Team loser, int turns) {
        dispatch(() -> showWin(winner));
    }

    @Override
    public void onBattleDraw(Team player, Team cpu, int turns) {
        dispatch(this::showDraw);
    }

    private void observePokemon(Pokemon pokemon) {
        pokemon.addObserver(new PokemonObserver() {
            @Override
            public void onHealthChanged(HealthChangedEvent event) {
                if (isActive(pokemon)) {
                    view.updateHp(pokemon, event.currentHp(), event.maxHp());
                }
            }

            @Override
            public void onStatusEvent(StatusEvent event) {
                dispatch(() -> {
                    view.appendLog(event.message());
                    if (isActive(pokemon)) {
                        view.updateStatus(pokemon, event.statusName());
                    }
                });
            }
        });
    }

    private boolean isActive(Pokemon pokemon) {
        return pokemon == battle.getPlayerActive() || pokemon == battle.getCpuActive();
    }

    private void showPlayer(Pokemon pokemon) {
        view.showPlayerActive(pokemon);
        showPokemonState(pokemon);
        view.showMoves(battle.isOver() ? List.of() : pokemon.getMoves());
    }

    private void showCpu(Pokemon pokemon) {
        view.showCpuActive(pokemon);
        showPokemonState(pokemon);
    }

    private void showPokemonState(Pokemon pokemon) {
        view.updateHp(pokemon, pokemon.getCurrentHp(), pokemon.getStats().maxHp());
        view.updateStatus(pokemon, pokemon.getStatus().name());
    }

    private void showWin(Team winner) {
        if (!resultShown) {
            resultShown = true;
            view.showMoves(List.of());
            view.showWinner(winner.getTrainerName());
        }
    }

    private void showDraw() {
        if (!resultShown) {
            resultShown = true;
            view.showMoves(List.of());
            view.showDraw();
        }
    }

    private void dispatch(Runnable event) {
        if (playingTurn) {
            pendingEvents.add(event);
        } else {
            event.run();
        }
    }
}
