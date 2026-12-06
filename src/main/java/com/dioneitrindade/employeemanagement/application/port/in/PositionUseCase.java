package com.dioneitrindade.employeemanagement.application.port.in;

import com.dioneitrindade.employeemanagement.domain.model.Position;

public interface PositionUseCase {
    Position create(CreatePositionCommand command);
}
