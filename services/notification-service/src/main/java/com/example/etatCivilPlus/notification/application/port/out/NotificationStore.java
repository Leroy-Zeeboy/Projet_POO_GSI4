package com.example.etatCivilPlus.notification.application.port.out;

import com.example.etatCivilPlus.notification.domain.model.Notification;

import java.util.List;
import java.util.Optional;

public interface NotificationStore {
    List<Notification> findAll();
    Optional<Notification> findById(Long id);
    List<Notification> findByDestinataire(String destinataire);
    boolean existsById(Long id);
    Notification save(Notification notification);
    void deleteById(Long id);
}
