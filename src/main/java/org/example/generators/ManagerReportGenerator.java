package org.example.generators;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ManagerReportGenerator {

    private final RabbitTemplate rabbitTemplate;
    private final ClockGenerator clockGenerator;

    private int currentMinute = 0;

    public ManagerReportGenerator(RabbitTemplate rabbitTemplate, ClockGenerator clockGenerator) {
        this.rabbitTemplate = rabbitTemplate;
        this.clockGenerator = clockGenerator;
    }

    @Scheduled(fixedRate = 1000)
    public void generateReportEvent() {

        if (!clockGenerator.isStarted() || currentMinute > ClockGenerator.END_MINUTE) {
            return;
        }

        if (currentMinute >= 60 && currentMinute % 60 == 0) {

            rabbitTemplate.convertAndSend("cave_exchange", "report.request", String.valueOf(currentMinute));
        }

        currentMinute += ClockGenerator.STEP;
    }
}