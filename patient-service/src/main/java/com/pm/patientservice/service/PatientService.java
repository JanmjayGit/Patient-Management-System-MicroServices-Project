package com.pm.patientservice.service;

import com.pm.patientservice.dto.PatientRequestDTO;
import com.pm.patientservice.dto.PatientResponseDTO;
import com.pm.patientservice.exception.EmailAlreadyExistsException;
import com.pm.patientservice.exception.PatientNotFoundException;
import com.pm.patientservice.grpc.BillingServiceGrpcClient;
import com.pm.patientservice.kafka.KafkaProducer;
import com.pm.patientservice.mapper.PatientMapper;
import com.pm.patientservice.model.Patient;
import com.pm.patientservice.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.pm.patientservice.mapper.PatientMapper.toDTO;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final KafkaProducer kafkaProducer;


    public List<PatientResponseDTO> getPatients(){
        List<Patient> patients = patientRepository.findAll();

        List<PatientResponseDTO> patientResponseDTOs = patients.stream()
                .map(PatientMapper::toDTO)
                .toList();

        return patientResponseDTOs;
    }

    // added later
    public PatientResponseDTO getPatientById(UUID id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException("Patient not found ID: " + id));
        return toDTO(patient);
    }

    public PatientResponseDTO createPatients(PatientRequestDTO patientRequestDTO){

        if(patientRepository.existsByEmail(patientRequestDTO.getEmail())){
            throw new EmailAlreadyExistsException("A patient with this email" + " already exists" + patientRequestDTO.getEmail());
        }
        // create a patient
        Patient newPatient = patientRepository.save(PatientMapper.toModel(patientRequestDTO));

        // billing account create for patient
        billingServiceGrpcClient.createBillingAccount(newPatient.getId().toString(), newPatient.getName(), newPatient.getEmail());

        // send kafka event to patient
        kafkaProducer.sendEvent(newPatient);

        return toDTO(newPatient);
    }


    public PatientResponseDTO updatePatient(UUID id, PatientRequestDTO patientRequestDTO){

         Patient patient = patientRepository.findById(id)
                 .orElseThrow(() -> new PatientNotFoundException("Patient not found ID: " + id));

         if(patientRepository.existsByEmailAndIdNot(patientRequestDTO.getEmail(), id)){
             throw new EmailAlreadyExistsException("A patient with this email" + " already exists" + patientRequestDTO.getEmail());
         }

         patient.setName(patientRequestDTO.getName());
         patient.setAddress(patientRequestDTO.getAddress());
         patient.setEmail(patientRequestDTO.getEmail());
         patient.setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));

         Patient updatedPatient = patientRepository.save(patient);
         return toDTO(updatedPatient);
    }

    public void deletePatient(UUID id){
        patientRepository.deleteById(id);
    }


    public PatientResponseDTO getPatientByEmail(String email) {
        Patient patient = patientRepository.findPatientByEmail(email)
                .orElseThrow(() -> new PatientNotFoundException("Patient not found with email: " + email));

        return PatientMapper.toDTO(patient);
    }

    public PatientResponseDTO getPatientByNameAndEmail(String name, String email) {

        Patient patient = patientRepository.findPatientByNameAndEmail(name,email)
                .orElseThrow(() -> new PatientNotFoundException("Patient not found with name " + name + " and email " + email));
        return PatientMapper.toDTO(patient);
    }
}
