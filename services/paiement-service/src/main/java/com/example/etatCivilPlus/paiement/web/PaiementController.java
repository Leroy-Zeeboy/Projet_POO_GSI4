package com.example.etatCivilPlus.paiement.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/paiements")
public class PaiementController {

	@GetMapping("/info")
	public String info() {
		return "paiement-service";
	}

}
