package com.pm.appointmentservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CancelAppointmentRequestDTO {

    @NotBlank(message = "Cancellation reason is required")
    @Size(max = 500)
    private String cancellationReason;
}
