package com.pm.appointmentservice.dto;

import com.pm.appointmentservice.enums.AppointmentStatus;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class AppointmentResponseDTO {
    private UUID id;
    private UUID patientId;
    private String doctorId;
    private Instant startTime;
    private Instant endTime;
    private String reason;
    private String cancellationReason;
    private AppointmentStatus status;
    private Instant createdAt;
}