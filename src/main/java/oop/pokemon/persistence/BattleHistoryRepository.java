package oop.pokemon.persistence;

import java.util.List; 

//save and read only through this interface
public interface BattleHistoryRepository {
    //append a record to history
    void save(BattleRecord record);

    //every record sorted by oldest
    List<BattleRecord> findAll();

    //how many saved battles trainer has won
    default long winsFor(String trainer){
        return findAll().stream().filter(record -> record.winner().equals(trainer)).count();
    }
}