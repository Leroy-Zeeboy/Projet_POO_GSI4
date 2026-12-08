package fr.logecampus.cite.infrastructure.persistance;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface SessionJpaRepository extends JpaRepository<SessionJpa, UUID> {
}
