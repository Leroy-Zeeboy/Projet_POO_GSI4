package com.example.etatCivilPlus.notification.application.port.in;

import com.example.etatCivilPlus.notification.dto.NotificationDTO;
import com.example.etatCivilPlus.notification.dto.NotificationRequest;

import java.util.List;

public interface NotificationService {
    List<NotificationDTO> findAll();
    NotificationDTO findById(Long id);
    List<NotificationDTO> findByDestinataire(String destinataire);
    NotificationDTO create(NotificationRequest request);
    NotificationDTO update(Long id, NotificationRequest request);
    void delete(Long id);
    NotificationDTO envoyer(Long id);
    NotificationDTO marquerEchec(Long id, String message);
}
