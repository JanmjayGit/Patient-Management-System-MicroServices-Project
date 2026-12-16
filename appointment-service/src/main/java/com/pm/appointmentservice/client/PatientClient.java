package com.pm.appointmentservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Component
public class PatientClient {

    public record PatientSummary(UUID id, String name, String email) {
    }

    private final RestClient restClient;

    public PatientClient(@Value("${patient.service.url}") String baseUrl) {
        this.restClient = RestClient.create(baseUrl);
    }

    public PatientSummary getPatient(UUID id) {
        try {
            return restClient.get()
                    .uri("/patients/{id}", id)
                    .retrieve()
                    .body(PatientSummary.class);
        } catch (HttpClientErrorException.NotFound | HttpClientErrorException.BadRequest e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found: " + id);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "patient-service is unavailable", e);
        }
    }
}