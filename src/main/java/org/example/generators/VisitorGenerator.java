package org.example.generators;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

@Component
@ConditionalOnProperty(name = "cave.mode", havingValue = "random", matchIfMissing = true)
public class VisitorGenerator {

    private final RabbitTemplate rabbitTemplate;
    private final ClockGenerator clockGenerator;

    private int currentMinute = 0;

    public VisitorGenerator(RabbitTemplate rabbitTemplate, ClockGenerator clockGenerator) {
        this.rabbitTemplate = rabbitTemplate;
        this.clockGenerator = clockGenerator;
    }

    @Scheduled(fixedRate = 1000)
    public void generateVisitors() throws IOException {

        if (!clockGenerator.isStarted() || currentMinute >= 300) {
            return;
        }

        int visitorsCount = (int) (Math.random() * 6);

        try (PrintWriter writer = new PrintWriter(new FileWriter("visitors_log.txt", currentMinute != 0))) {

            writer.println("Step " + currentMinute / 5 + ": " + visitorsCount + " visitors arrived.");
        }

        String message = currentMinute + ":" + visitorsCount;

        rabbitTemplate.convertAndSend("cave_exchange", "visitor.arrived", message);

        System.out.printf("[Visitor] Time: %s, Arrived visitors: %d%n", ClockGenerator.formatTime(currentMinute), visitorsCount);

        currentMinute += 5;
    }
}