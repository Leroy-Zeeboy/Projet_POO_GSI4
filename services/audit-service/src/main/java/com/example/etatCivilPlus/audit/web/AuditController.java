package com.example.etatCivilPlus.audit.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audits")
public class AuditController {

	@GetMapping("/info")
	public String info() {
		return "audit-service";
	}

}
