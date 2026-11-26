package org.example.generators;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@ConditionalOnProperty(name = "cave.mode", havingValue = "replay")
public class RecordGenerator {

    private final RabbitTemplate rabbitTemplate;
    private final ClockGenerator clockGenerator;

    private final List<Integer> visitorCounts = new ArrayList<>();

    private int step = 0;

    public RecordGenerator(RabbitTemplate rabbitTemplate, ClockGenerator clockGenerator) throws IOException {

        this.rabbitTemplate = rabbitTemplate;
        this.clockGenerator = clockGenerator;

        try (BufferedReader br = new BufferedReader(new FileReader("visitors_log.txt"))) {

            String line;

            while ((line = br.readLine()) != null) {

                String[] parts = line.split(":");

                int recordedStep = Integer.parseInt(parts[0].trim().split(" ")[1]);

                int count = Integer.parseInt(parts[1].trim().split(" ")[0]);

                if (recordedStep != visitorCounts.size() || count < 0 || count > 5) {

                    throw new IllegalStateException("Invalid visitor record");
                }

                visitorCounts.add(count);
            }
        }

        if (visitorCounts.size() != 60) {

            throw new IllegalStateException("Expected 60 recorded visitor events");
        }
    }

    @Scheduled(fixedRate = 1000)
    public void generateVisitors() {

        if (!clockGenerator.isStarted() || step >= visitorCounts.size()) {
            return;
        }

        int visitorsCount = visitorCounts.get(step);

        String message = (step * 5) + ":" + visitorsCount;

        rabbitTemplate.convertAndSend("cave_exchange", "visitor.arrived", message);

        System.out.println("[Record] Sent visitor count: " + message);

        step++;
    }
}