package com.example.etatCivilPlus.verification.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/verifications")
public class VerificationController {

	private final Map<String, String> actes = new ConcurrentHashMap<>();
	private final StringRedisTemplate redis;

	public VerificationController(StringRedisTemplate redis) {
		this.redis = redis;
	}

	@GetMapping("/info")
	public String info() {
		return "verification-service";
	}

	@GetMapping("/{numeroNational}")
	public Map<String, String> verifier(@PathVariable String numeroNational) {
		String statut = redis.opsForValue().get("acte:verification:" + numeroNational);
		if (statut == null) {
			statut = actes.getOrDefault(numeroNational, "INCONNU");
		}
		if ("REVOQUE".equals(statut)) {
			return Map.of("resultat", "REVOQUE");
		}
		if ("ACTIF".equals(statut)) {
			return Map.of("resultat", "AUTHENTIQUE");
		}
		return Map.of("resultat", "INCONNU");
	}

	@GetMapping("/qr/{payload}")
	public Map<String, String> verifierQr(@PathVariable String payload) {
		String numero = payload.substring(payload.lastIndexOf('/') + 1);
		return verifier(numero);
	}

	public void projeter(String numeroNational, String statut) {
		actes.put(numeroNational, statut);
		redis.opsForValue().set("acte:verification:" + numeroNational, statut);
	}

}
