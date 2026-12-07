package com.dioneitrindade.employeemanagement.application.service;

import com.dioneitrindade.employeemanagement.application.port.in.CreatePositionCommand;
import com.dioneitrindade.employeemanagement.application.port.in.PositionUseCase;
import com.dioneitrindade.employeemanagement.application.port.out.PositionPersistencePort;
import com.dioneitrindade.employeemanagement.domain.model.Position;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PositionApplicationService implements PositionUseCase {

    private static final Logger log = LoggerFactory.getLogger(PositionApplicationService.class);
    private final PositionPersistencePort persistence;

    public PositionApplicationService(PositionPersistencePort persistence) {
        this.persistence = persistence;
    }

    @Override
    public Position create(CreatePositionCommand command) {
        var position = new Position(null, command.title(), command.level());
        var saved = persistence.save(position);
        log.info("position.create.succeeded positionId={}", saved.id());
        return saved;
    }
}
