package com.cloudnative.healthcare.appointment;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentRequest(
        @NotNull UUID patientId,
        @NotNull LocalDateTime startTime,
        @NotNull LocalDateTime endTime,
        @NotNull AppointmentStatus status) {
    @AssertTrue(message = "endTime must be after startTime")
    public boolean hasValidTimeRange() {
        return startTime != null && endTime != null && endTime.isAfter(startTime);
    }
}
