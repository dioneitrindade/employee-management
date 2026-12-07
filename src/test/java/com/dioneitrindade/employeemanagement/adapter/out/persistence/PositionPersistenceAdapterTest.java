package com.dioneitrindade.employeemanagement.adapter.out.persistence;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.PositionJpaEntity;
import com.dioneitrindade.employeemanagement.adapter.out.persistence.repository.PositionJpaRepository;
import com.dioneitrindade.employeemanagement.domain.model.Position;
import com.dioneitrindade.employeemanagement.domain.model.PositionLevel;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PositionPersistenceAdapterTest {
    private final PositionJpaRepository repository = mock(PositionJpaRepository.class);
    private final PositionPersistenceAdapter adapter = new PositionPersistenceAdapter(repository);

    @Test
    void savesPositionAndMapsSavedEntityToDomain() {
        when(repository.save(any(PositionJpaEntity.class)))
                .thenReturn(new PositionJpaEntity(6L, "Architect", PositionLevel.SENIOR));

        var result = adapter.save(new Position(null, "Architect", PositionLevel.SENIOR));

        assertEquals(new Position(6L, "Architect", PositionLevel.SENIOR), result);
        verify(repository).save(any(PositionJpaEntity.class));
    }

    @Test
    void returnsMappedPositionWhenFound() {
        when(repository.findById(6L)).thenReturn(Optional.of(
                new PositionJpaEntity(6L, "Architect", PositionLevel.SENIOR)));

        assertEquals(Optional.of(new Position(6L, "Architect", PositionLevel.SENIOR)), adapter.findById(6L));
    }

    @Test
    void returnsEmptyWhenPositionIsMissing() {
        when(repository.findById(6L)).thenReturn(Optional.empty());

        assertTrue(adapter.findById(6L).isEmpty());
    }
}
