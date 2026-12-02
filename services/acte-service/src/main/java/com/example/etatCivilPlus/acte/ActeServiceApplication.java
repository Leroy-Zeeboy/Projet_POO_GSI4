package com.example.etatCivilPlus.acte;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class ActeServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ActeServiceApplication.class, args);
	}

}
