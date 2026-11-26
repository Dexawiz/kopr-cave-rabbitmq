package org.example.consumer;

import org.example.model.CaveState;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class CaveConsumer {

    private final CaveState caveState;

    public CaveConsumer(CaveState caveState) {
        this.caveState = caveState;
    }

    @RabbitListener(queues = "visitor_queue")
    public void onVisitor(String message) {

        String[] parts = message.split(":");

        int minute = Integer.parseInt(parts[0]);
        int count = Integer.parseInt(parts[1]);

        caveState.onVisitors(minute, count);
    }

    @RabbitListener(queues = "tour_queue")
    public void onTour(String message) {

        int minute = Integer.parseInt(message);

        caveState.onTourTick(minute);
    }

    @RabbitListener(queues = "report_queue")
    public void onReport(String message) {

        int minute = Integer.parseInt(message);

        caveState.onReportRequest(minute);
    }
}