package com.pm.appointmentservice.kafka;

import com.pm.appointmentservice.client.PatientClient.PatientSummary;
import com.pm.appointmentservice.model.Appointment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import appointment.event.AppointmentEvent;

@Service
public class AppointmentEventProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppointmentEventProducer.class);

    private final KafkaTemplate<String, byte []> kafkaTemplate;

    public AppointmentEventProducer(KafkaTemplate<String, byte[]> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendEvent(Appointment appointment, PatientSummary patient, String eventType) {
        AppointmentEvent event = AppointmentEvent.newBuilder()
                .setAppointmentId(appointment.getId().toString())
                .setPatientId(appointment.getPatientId().toString())
                .setName(patient.name())
                .setEmail(patient.email())
                .setDoctorId(appointment.getDoctorId())
                .setStartTime(appointment.getStartTime().toString())
                .setEndTime(appointment.getEndTime().toString())
                .setReason(appointment.getReason())
                .setEventType(eventType)
                .build();

        try {
            kafkaTemplate.send("appointment", appointment.getId().toString(), event.toByteArray());
        } catch (Exception e) {
            LOGGER.error("Error sending {} for appointment {}", eventType, appointment.getId(), e);
        }
    }
}
