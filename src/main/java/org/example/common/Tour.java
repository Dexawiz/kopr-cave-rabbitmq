package org.example.common;

public record Tour(int guideId, int visitorsCount, int startMinute) {
    public static final int TOUR_DURATION = 30;

    public int endMinute() {
        return startMinute + TOUR_DURATION;
    }

    public static String time(int minute) {
        return "%02d:%02d".formatted(minute / 60, minute % 60);
    }
}