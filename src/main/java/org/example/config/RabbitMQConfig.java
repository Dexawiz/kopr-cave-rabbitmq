package org.example.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "cave_exchange";

    public static final String VISITOR_QUEUE = "visitor_queue";
    public static final String TOUR_QUEUE = "tour_queue";
    public static final String REPORT_QUEUE = "report_queue";

    @Bean
    public DirectExchange caveExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue visitorQueue() {
        return new Queue(VISITOR_QUEUE, false);
    }

    @Bean
    public Queue tourQueue() {
        return new Queue(TOUR_QUEUE, false);
    }

    @Bean
    public Queue reportQueue() {
        return new Queue(REPORT_QUEUE, false);
    }

    @Bean
    public Binding visitorBinding() {
        return BindingBuilder.bind(visitorQueue()).to(caveExchange()).with("visitor.arrived");
    }

    @Bean
    public Binding tourBinding() {
        return BindingBuilder.bind(tourQueue()).to(caveExchange()).with("tour.tick");
    }

    @Bean
    public Binding reportBinding() {
        return BindingBuilder.bind(reportQueue()).to(caveExchange()).with("report.request");
    }

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {

        return new RabbitAdmin(connectionFactory);
    }
}

