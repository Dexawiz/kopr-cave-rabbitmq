package org.example.generators;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TourGenerator {

    private final RabbitTemplate rabbitTemplate;
    private final ClockGenerator clockGenerator;

    private int currentMinute = 0;

    public TourGenerator(RabbitTemplate rabbitTemplate, ClockGenerator clockGenerator) {
        this.rabbitTemplate = rabbitTemplate;
        this.clockGenerator = clockGenerator;
    }

    @Scheduled(fixedRate = 1000)
    public void generateTourEvent() {

        if (!clockGenerator.isStarted() || currentMinute > 360) {
            return;
        }

        rabbitTemplate.convertAndSend("cave_exchange", "tour.tick", String.valueOf(currentMinute));

        currentMinute += 5;
    }
}