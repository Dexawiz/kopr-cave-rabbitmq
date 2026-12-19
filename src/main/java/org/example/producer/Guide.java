package org.example.producer;

import org.example.common.Tour;

public class Guide {
    private final int id;
    private int availableFrom;

    public Guide(int id) {
        this.id = id;
    }

    public boolean isAvailable(int minute) {
        return minute >= availableFrom;
    }

    public Tour startTour(int minute, int visitors) {
        Tour tour = new Tour(id, visitors, minute);
        availableFrom = tour.endMinute() + 15;
        return tour;
    }
}