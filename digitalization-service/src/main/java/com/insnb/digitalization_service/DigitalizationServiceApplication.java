package com.insnb.digitalization_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
public class DigitalizationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(DigitalizationServiceApplication.class, args);
	}

}
