package org.example.producer;

import org.example.common.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

import static org.example.common.RabbitMQConstants.*;
import static org.example.producer.CaveState.*;

@Component
public class Generators {
    private final RabbitTemplate rabbit;
    private final boolean replay;
    private final Path file;
    private final List<CaveState> caves = new ArrayList<>();
    private final List<Integer> counts = new ArrayList<>();
    private final CompletableFuture<Void> finished = new CompletableFuture<>();

    private int nextArrival = OPEN;
    private int nextEntry = OPEN;
    private int nextReport = OPEN + 60;

    public Generators(RabbitTemplate rabbit,
                      @Value("${simulation.replay:false}") boolean replay,
                      @Value("${simulation.file:arrivals.txt}") String filename) throws IOException {
        this.rabbit = rabbit;
        this.replay = replay;
        file = Path.of(filename);
        caves.add(new CaveState("STANDARD", 3, false));

        if (replay) {
            loadArrivals();
            caves.add(new CaveState("TWO", 2, false));
            caves.add(new CaveState("FOUR", 4, false));
            caves.add(new CaveState("FIXED", 3, true));
        }
    }

    @Scheduled(fixedRateString = "${simulation.tick-duration:1000}")
    public synchronized void arrivals() {
        if (finished.isDone() || nextArrival >= CLOSE) return;

        int index = (nextArrival - OPEN) / STEP;
        if (!replay) {
            counts.add(ThreadLocalRandom.current().nextInt(6));
        }
        int count = counts.get(index);
        send(ARRIVAL_KEY, new ArrivalMessage(nextArrival, count));

        nextArrival += STEP;
    }

    @Scheduled(fixedRateString = "${simulation.tick-duration:1000}")
    public synchronized void entries() {
        if (finished.isDone() || nextEntry > nextReport || nextEntry > END) return;
        // Wait until the next report is sent, so that the reports are printed in order.
        if (nextEntry < CLOSE && nextArrival <= nextEntry) return;

        int count = nextEntry < CLOSE ? counts.get((nextEntry - OPEN) / STEP) : 0;
        // Print arrivals here so the event log stays in simulation order.
        if ( count > 0) {
            System.out.printf("[%s] Arrivals: %d%n", Tour.time(nextEntry), count);
        }
        for (CaveState cave : caves) {
            cave.processTours(nextEntry, count).ifPresent(tour -> {
                send(ENTRY_KEY, new EntryMessage(cave.scenario(), tour));
//                if (!replay) {
                    System.out.printf("[%s] Tour: %d visitors, guide #%d%n",
                            Tour.time(nextEntry), tour.visitorsCount(), tour.guideId());
//                }
            });
        }
        nextEntry += STEP;
    }

    @Scheduled(fixedRateString = "${simulation.tick-duration:1000}")
    public synchronized void reports() {
        // Vstupy aj výstupy v celú hodinu už musia byť spracované.
        if (finished.isDone() || nextEntry <= nextReport) return;

        for (CaveState cave : caves) {
            send(REPORT_KEY, cave.createReport(nextReport, caves.size(),
                    (nextArrival - OPEN) / STEP));
        }
        System.out.printf("[%s] %s%n", Tour.time(nextReport),
                replay ? "Reports sent" : "Report sent");
        if (nextReport == END) {
            finished.complete(null);
        }
        nextReport += 60;
    }

    private void send(String key, Object message) {
        try {
            rabbit.invoke(channel -> {
                channel.convertAndSend(EXCHANGE, key, message);
                channel.waitForConfirmsOrDie(5000);
                return null;
            });
        } catch (RuntimeException e) {
            finished.completeExceptionally(e);
            throw e;
        }
    }

    private void loadArrivals() throws IOException {
        List<String> lines = Files.readAllLines(file);
        if (lines.size() != (CLOSE - OPEN) / STEP) {
            throw new IOException("The recording must contain 60 lines.");
        }
        for (String line : lines) {
            int minute = OPEN + counts.size() * STEP;
            if (!line.matches(minute + ";[0-5]")) {
                throw new IOException("Invalid recording line: " + line);
            }
            counts.add(Integer.parseInt(line.split(";")[1]));
        }
    }

    public void awaitEnd() throws Exception {
        finished.get();
        System.out.println(replay ? "Replay complete." : "Simulation complete.");
//        if (!replay) {
            List<String> lines = new ArrayList<>();
            for (int i = 0; i < counts.size(); i++) {
                lines.add((OPEN + i * STEP) + ";" + counts.get(i));
            }
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(temp, lines);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Saved: " + file.getFileName());
//        }
    }
}