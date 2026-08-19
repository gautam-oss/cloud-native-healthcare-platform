package com.cloudnative.healthcare.patient;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {
    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PatientEventPublisher eventPublisher;

    @InjectMocks
    private PatientService patientService;

    @Test
    void getsPatientById() {
        UUID id = UUID.randomUUID();
        Patient patient = new Patient("Ava", "Patel", LocalDate.of(1990, 1, 1), "ava@example.com", "555-0100");
        when(patientRepository.findById(id)).thenReturn(Optional.of(patient));

        assertEquals(patient, patientService.getById(id));
        verify(patientRepository).findById(id);
    }

    @Test
    void rejectsMissingPatient() {
        UUID id = UUID.randomUUID();
        when(patientRepository.findById(id)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> patientService.getById(id));

        assertEquals(404, exception.getStatusCode().value());
    }
}
