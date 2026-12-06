package com.dioneitrindade.employeemanagement.application.port.out;

import com.dioneitrindade.employeemanagement.application.model.EmployeeEventHistory;

public interface EmployeeEventHistoryPort {
    /** @return true when inserted, false when the event was already recorded. */
    boolean recordIfAbsent(EmployeeEventHistory event);
}
