package com.example.etatCivilPlus.audit.infrastructure.adapter.in.rest;

import com.example.etatCivilPlus.audit.application.port.in.AuditService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/audits")
public class AuditController {
    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/info")
    public String info() {
        return "audit-service";
    }

    @PostMapping("/evenements")
    public Map<String, Object> enregistrer(@RequestBody Map<String, Object> evenement) {
        return auditService.enregistrer(evenement);
    }

    @GetMapping
    public List<Map<String, Object>> rechercher(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String typeActe,
            @RequestParam(required = false) String periode) {
        return auditService.rechercher(region, typeActe, periode);
    }

    @GetMapping("/statistiques")
    public Map<String, Object> statistiques() {
        return auditService.statistiques();
    }
}
