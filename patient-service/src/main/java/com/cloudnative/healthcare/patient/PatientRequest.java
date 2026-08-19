package com.cloudnative.healthcare.patient;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record PatientRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @PastOrPresent LocalDate dateOfBirth,
        @Email String email,
        String phone) {
}
