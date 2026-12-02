package com.example.etatCivilPlus.citoyen.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/citoyens")
public class CitoyenController {

	@GetMapping("/info")
	public String info() {
		return "citoyen-service";
	}

}
