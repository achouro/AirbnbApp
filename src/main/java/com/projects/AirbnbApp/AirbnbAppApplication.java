package com.projects.AirbnbApp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class AirbnbAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(AirbnbAppApplication.class, args);
	}

}
