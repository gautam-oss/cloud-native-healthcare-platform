package com.cloudnative.healthcare.appointment;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final AppointmentEventPublisher eventPublisher;

    public AppointmentService(AppointmentRepository appointmentRepository, AppointmentEventPublisher eventPublisher) {
        this.appointmentRepository = appointmentRepository;
        this.eventPublisher = eventPublisher;
    }

    public List<Appointment> getAll() {
        return appointmentRepository.findAll();
    }

    public List<Appointment> getByPatient(UUID patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    @Cacheable(cacheNames = "appointments", key = "#id")
    public Appointment getById(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
    }

    public Appointment create(AppointmentRequest request) {
        ensureNoOverlap(request, null);
        Appointment appointment = appointmentRepository.save(new Appointment(
                request.patientId(), request.startTime(), request.endTime(), request.status()));
        eventPublisher.publish("APPOINTMENT_CREATED", appointment);
        return appointment;
    }

    @CachePut(cacheNames = "appointments", key = "#id")
    public Appointment update(UUID id, AppointmentRequest request) {
        Appointment appointment = getById(id);
        ensureNoOverlap(request, id);
        appointment.update(request.patientId(), request.startTime(), request.endTime(), request.status());
        Appointment savedAppointment = appointmentRepository.save(appointment);
        eventPublisher.publish("APPOINTMENT_UPDATED", savedAppointment);
        return savedAppointment;
    }

    @CacheEvict(cacheNames = "appointments", key = "#id")
    public void delete(UUID id) {
        if (!appointmentRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found");
        }
        Appointment appointment = getById(id);
        appointmentRepository.deleteById(id);
        eventPublisher.publish("APPOINTMENT_DELETED", appointment);
    }

    private void ensureNoOverlap(AppointmentRequest request, UUID existingId) {
        boolean overlaps = existingId == null
                ? appointmentRepository.existsByPatientIdAndStartTimeLessThanAndEndTimeGreaterThan(
                request.patientId(), request.endTime(), request.startTime())
                : appointmentRepository.existsByPatientIdAndIdNotAndStartTimeLessThanAndEndTimeGreaterThan(
                request.patientId(), existingId, request.endTime(), request.startTime());
        if (overlaps) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Patient already has an overlapping appointment");
        }
    }
}
