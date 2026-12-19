package org.example.producer;

import org.example.common.RabbitMQConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@Import(RabbitMQConfig.class)
public class ProducerApplication {
    public static void main(String[] args) throws Exception {
        try (var context = SpringApplication.run(ProducerApplication.class, args)) {
            context.getBean(Generators.class).awaitEnd();
        }
    }
}