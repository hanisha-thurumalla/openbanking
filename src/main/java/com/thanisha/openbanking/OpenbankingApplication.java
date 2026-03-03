package com.thanisha.openbanking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OpenbankingApplication {

	public static void main(String[] args) {
		SpringApplication.run(OpenbankingApplication.class, args);
	}

}
