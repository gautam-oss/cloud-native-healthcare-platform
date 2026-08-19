package com.cloudnative.healthcare.appointment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PatientEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(PatientEventConsumer.class);

    @KafkaListener(topics = "patient-events", groupId = "appointment-service")
    public void onPatientEvent(String event) {
        log.info("Received patient event: {}", event);
    }
}
