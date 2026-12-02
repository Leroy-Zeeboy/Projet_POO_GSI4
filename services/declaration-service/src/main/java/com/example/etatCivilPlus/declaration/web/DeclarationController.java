package com.example.etatCivilPlus.declaration.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/declarations")
public class DeclarationController {

	@GetMapping("/info")
	public String info() {
		return "declaration-service";
	}

}
