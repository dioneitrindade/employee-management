package com.dioneitrindade.employeemanagement.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateDepartmentRequest(
        @NotBlank String name,
        @NotBlank String costCenterCode
) {
}
