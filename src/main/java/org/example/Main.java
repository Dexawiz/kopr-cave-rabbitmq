package org.example;

import org.example.model.CaveState;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class Main {

    public static void main(String[] args) throws InterruptedException {

        try (var context = SpringApplication.run(Main.class, args)) {

            CaveState caveState = context.getBean(CaveState.class);

            if (!caveState.awaitCompletion()) {

                throw new IllegalStateException("Simulation did not finish in time");
            }

            System.out.println("=== Simulation finished ===");
        }
    }
}