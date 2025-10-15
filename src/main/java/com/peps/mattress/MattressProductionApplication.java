package com.peps.mattress;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MattressProductionApplication {

	public static void main(String[] args) {
		SpringApplication.run(MattressProductionApplication.class, args);
	}

}
