package com.dioneitrindade.employeemanagement.adapter.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.dioneitrindade.employeemanagement.domain.model.PositionLevel;

public record CreatePositionRequest(
        @NotBlank String title,
        @NotNull PositionLevel level
) {
}
