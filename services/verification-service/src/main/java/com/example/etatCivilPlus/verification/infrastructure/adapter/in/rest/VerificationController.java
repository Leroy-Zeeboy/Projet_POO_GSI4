package com.example.etatCivilPlus.verification.infrastructure.adapter.in.rest;

import com.example.etatCivilPlus.verification.application.port.in.VerificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/verifications")
public class VerificationController {
    private final VerificationService verificationService;

    public VerificationController(VerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @GetMapping("/info")
    public String info() {
        return "verification-service";
    }

    @GetMapping("/{numeroNational}")
    public Map<String, String> verifier(@PathVariable String numeroNational) {
        return verificationService.verifier(numeroNational);
    }

    @GetMapping("/qr/{payload}")
    public Map<String, String> verifierQr(@PathVariable String payload) {
        return verificationService.verifierQr(payload);
    }
}
