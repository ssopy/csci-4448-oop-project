package oop.pokemon.ui;

import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;

import java.util.ArrayList;
import java.util.List;

final class FakeBattleView implements BattleView {
    record HpUpdate(Pokemon pokemon, int current, int max) { }

    record StatusUpdate(Pokemon pokemon, String status) { }

    Pokemon playerActive;
    Pokemon cpuActive;
    List<Move> moves = List.of();
    final List<HpUpdate> hpUpdates = new ArrayList<>();
    final List<StatusUpdate> statuses = new ArrayList<>();
    final List<String> logs = new ArrayList<>();
    final List<String> winners = new ArrayList<>();
    final List<String> actions = new ArrayList<>();
    int playerShows;
    int cpuShows;
    int legacyHpCalls;
    int draws;

    @Override
    public void showPlayerActive(Pokemon pokemon) {
        playerActive = pokemon;
        playerShows++;
        actions.add("player:" + pokemon.getName());
    }

    @Override
    public void showCpuActive(Pokemon pokemon) {
        cpuActive = pokemon;
        cpuShows++;
        actions.add("cpu:" + pokemon.getName());
    }

    @Override
    public void updateHp(String name, int current, int max) {
        legacyHpCalls++;
    }

    @Override
    public void updateHp(Pokemon pokemon, int current, int max) {
        hpUpdates.add(new HpUpdate(pokemon, current, max));
    }

    @Override
    public void updateStatus(Pokemon pokemon, String status) {
        statuses.add(new StatusUpdate(pokemon, status));
    }

    @Override
    public void showMoves(List<Move> moves) {
        this.moves = List.copyOf(moves);
    }

    @Override
    public void appendLog(String message) {
        logs.add(message);
        actions.add("log:" + message);
    }

    @Override
    public void showWinner(String trainer) {
        winners.add(trainer);
        actions.add("winner:" + trainer);
    }

    @Override
    public void showDraw() {
        draws++;
        actions.add("draw");
    }
}
