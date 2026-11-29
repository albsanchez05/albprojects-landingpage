package com.teacherlandingpage.language_tutor_website;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LanguageTutorWebsiteApplication {

	public static void main(String[] args) {
		SpringApplication.run(LanguageTutorWebsiteApplication.class, args);
	}

}
