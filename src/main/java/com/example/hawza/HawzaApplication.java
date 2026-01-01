package com.example.hawza;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.util.TimeZone;

@SpringBootApplication
@ComponentScan(basePackages = {"com.example.hawza"})
@EnableJpaRepositories
public class HawzaApplication {

	public static void main(String[] args) {
		SpringApplication.run(HawzaApplication.class, args);
	}
	@PostConstruct
	public void init() {
		// Set default time zone to Beirut
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Beirut"));
	}
}


