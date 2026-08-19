package com.cloudnative.healthcare.appointment;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {
    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private AppointmentEventPublisher eventPublisher;

    @InjectMocks
    private AppointmentService appointmentService;

    @Test
    void rejectsOverlappingAppointment() {
        UUID patientId = UUID.randomUUID();
        AppointmentRequest request = request(patientId);
        when(appointmentRepository.existsByPatientIdAndStartTimeLessThanAndEndTimeGreaterThan(
                patientId, request.endTime(), request.startTime())).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> appointmentService.create(request));

        assertEquals(409, exception.getStatusCode().value());
    }

        @Test
        void allowsUpdatingWhenNoOtherAppointmentOverlaps() {
        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        Appointment appointment = new Appointment(patientId, LocalDateTime.of(2026, 8, 20, 10, 0),
            LocalDateTime.of(2026, 8, 20, 11, 0), AppointmentStatus.SCHEDULED);
        when(appointmentRepository.findById(id)).thenReturn(java.util.Optional.of(appointment));
        when(appointmentRepository.existsByPatientIdAndIdNotAndStartTimeLessThanAndEndTimeGreaterThan(
            patientId, id, LocalDateTime.of(2026, 8, 20, 12, 0), LocalDateTime.of(2026, 8, 20, 11, 0)))
            .thenReturn(false);
        AppointmentRequest request = new AppointmentRequest(patientId,
            LocalDateTime.of(2026, 8, 20, 11, 0), LocalDateTime.of(2026, 8, 20, 12, 0),
            AppointmentStatus.SCHEDULED);

        appointmentService.update(id, request);

        verify(appointmentRepository).save(appointment);
        }

    private AppointmentRequest request(UUID patientId) {
        return new AppointmentRequest(patientId,
                LocalDateTime.of(2026, 8, 20, 10, 0),
                LocalDateTime.of(2026, 8, 20, 11, 0),
                AppointmentStatus.SCHEDULED);
    }
}
