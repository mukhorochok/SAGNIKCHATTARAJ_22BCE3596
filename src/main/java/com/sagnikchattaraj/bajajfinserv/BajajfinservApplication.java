package com.sagnikchattaraj.bajajfinserv;

import com.sagnikchattaraj.bajajfinserv.service.ChallengeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BajajfinservApplication {

	public static void main(String[] args) {
		SpringApplication.run(BajajfinservApplication.class, args);
	}

	@Bean
	CommandLineRunner run(ChallengeService service) {
		return args -> service.execute();
	}

}
