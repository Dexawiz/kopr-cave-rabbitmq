package org.example.common;

public final class RabbitMQConstants {
    private RabbitMQConstants() {}

    public static final String EXCHANGE = "stalaktit.v2.exchange";
    public static final String ARRIVAL_QUEUE = "stalaktit.v2.arrival";
    public static final String ENTRY_QUEUE = "stalaktit.v2.entry";
    public static final String REPORT_QUEUE = "stalaktit.v2.report";

    public static final String ARRIVAL_KEY = "visitor.arrival";
    public static final String ENTRY_KEY = "tour.entry";
    public static final String REPORT_KEY = "cave.report";
}