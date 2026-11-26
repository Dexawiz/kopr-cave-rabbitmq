package org.example.model;

public class Guide {
    public enum GuideState {
        AVAILABLE, // k dispozícii na prehliadku
        ON_TOUR, // prehliadka trvá 30 minút
        RESTING //  aspoň 15 minút oddýchnuť
    }

    private final int id;
    private GuideState state;
    private int availableAtMinute; // kedy bude sprievodca opäť k dispozícii
    private int workedMinutes; // počet minút, ktoré sprievodca odpracoval

    public Guide(int id) {
        this.id = id;
        this.state = GuideState.AVAILABLE;
        this.availableAtMinute = 0; // sprievodca je k dispozícii od začiatku simulácie
        this.workedMinutes = 0;
    }

    public int getId() {
        return id;
    }

    public synchronized GuideState getState() {
        return state;
    }

    public synchronized void setState(GuideState state) {
        this.state = state;
    }

    public synchronized int getAvailableAtMinute() {
        return availableAtMinute;
    }

    public synchronized void setAvailableAtMinute(int availableAtMinute) {
        this.availableAtMinute = availableAtMinute;
    }

    public synchronized int getWorkedMinutes() {
        return workedMinutes;
    }

    public synchronized void addWorkedMinutes(int minutes) {
        this.workedMinutes += minutes;
    }

    @Override
    public String toString() {
        return "Guide{id=" + id + ", state=" + state + ", availableAtMinute=" + availableAtMinute + "}";
    }
}