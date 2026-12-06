package com.example.etatCivilPlus.audit.repository;

import com.example.etatCivilPlus.audit.messaging.AuditEventDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface AuditEventRepository extends ElasticsearchRepository<AuditEventDocument, String> {
}
