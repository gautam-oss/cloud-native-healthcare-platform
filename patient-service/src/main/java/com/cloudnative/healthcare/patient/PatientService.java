package com.cloudnative.healthcare.patient;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class PatientService {
    private final PatientRepository patientRepository;
    private final PatientEventPublisher eventPublisher;

    public PatientService(PatientRepository patientRepository, PatientEventPublisher eventPublisher) {
        this.patientRepository = patientRepository;
        this.eventPublisher = eventPublisher;
    }

    @Cacheable(cacheNames = "patients", key = "#id")
    public Patient getById(UUID id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
    }

    public List<Patient> getAll() {
        return patientRepository.findAll();
    }

    public Patient create(PatientRequest request) {
        Patient patient = patientRepository.save(new Patient(
                request.firstName(), request.lastName(), request.dateOfBirth(), request.email(), request.phone()));
        eventPublisher.publish("PATIENT_CREATED", patient);
        return patient;
    }

    @CachePut(cacheNames = "patients", key = "#id")
    public Patient update(UUID id, PatientRequest request) {
        Patient patient = getById(id);
        patient.update(request.firstName(), request.lastName(), request.dateOfBirth(), request.email(), request.phone());
        Patient savedPatient = patientRepository.save(patient);
        eventPublisher.publish("PATIENT_UPDATED", savedPatient);
        return savedPatient;
    }

    @CacheEvict(cacheNames = "patients", key = "#id")
    public void delete(UUID id) {
        if (!patientRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");
        }
        Patient patient = getById(id);
        patientRepository.deleteById(id);
        eventPublisher.publish("PATIENT_DELETED", patient);
    }
}
