package com.pm.appointmentservice.repository;

import com.pm.appointmentservice.enums.AppointmentStatus;
import com.pm.appointmentservice.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByPatientId(UUID patientId);

    @Query("""
            select count(a) > 0 from Appointment a
            where (a.doctorId = :doctorId or a.patientId = :patientId)
              and a.status in :statuses
              and a.startTime < :end and a.endTime > :start
              and a.id <> :excludeId
            """)
    boolean hasOverlap(@Param("doctorId") String doctorId,
                       @Param("patientId") UUID patientId,
                       @Param("start") Instant start,
                       @Param("end") Instant end,
                       @Param("statuses") List<AppointmentStatus> statuses,
                       @Param("excludeId") UUID excludeId);
}