package com.dioneitrindade.employeemanagement.application.port.in;

import com.dioneitrindade.employeemanagement.domain.model.EmployeeStatus;

public record CreateEmployeeCommand(String name, String email, Long departmentId,
                                    Long positionId, EmployeeStatus status) {
}
