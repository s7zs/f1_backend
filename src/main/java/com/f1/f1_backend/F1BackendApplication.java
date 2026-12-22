package com.f1.f1_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching
@EnableScheduling
public class F1BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(F1BackendApplication.class, args);
	}

}
