package com.dioneitrindade.employeemanagement.application.port.in;

import com.dioneitrindade.employeemanagement.domain.model.PositionLevel;

public record CreatePositionCommand(String title, PositionLevel level) {
}
