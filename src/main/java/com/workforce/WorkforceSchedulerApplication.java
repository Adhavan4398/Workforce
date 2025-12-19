package com.workforce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WorkforceSchedulerApplication {

	public static void main(String[] args) {
		SpringApplication.run(WorkforceSchedulerApplication.class, args);
	}

}
