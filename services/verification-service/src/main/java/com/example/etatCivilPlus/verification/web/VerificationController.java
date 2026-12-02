package com.example.etatCivilPlus.verification.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/verifications")
public class VerificationController {

	@GetMapping("/info")
	public String info() {
		return "verification-service";
	}

}
