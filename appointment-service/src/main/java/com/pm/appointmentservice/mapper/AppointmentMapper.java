package com.pm.appointmentservice.mapper;

import com.pm.appointmentservice.dto.AppointmentRequestDTO;
import com.pm.appointmentservice.dto.AppointmentResponseDTO;
import com.pm.appointmentservice.model.Appointment;

public class AppointmentMapper {

    public static AppointmentResponseDTO toDTO(Appointment a) {
        AppointmentResponseDTO dto = new AppointmentResponseDTO();
        dto.setId(a.getId());
        dto.setPatientId(a.getPatientId());
        dto.setDoctorId(a.getDoctorId());
        dto.setStartTime(a.getStartTime());
        dto.setEndTime(a.getEndTime());
        dto.setReason(a.getReason());
        dto.setCancellationReason(a.getCancellationReason());
        dto.setStatus(a.getStatus());
        dto.setCreatedAt(a.getCreatedAt());
        return dto;
    }

    public static Appointment toModel(AppointmentRequestDTO request) {
        Appointment appointment = new Appointment();
        updateModel(appointment, request);
        return appointment;
    }

    public static void updateModel(Appointment a, AppointmentRequestDTO request) {
        a.setPatientId(request.getPatientId());
        a.setDoctorId(request.getDoctorId());
        a.setStartTime(request.getStartTime());
        a.setEndTime(request.getEndTime());
        a.setReason(request.getReason());
    }
}