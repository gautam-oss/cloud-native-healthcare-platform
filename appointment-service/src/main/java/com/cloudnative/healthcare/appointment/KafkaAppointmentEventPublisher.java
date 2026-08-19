package com.cloudnative.healthcare.appointment;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class KafkaAppointmentEventPublisher implements AppointmentEventPublisher {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaAppointmentEventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publish(String eventType, Appointment appointment) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("eventType", eventType);
        event.put("appointmentId", appointment.getId());
        event.put("patientId", appointment.getPatientId());
        event.put("startTime", appointment.getStartTime());
        event.put("endTime", appointment.getEndTime());
        event.put("status", appointment.getStatus());
        try {
            kafkaTemplate.send("appointment-events", appointment.getId().toString(),
                    objectMapper.writeValueAsString(event));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Could not serialize appointment event", exception);
        }
    }
}
