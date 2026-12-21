package org.example.producer;

import org.example.common.ReportMessage;
import org.example.common.Tour;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CaveState {
    public static final int OPEN = 10 * 60;
    public static final int CLOSE = 15 * 60;
    public static final int END = 16 * 60;
    public static final int STEP = 5;

    private final String scenario;
    private final boolean fixedSchedule;
    private final List<Guide> guides = new ArrayList<>();
    private final List<Tour> activeTours = new ArrayList<>();
    private int waiting;
    private int unserved;
    private int exitedLastHour;
    private int totalTours;
    private int lastEntry = OPEN - 10;

    public CaveState(String scenario, int guideCount, boolean fixedSchedule) {
        this.scenario = scenario;
        this.fixedSchedule = fixedSchedule;
        for (int id = 1; id <= guideCount; id++) {
            guides.add(new Guide(id));
        }
    }

    public String scenario() {
        return scenario;
    }

    // Volá sa raz za krok pod zámkom Generators.
    public Optional<Tour> processTours(int minute, int arrivals) {
        waiting += arrivals;
        var iterator = activeTours.iterator();
        while (iterator.hasNext()) {
            Tour tour = iterator.next();
            if (tour.endMinute() <= minute) {
                exitedLastHour += tour.visitorsCount();
                iterator.remove();
            }
        }

        Optional<Tour> started = tryStartTour(minute);
        if (minute == CLOSE) {
            unserved = waiting;
            waiting = 0;
        }
        return started;
    }

    private Optional<Tour> tryStartTour(int minute) {
        if (minute < OPEN || minute > CLOSE || minute - lastEntry < 10) {
            return Optional.empty();
        }
        if (fixedSchedule) {
            if (minute % 30 != 0 || waiting == 0) {
                return Optional.empty();
            }
        } else {
            if (waiting < 10) {
                return Optional.empty();
            }
        }

        for (Guide guide : guides) {
            if (guide.isAvailable(minute)) {
                int size = Math.min(waiting, 20);
                Tour tour = guide.startTour(minute, size);
                waiting -= size;
                lastEntry = minute;
                totalTours++;
                activeTours.add(tour);
                return Optional.of(tour);
            }
        }
        return Optional.empty();
    }

    public ReportMessage createReport(int minute, int scenarios, int arrivalCount) {
        ReportMessage report = new ReportMessage(scenario, scenarios, guides.size(),
                minute, waiting, activeTours, exitedLastHour, unserved, totalTours, arrivalCount);
        exitedLastHour = 0;
        return report;
    }
}