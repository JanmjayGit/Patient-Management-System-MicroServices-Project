package com.pm.patientservice.repository;

import com.pm.patientservice.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

    public boolean existsByEmail(String email);

    public boolean existsByEmailAndIdNot(String email, UUID id);

    Optional<Patient> findPatientByEmail(String email);

    Optional<Patient> findPatientByNameAndEmail(String name, String email);


}
