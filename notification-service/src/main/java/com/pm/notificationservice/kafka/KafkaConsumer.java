package com.pm.notificationservice.kafka;

import com.google.protobuf.InvalidProtocolBufferException;
import com.pm.notificationservice.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import patients.events.PatientEvent;


@Service
public class KafkaConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaConsumer.class);

    private final NotificationService notificationService;
    public KafkaConsumer(NotificationService notificationService){
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "patient", groupId = "notification-service")
    public void consumeEvent(byte [] event){

        try {
            PatientEvent patientEvent = PatientEvent.parseFrom(event);
            // perform business logic related to notification-service
            LOGGER.info("Received patient events: [PatientId={},  PatientName={}, PatientEmail={} ]",
                    patientEvent.getPatientId(),
                    patientEvent.getName(),
                    patientEvent.getEmail());

            notificationService.handle(patientEvent);
        } catch (InvalidProtocolBufferException e) {
            LOGGER.error("error serializing the event: {}", e.getMessage());
        }
    }
}
