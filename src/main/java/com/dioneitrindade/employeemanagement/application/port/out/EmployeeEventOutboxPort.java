package com.dioneitrindade.employeemanagement.application.port.out;

import com.dioneitrindade.employeemanagement.application.event.EmployeeDomainEvent;

import java.util.List;

public interface EmployeeEventOutboxPort {
    void append(EmployeeDomainEvent event);
    List<PendingEmployeeEvent> findPending();
    void markPublished(String eventId);
}
