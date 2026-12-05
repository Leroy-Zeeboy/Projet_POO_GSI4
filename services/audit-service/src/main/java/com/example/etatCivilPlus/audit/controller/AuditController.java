package com.example.etatCivilPlus.audit.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/api/audits")
public class AuditController {

	private final List<Map<String, Object>> entries = new CopyOnWriteArrayList<>();

	@GetMapping("/info")
	public String info() {
		return "audit-service";
	}

	@PostMapping("/evenements")
	public Map<String, Object> enregistrer(@RequestBody Map<String, Object> evenement) {
		Map<String, Object> entry = new java.util.LinkedHashMap<>(evenement);
		entry.putIfAbsent("date", LocalDateTime.now().toString());
		entry.putIfAbsent("action", "CREATION");
		entries.add(entry);
		return entry;
	}

	@GetMapping
	public List<Map<String, Object>> rechercher(
			@RequestParam(required = false) String region,
			@RequestParam(required = false) String typeActe,
			@RequestParam(required = false) String periode) {
		return entries.stream().filter(e -> region == null || region.equals(e.get("region")))
				.filter(e -> typeActe == null || typeActe.equals(e.get("typeActe")))
				.filter(e -> periode == null || String.valueOf(e.get("date")).startsWith(periode))
				.toList();
	}

	@GetMapping("/statistiques")
	public Map<String, Object> statistiques() {
		long creations = entries.stream().filter(e -> "CREATION".equals(e.get("action"))).count();
		long signatures = entries.stream().filter(e -> "SIGNATURE".equals(e.get("action"))).count();
		long revocations = entries.stream().filter(e -> "REVOCATION".equals(e.get("action"))).count();
		return Map.of("evenements", entries.size(), "creations", creations,
				"signatures", signatures, "revocations", revocations);
	}

}
