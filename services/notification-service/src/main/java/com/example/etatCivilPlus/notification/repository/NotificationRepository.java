package com.example.etatCivilPlus.notification.repository;

import com.example.etatCivilPlus.notification.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByStatut(String statut);
    List<Notification> findByDestinataire(String destinataire);
    boolean existsBySujet(String sujet);
}