package org.example.common;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.example.common.RabbitMQConstants.*;

@Configuration
public class RabbitMQConfig {
    @Bean
    public Declarables topology() {
        DirectExchange exchange = new DirectExchange(EXCHANGE);
        Queue arrivals = new Queue(ARRIVAL_QUEUE);
        Queue entries = new Queue(ENTRY_QUEUE);
        Queue reports = new Queue(REPORT_QUEUE);

        return new Declarables(exchange, arrivals, entries, reports,
                BindingBuilder.bind(arrivals).to(exchange).with(ARRIVAL_KEY),
                BindingBuilder.bind(entries).to(exchange).with(ENTRY_KEY),
                BindingBuilder.bind(reports).to(exchange).with(REPORT_KEY));
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}