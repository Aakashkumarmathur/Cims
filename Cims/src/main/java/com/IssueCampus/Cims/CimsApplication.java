package com.IssueCampus.Cims;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CimsApplication {

	public static void main(String[] args) {
		SpringApplication.run(CimsApplication.class, args);
	}

}
