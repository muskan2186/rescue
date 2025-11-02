package com.example.FoodRescue;

import org.springframework.boot.SpringApplication;

public class TestFoodRescueApplication {

	public static void main(String[] args) {
		SpringApplication.from(FoodRescueApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
