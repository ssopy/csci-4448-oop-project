package oop.pokemon.persistence;

import java.util.ArrayList;
import java.util.List; 
import java.util.Objects;

//no I/O, list-backed repo
public class InMemoryBattleHistoryRepository implements BattleHistoryRepository {
    //used for tests, doesn't touch disk terminates at epoch
    private final List<BattleRecord> records = new ArrayList<>();

    @Override 
    public void save(BattleRecord record){
        records.add(Objects.requireNonNull(record));
    }

    @Override 
    public List<BattleRecord> findAll() {
        return List.copyOf(records);
    }
}