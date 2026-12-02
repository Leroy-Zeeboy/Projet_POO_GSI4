package com.example.etatCivilPlus;

import org.springframework.boot.SpringApplication;

public class TestEtatCivilPlusApplication {

	public static void main(String[] args) {
		SpringApplication.from(EtatCivilPlusApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
