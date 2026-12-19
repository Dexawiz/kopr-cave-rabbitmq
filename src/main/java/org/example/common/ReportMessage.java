package org.example.common;

import java.util.List;

public record ReportMessage(
        String scenario,
        int scenarioCount,
        int guideCount,
        int time,
        int waitingVisitors,
        List<Tour> activeTours,
        int exitedLastHour,
        int unservedVisitors,
        int totalTours,
        int arrivalCount
) {
    public ReportMessage {
        activeTours = List.copyOf(activeTours);
    }
}