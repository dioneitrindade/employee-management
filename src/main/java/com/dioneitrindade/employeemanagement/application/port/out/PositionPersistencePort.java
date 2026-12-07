package com.dioneitrindade.employeemanagement.application.port.out;

import com.dioneitrindade.employeemanagement.domain.model.Position;

import java.util.Optional;

public interface PositionPersistencePort {
    Position save(Position position);
    Optional<Position> findById(Long id);
}
