package com.example.etatCivilPlus.document.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

	@GetMapping("/info")
	public String info() {
		return "document-service";
	}

}
