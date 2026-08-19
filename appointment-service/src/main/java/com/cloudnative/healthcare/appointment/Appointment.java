package com.cloudnative.healthcare.appointment;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public class Appointment {
    @Id
    @GeneratedValue
    private UUID id;

    @NotNull
    private UUID patientId;

    @NotNull
    private LocalDateTime startTime;

    @NotNull
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status;

    protected Appointment() {
    }

    public Appointment(UUID patientId, LocalDateTime startTime, LocalDateTime endTime, AppointmentStatus status) {
        this.patientId = patientId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public UUID getPatientId() {
        return patientId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void update(UUID patientId, LocalDateTime startTime, LocalDateTime endTime, AppointmentStatus status) {
        this.patientId = patientId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }
}
