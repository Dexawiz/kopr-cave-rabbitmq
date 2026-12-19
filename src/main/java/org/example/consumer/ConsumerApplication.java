package org.example.consumer;

import org.example.common.RabbitMQConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(RabbitMQConfig.class)
public class ConsumerApplication {
    public static void main(String[] args) throws Exception {
        try (var context = SpringApplication.run(ConsumerApplication.class, args)) {

            context.getBean(Statistics.class).awaitEnd();
        }
    }
}