package com.example.etatCivilPlus.audit.infrastructure.adapter.out.elasticsearch;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface AuditEventRepository extends ElasticsearchRepository<AuditEventDocument, String> {}
