package com.dioneitrindade.employeemanagement.domain.model;

public record Position(
        Long id,
        String title,
        PositionLevel level
) {
}
