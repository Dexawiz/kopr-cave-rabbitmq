package org.example.consumer;

import org.example.common.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static org.example.common.RabbitMQConstants.*;

@Component
public class CaveConsumer {
    private final Statistics statistics;

    public CaveConsumer(Statistics statistics) {
        this.statistics = statistics;
    }

    @RabbitListener(queues = ARRIVAL_QUEUE)
    public void onArrival(ArrivalMessage message) {
        statistics.addArrival(message);
    }

    @RabbitListener(queues = ENTRY_QUEUE)
    public void onEntry(EntryMessage message) {
        statistics.addEntry(message);
    }

    @RabbitListener(queues = REPORT_QUEUE)
    public void onReport(ReportMessage message) {
        statistics.addReport(message);
    }
}