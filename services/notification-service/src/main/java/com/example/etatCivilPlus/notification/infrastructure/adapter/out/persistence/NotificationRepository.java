package com.example.etatCivilPlus.notification.infrastructure.adapter.out.persistence;

import com.example.etatCivilPlus.notification.domain.model.Notification;
import com.example.etatCivilPlus.notification.application.port.out.NotificationStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long>, NotificationStore {
    List<Notification> findByStatut(String statut);
    List<Notification> findByDestinataire(String destinataire);
    boolean existsBySujet(String sujet);
}