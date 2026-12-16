package com.pm.appointmentservice.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class AppointmentRequestDTO {

    @NotNull(message = "Patient ID is required")
    private UUID patientId;

    @NotBlank(message = "Doctor ID is required")
    private String doctorId;

    @NotNull(message = "Start time is required")
    @Future
    private Instant startTime;

    @NotNull(message = "End time is required")
    @Future
    private Instant endTime;

    @NotBlank(message = "Reason is required")
    @Size(max = 500)
    private String reason;
}