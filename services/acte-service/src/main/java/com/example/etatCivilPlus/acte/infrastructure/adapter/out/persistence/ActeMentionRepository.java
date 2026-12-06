package com.example.etatCivilPlus.acte.infrastructure.adapter.out.persistence;

import com.example.etatCivilPlus.acte.domain.model.ActeMention;
import com.example.etatCivilPlus.acte.application.port.out.ActeMentionStore;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActeMentionRepository extends JpaRepository<ActeMention, Long>, ActeMentionStore {}
