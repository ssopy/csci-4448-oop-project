package oop.pokemon.ui;

import oop.pokemon.model.Move;
import oop.pokemon.model.Pokemon;

import java.util.List;

public interface BattleView {
    void showPlayerActive(Pokemon pokemon);

    void showCpuActive(Pokemon pokemon);

    void updateHp(String name, int current, int max);

    default void updateHp(Pokemon pokemon, int current, int max) {
        updateHp(pokemon.getName(), current, max);
    }

    void updateStatus(Pokemon pokemon, String status);

    void showMoves(List<Move> moves);

    void appendLog(String message);

    void showWinner(String trainer);

    void showDraw();
}
