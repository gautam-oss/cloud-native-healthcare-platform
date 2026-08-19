package com.cloudnative.healthcare.appointment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    List<Appointment> findByPatientId(UUID patientId);

    boolean existsByPatientIdAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID patientId, LocalDateTime endTime, LocalDateTime startTime);

        boolean existsByPatientIdAndIdNotAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID patientId, UUID id, LocalDateTime endTime, LocalDateTime startTime);
}
