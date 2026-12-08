package com.pm.notificationservice.service;

import com.pm.notificationservice.email.EmailSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import patients.events.PatientEvent;

@Service
public class NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationService.class);

    private final EmailSender emailSender;

    public NotificationService(EmailSender emailSender){
        this.emailSender=emailSender;
    }

    public void handle(PatientEvent event){
        if(event.getEmail().isBlank()){
            LOGGER.warn("Skipping Notification, no email for patient {}", event.getPatientId());
            return;
        }

        switch (event.getEventType()){
            case "PATIENT CREATED" -> sendWelcome(event);
            case "PATIENT UPDATED" -> sendUpdateNotice(event);
            default -> LOGGER.info("No notification rule for event type {}", event.getEventType());
        }
    }

    private void sendWelcome(PatientEvent event){
        String body = "Hello" + event.getName() + ", \n\n your patient record has been created. "
                + "Your patient ID is " + event.getPatientId() + ".";

        emailSender.send(event.getEmail(), "welcome to our clinic", body);
    }

    private void sendUpdateNotice(PatientEvent e) {
        emailSender.send(e.getEmail(), "Your details were updated",
                "Hello " + e.getName() + ", your patient details were recently updated. "
                        + "If this wasn't you, please contact us.");
    }
}
