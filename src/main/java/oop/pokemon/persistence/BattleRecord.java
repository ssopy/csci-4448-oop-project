package oop.pokemon.persistence;

//saves to files for Gson
public record BattleRecord(String playerTrainer, String cpuTrainer, String winner, int turns, String difficulty, long epochMillis){
    //save and load history
    public BattleRecord{
        requireText(playerTrainer, "playerTrainer");
        requireText(cpuTrainer, "cpuTrainer");
        requireText(winner, "winner");
        requireText(difficulty, "difficulty");
        //reject bad records
        if(turns < 0 ){
            throw new IllegalArgumentException("turns cannot be negative");
        }
    }

    private static void requireText(String value, String field){
        if(value == null || value.isBlank()){
            throw new IllegalArgumentException(field + " must not be blank.");
        }
    }
}