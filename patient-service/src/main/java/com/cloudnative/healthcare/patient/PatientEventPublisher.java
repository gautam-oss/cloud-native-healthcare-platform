package com.cloudnative.healthcare.patient;

public interface PatientEventPublisher {
    void publish(String eventType, Patient patient);
}
