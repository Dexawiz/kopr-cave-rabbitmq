package org.example.consumer;

import org.example.common.*;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CountDownLatch;

@Component
public class Statistics {
    public Statistics() {
        System.out.println("Waiting for reports...");
    }

    private final Map<Integer, Integer> arrivals = new HashMap<>();
    // Map of scenario -> (time -> report)
    private final Map<String, Map<Integer, Tour>> entries = new HashMap<>();
    private final Map<String, Map<Integer, ReportMessage>> reports = new LinkedHashMap<>();
    private final CountDownLatch finished = new CountDownLatch(1);

    public synchronized void addArrival(ArrivalMessage message) {
        arrivals.putIfAbsent(message.time(), message.visitorCount());
        checkEnd();
    }

    public synchronized void addEntry(EntryMessage message) {
        Tour tour = message.tour();
        entries.computeIfAbsent(message.scenario(), key -> new HashMap<>())
                .putIfAbsent(tour.startMinute(), tour);
        checkEnd();
    }

    public synchronized void addReport(ReportMessage report) {
        var hourly = reports.computeIfAbsent(report.scenario(), key -> new HashMap<>()).putIfAbsent(report.time(), report);
        if (hourly == null) {
            printReport(report);
        }
        checkEnd();
    }


    private void printReport(ReportMessage report) {
        int inside = report.activeTours().stream().mapToInt(Tour::visitorsCount).sum();
        String scenario = report.scenarioCount() > 1 ? report.scenario() + " | " : "";
        StringJoiner groups = new StringJoiner(", ");
        for (Tour tour : report.activeTours()) {
            groups.add("#" + tour.guideId() + ": " + tour.visitorsCount());
        }
        String details = inside == 0 ? "" : " (" + groups + ")";
        System.out.printf("[%s] %sWaiting: %d | Inside: %d%s | Exited: %d%n",
                Tour.time(report.time()), scenario, report.waitingVisitors(),
                inside, details, report.exitedLastHour());
    }

    // Poradie medzi rôznymi radmi nie je zaručené.
    private void checkEnd() {
        if (finished.getCount() == 0 || !reports.containsKey("STANDARD")) return;
        for (var item : reports.entrySet()) {
            var hourly = item.getValue();
            ReportMessage last = hourly.get(16 * 60);
            if (last == null || hourly.size() != 6)
                return;
            if (reports.size() != last.scenarioCount() || arrivals.size() != last.arrivalCount())
                return;
            if (entries.getOrDefault(item.getKey(), Map.of()).size() != last.totalTours())
                return;
        }
        printSummary();
        finished.countDown();
    }

    private int served(String scenario) {
        return entries.getOrDefault(scenario, Map.of()).values().stream()
                .mapToInt(Tour::visitorsCount).sum();
    }

    private void printSummary() {
        int arrived = arrivals.values().stream().mapToInt(Integer::intValue).sum();
        int baseline = served("STANDARD");
        System.out.printf("%n=== Daily summary | Arrivals: %d ===%n", arrived);
        for (String scenario : reports.keySet()) {
            var hourly = reports.get(scenario);
            ReportMessage last = hourly.get(16 * 60);
            int exited = hourly.values().stream().mapToInt(ReportMessage::exitedLastHour).sum();
            int served = served(scenario);
            int[] minutes = new int[last.guideCount()];
            for (Tour tour : entries.getOrDefault(scenario, Map.of()).values()) {
                minutes[tour.guideId() - 1] += Tour.TOUR_DURATION;
            }
            String change = scenario.equals("STANDARD") ? "" : " (%+d)".formatted(served - baseline);
            System.out.printf("%s | Served: %d%s | Unserved: %d | Guide min: %s%n",
                    scenario, served, change, last.unservedVisitors(), Arrays.toString(minutes));
            if (served != exited || served + last.unservedVisitors() != arrived) {
                System.out.println("Warning: visitor totals do not match.");
            }
        }
    }

    public void awaitEnd() throws InterruptedException {
        finished.await();
    }
}