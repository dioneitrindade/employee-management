package com.dioneitrindade.employeemanagement.adapter.in.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.dioneitrindade.employeemanagement.domain.model.EmployeeStatus;

public record CreateEmployeeRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotNull Long departmentId,
        @NotNull Long positionId,
        @NotNull EmployeeStatus status
) {
}
