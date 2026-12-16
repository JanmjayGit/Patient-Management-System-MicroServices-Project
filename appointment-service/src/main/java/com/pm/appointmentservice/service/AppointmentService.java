package com.pm.appointmentservice.service;

import com.pm.appointmentservice.client.PatientClient;
import com.pm.appointmentservice.client.PatientClient.PatientSummary;
import com.pm.appointmentservice.dto.AppointmentRequestDTO;
import com.pm.appointmentservice.dto.AppointmentResponseDTO;
import com.pm.appointmentservice.enums.AppointmentStatus;
import com.pm.appointmentservice.exception.AppointmentAlreadyExistsException;
import com.pm.appointmentservice.exception.AppointmentNotFoundException;
import com.pm.appointmentservice.kafka.AppointmentEventProducer;
import com.pm.appointmentservice.mapper.AppointmentMapper;
import com.pm.appointmentservice.model.Appointment;
import com.pm.appointmentservice.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private static final List<AppointmentStatus> ACTIVE =
            List.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED);
    private static final UUID NO_ID = new UUID(0, 0);

    private final AppointmentRepository appointmentRepository;
    private final PatientClient patientClient;
    private final AppointmentEventProducer eventProducer;

    public List<AppointmentResponseDTO> getAppointments(UUID patientId) {
        List<Appointment> appointments = patientId == null
                ? appointmentRepository.findAll()
                : appointmentRepository.findByPatientId(patientId);
        return appointments.stream().map(AppointmentMapper::toDTO).toList();
    }

    public AppointmentResponseDTO getAppointment(UUID id) {
        return AppointmentMapper.toDTO(find(id));
    }

    public AppointmentResponseDTO createAppointment(AppointmentRequestDTO request) {
        PatientSummary patient = patientClient.getPatient(request.getPatientId());
        checkSlot(request, NO_ID);
        Appointment saved = appointmentRepository.save(AppointmentMapper.toModel(request));
        eventProducer.sendEvent(saved, patient, "APPOINTMENT_CREATED");
        return AppointmentMapper.toDTO(saved);
    }

    public AppointmentResponseDTO updateAppointment(UUID id, AppointmentRequestDTO request) {
        Appointment appointment = find(id);
        requireActive(appointment);
        PatientSummary patient = patientClient.getPatient(request.getPatientId());
        checkSlot(request, id);
        AppointmentMapper.updateModel(appointment, request);
        Appointment saved = appointmentRepository.save(appointment);
        eventProducer.sendEvent(saved, patient, "APPOINTMENT_UPDATED");
        return AppointmentMapper.toDTO(saved);
    }

    public AppointmentResponseDTO cancelAppointment(UUID id, String reason) {
        Appointment appointment = find(id);
        requireActive(appointment);
        PatientSummary patient = patientClient.getPatient(appointment.getPatientId());
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancellationReason(reason);
        Appointment saved = appointmentRepository.save(appointment);
        eventProducer.sendEvent(saved, patient, "APPOINTMENT_CANCELLED");
        return AppointmentMapper.toDTO(saved);
    }

    public void deleteAppointment(UUID id) {
        appointmentRepository.delete(find(id));
    }

    private Appointment find(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException("Appointment not found: " + id));
    }

    private void requireActive(Appointment appointment) {
        if (!ACTIVE.contains(appointment.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Appointment is already " + appointment.getStatus());
        }
    }

    private void checkSlot(AppointmentRequestDTO request, UUID excludeId) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End time must be after start time");
        }
        if (appointmentRepository.hasOverlap(request.getDoctorId(), request.getPatientId(),
                request.getStartTime(), request.getEndTime(), ACTIVE, excludeId)) {
            throw new AppointmentAlreadyExistsException("Doctor or patient is already booked for this time");
        }
    }
}
