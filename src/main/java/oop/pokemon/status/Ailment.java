package oop.pokemon.status;

//abstract class for all the debuffed statuses
abstract class Ailment implements StatusCondition{
    @Override 
    public final StatusCondition apply(StatusCondition incoming){
        return this; //cannot replace
    }
}