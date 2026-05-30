package com.retailer.rewards;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Retailer Rewards Program application.
 *
 * <p>This Spring Boot application exposes a REST API that calculates customer
 * reward points based on purchase transaction history. Points are awarded as
 * follows: 1 point per dollar spent between $50 and $100, and 2 points per
 * dollar spent above $100 in each transaction.</p>
 */
@SpringBootApplication
public class RewardsApplication {

    /**
     * Main method that starts the Spring Boot application.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        SpringApplication.run(RewardsApplication.class, args);
    }
}
