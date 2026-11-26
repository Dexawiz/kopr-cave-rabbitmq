package org.example.generators;

import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ClockGenerator {

    public static final int STEP = 5;
    public static final int CLOSING_MINUTE = 300;
    public static final int END_MINUTE = 360;

    private final RabbitAdmin rabbitAdmin;

    private volatile boolean started = false;

    public ClockGenerator(RabbitAdmin rabbitAdmin) {
        this.rabbitAdmin = rabbitAdmin;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {

        rabbitAdmin.initialize();

        started = true;

        System.out.println("=== Simulation started ===");
    }

    public boolean isStarted() {
        return started;
    }

    public static String formatTime(int minute) {

        return String.format("%02d:%02d", 10 + minute / 60, minute % 60);
    }
}