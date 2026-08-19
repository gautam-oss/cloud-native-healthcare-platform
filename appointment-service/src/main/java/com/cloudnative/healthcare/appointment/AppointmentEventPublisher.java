package com.cloudnative.healthcare.appointment;

public interface AppointmentEventPublisher {
    void publish(String eventType, Appointment appointment);
}
