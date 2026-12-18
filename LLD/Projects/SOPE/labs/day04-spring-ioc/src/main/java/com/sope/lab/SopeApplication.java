
package com.sope.lab;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SopeApplication {

    public static void main(String[] args) {

        SpringApplication.run(
            SopeApplication.class, args
        ).close();
    }

    @Bean
    public CommandLineRunner demo(OrderService service) {

        return args -> {

            Order order = new Order(
                "ORD-1001",
                new BigDecimal("1499.00")
            );

            service.processPayment(order);

            System.out.println(
                "[3] Order status: " + order.getStatus()
            );
        };
    }
}
