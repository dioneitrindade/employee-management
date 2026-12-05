package com.dioneitrindade.employeemanagement.adapter.out.persistence;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.PositionJpaEntity;
import com.dioneitrindade.employeemanagement.adapter.out.persistence.repository.PositionJpaRepository;
import com.dioneitrindade.employeemanagement.application.port.out.PositionPersistencePort;
import com.dioneitrindade.employeemanagement.domain.model.Position;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PositionPersistenceAdapter implements PositionPersistencePort {

    private final PositionJpaRepository repository;

    public PositionPersistenceAdapter(PositionJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Position save(Position position) {
        return toDomain(repository.save(new PositionJpaEntity(
                position.id(), position.title(), position.level())));
    }

    @Override
    public Optional<Position> findById(Long id) {
        return repository.findById(id).map(this::toDomain);
    }

    private Position toDomain(PositionJpaEntity entity) {
        return new Position(entity.getId(), entity.getTitle(), entity.getLevel());
    }
}
