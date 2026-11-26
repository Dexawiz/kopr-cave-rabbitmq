package org.example.model;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class CaveState {

    private final AtomicInteger waitingVisitorsCount = new AtomicInteger(0);

    private final List<Guide> guides;
    private final ConcurrentLinkedQueue<Tour> activeTours;

    private final AtomicInteger visitorsExitedLastHour = new AtomicInteger(0);
    private final AtomicInteger totalExitedVisitors = new AtomicInteger(0);

    private static final int MAX_GUESTS_PER_TOUR = 20;
    private static final int MIN_GUESTS_PER_TOUR = 10;

    private int lastGroupEnterMinute = -999;
    private int tourIdCounter = 1;

    private int totalArrivedVisitors = 0;
    private int unservedVisitors = 0;

    private final boolean fixedSchedule;

    private final Map<Integer, Integer> visitorEvents = new HashMap<>();
    private final Set<Integer> tourEvents = new HashSet<>();
    private final Set<Integer> reportEvents = new HashSet<>();

    private int nextMinute = 0;

    private final CountDownLatch finished = new CountDownLatch(1);

    public CaveState(@Value("${cave.guides-count:3}") int guidesCount, @Value("${cave.fixed-schedule:false}") boolean fixedSchedule) {

        this.guides = new ArrayList<>();
        this.activeTours = new ConcurrentLinkedQueue<>();
        this.fixedSchedule = fixedSchedule;

        for (int i = 1; i <= guidesCount; i++) {
            guides.add(new Guide(i));
        }
    }

    // event handlers

    public synchronized void onVisitors(int minute, int count) {

        if (minute < nextMinute) {
            return;
        }

        visitorEvents.putIfAbsent(minute, count);
        processEvents();
    }

    public synchronized void onTourTick(int minute) {

        if (minute < nextMinute) {
            return;
        }

        tourEvents.add(minute);
        processEvents();
    }

    public synchronized void onReportRequest(int minute) {

        if (minute < nextMinute) {
            return;
        }

        reportEvents.add(minute);
        processEvents();
    }

    private void processEvents() {

        while (nextMinute <= 360) {

            boolean needsVisitors = nextMinute < 300;

            boolean needsReport = nextMinute >= 60 && nextMinute % 60 == 0;

            if (!tourEvents.contains(nextMinute)) {
                return;
            }

            if (needsVisitors && !visitorEvents.containsKey(nextMinute)) {
                return;
            }

            if (needsReport && !reportEvents.contains(nextMinute)) {
                return;
            }

            if (needsVisitors) {

                int count = visitorEvents.remove(nextMinute);

                addVisitors(count);
                totalArrivedVisitors += count;

                System.out.println("[Visitor] Added " + count + " visitors. Total waiting: " + getWaitingVisitorsCount());
            }

            processTick(nextMinute);

            tourEvents.remove(nextMinute);

            if (nextMinute == 300) {
                closeCave();
            }

            if (needsReport) {
                reportEvents.remove(nextMinute);
                printReport(nextMinute);
            }

            nextMinute += 5;
        }

        finished.countDown();
    }

    // tours  and guides management

    private void processTick(int currentMinute) {

        // Finish active tours
        for (Tour tour : activeTours) {

            if (tour.getEndMinute() <= currentMinute) {

                removeActiveTour(tour);
                registerExitedGuests(tour.getGuestsCount());

                System.out.println("[Tour] Tour " + tour.getTourId() + " has ended at " + formatTime(currentMinute) + ". Guests exited: " + tour.getGuestsCount());

                for (Guide guide : guides) {

                    if (guide.getId() == tour.getGuideId()) {

                        guide.addWorkedMinutes(30);

                        guide.setState(Guide.GuideState.RESTING);

                        guide.setAvailableAtMinute(tour.getEndMinute() + 15);

                        System.out.println("[Guide] Guide " + guide.getId() + " is resting until " + formatTime(guide.getAvailableAtMinute()));
                    }
                }
            }
        }

        // Update resting guides
        for (Guide guide : guides) {

            if (guide.getState() == Guide.GuideState.RESTING && currentMinute >= guide.getAvailableAtMinute()) {

                guide.setState(Guide.GuideState.AVAILABLE);

                System.out.println("[Guide] Guide " + guide.getId() + " is now available at " + formatTime(currentMinute));
            }
        }

        // Do not start new tours after 15:00
        if (currentMinute > 300) {
            return;
        }

        int minGuests = MIN_GUESTS_PER_TOUR;

        // Fixed schedule mode
        if (fixedSchedule) {

            if (currentMinute % 30 != 0) {
                return;
            }

            minGuests = 1;
        }

        // Check waiting visitors
        if (getWaitingVisitorsCount() < minGuests) {
            return;
        }

        // Check interval between groups
        if (currentMinute - lastGroupEnterMinute < 10) {
            return;
        }

        // Find available guide
        Guide availableGuide = guides.stream().filter(g -> g.getState() == Guide.GuideState.AVAILABLE).findFirst().orElse(null);

        if (availableGuide == null) {
            return;
        }

        int guestsForTour = Math.min(getWaitingVisitorsCount(), MAX_GUESTS_PER_TOUR);

        removeVisitors(guestsForTour);

        availableGuide.setState(Guide.GuideState.ON_TOUR);

        availableGuide.setAvailableAtMinute(currentMinute + 30 + 15);

        Tour tour = new Tour(tourIdCounter++, availableGuide.getId(), guestsForTour, currentMinute);

        addActiveTour(tour);

        lastGroupEnterMinute = currentMinute;

        System.out.printf(">>> Tour: %d, Guide: %d, Guests: %d, Time: %s%n", tour.getTourId(), tour.getGuideId(), tour.getGuestsCount(), formatTime(currentMinute));
    }

    //reports

    private void printReport(int currentMinute) {

        int exitedLastHour = fetchAndResetExitedLastHour();

        System.out.println("\n==================================================");
        System.out.println("       REPORT ON " + formatTime(currentMinute));
        System.out.println("==================================================");

        System.out.println("1. WAITING VISITORS: " + getWaitingVisitorsCount());

        System.out.println("2. GROUPS WITH GUIDE:");

        if (activeTours.isEmpty()) {

            System.out.println("No active tours at this time.");

        } else {

            for (Tour tour : activeTours) {

                System.out.println("Tour ID: " + tour.getTourId() + ", Guide ID: " + tour.getGuideId() + ", Guests Count: " + tour.getGuestsCount() + ", Time: " + formatTime(tour.getStartMinute()) + " - " + formatTime(tour.getEndMinute()));
            }
        }

        System.out.println("3. EXITED VISITORS LAST HOUR: " + exitedLastHour);

        System.out.println("==================================================");

        if (currentMinute == 360) {
            printFinalReport();
        }
    }

    private void printFinalReport() {

        System.out.println("\n==================================================");
        System.out.println("      REPORT ON GUIDES WORKED MINUTES");
        System.out.println("==================================================");

        for (Guide guide : guides) {

            System.out.printf("Sprievodca #%d odpracoval: %d minút%n", guide.getId(), guide.getWorkedMinutes());
        }

        System.out.println("\n==================================================");
        System.out.println("             FINAL STATISTICS");
        System.out.println("==================================================");

        System.out.println("GUIDES COUNT: " + guides.size());

        System.out.println("FIXED SCHEDULE: " + fixedSchedule);

        System.out.println("TOTAL ARRIVED VISITORS: " + totalArrivedVisitors);

        System.out.println("TOTAL EXITED VISITORS: " + totalExitedVisitors.get());

        System.out.println("UNSERVED VISITORS: " + unservedVisitors);

        System.out.println("==================================================");
    }

    // cave state management

    private void addVisitors(int count) {
        waitingVisitorsCount.addAndGet(count);
    }

    private int getWaitingVisitorsCount() {
        return waitingVisitorsCount.get();
    }

    private void removeVisitors(int count) {
        waitingVisitorsCount.addAndGet(-count);
    }

    private void addActiveTour(Tour tour) {
        activeTours.add(tour);
    }

    private void removeActiveTour(Tour tour) {
        activeTours.remove(tour);
    }

    private void registerExitedGuests(int count) {
        visitorsExitedLastHour.addAndGet(count);
        totalExitedVisitors.addAndGet(count);
    }

    private int fetchAndResetExitedLastHour() {
        return visitorsExitedLastHour.getAndSet(0);
    }

    private void closeCave() {

        unservedVisitors += waitingVisitorsCount.getAndSet(0);

        System.out.println("[Cave] Working hours ended.");
    }

    private String formatTime(int minute) {

        return String.format("%02d:%02d", 10 + minute / 60, minute % 60);
    }

    public boolean awaitCompletion() throws InterruptedException {

        return finished.await(120, TimeUnit.SECONDS);
    }
}