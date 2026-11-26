package org.example.model;

import java.io.Serializable;

public class Tour implements Serializable {
    private final int tourId;
    private final int guideId;
    private final int guestsCount;
    private final int startMinute;  // cas začiatku prehliadky v minútach  od 0:00
    private final int endMinute;   // cas ukončenia prehliadky (startMinute + 30)

    public Tour(int tourId, int guideId, int guestsCount, int startMinute) {
        this.tourId = tourId;
        this.guideId = guideId;
        this.guestsCount = guestsCount;
        this.startMinute = startMinute;
        this.endMinute = startMinute + 30; // prehliadka trvá 30 minút
    }

    public int getTourId() {
        return tourId;
    }

    public int getGuideId() {
        return guideId;
    }

    public int getGuestsCount() {
        return guestsCount;
    }

    public int getStartMinute() {
        return startMinute;
    }

    public int getEndMinute() {
        return endMinute;
    }

    @Override
    public String toString() {
        return "Tour{" + "tourId=" + tourId + ", guideId=" + guideId + ", guestsCount=" + guestsCount + ", time=" + startMinute + "-" + endMinute + '}';
    }
}