package com.dioneitrindade.employeemanagement.application.service;

import com.dioneitrindade.employeemanagement.application.port.in.CreatePositionCommand;
import com.dioneitrindade.employeemanagement.application.port.out.PositionPersistencePort;
import com.dioneitrindade.employeemanagement.domain.model.Position;
import com.dioneitrindade.employeemanagement.domain.model.PositionLevel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PositionApplicationServiceTest {
    private final PositionPersistencePort persistence = mock(PositionPersistencePort.class);
    private final PositionApplicationService service = new PositionApplicationService(persistence);

    @Test
    void createsAndReturnsPersistedPosition() {
        var expected = new Position(9L, "Architect", PositionLevel.SENIOR);
        when(persistence.save(any(Position.class))).thenReturn(expected);

        var result = service.create(new CreatePositionCommand("Architect", PositionLevel.SENIOR));

        assertEquals(expected, result);
        verify(persistence).save(new Position(null, "Architect", PositionLevel.SENIOR));
    }

    @Test
    void propagatesPersistenceFailure() {
        when(persistence.save(any(Position.class))).thenThrow(new IllegalStateException("database unavailable"));

        assertThrows(IllegalStateException.class,
                () -> service.create(new CreatePositionCommand("Architect", PositionLevel.SENIOR)));
    }
}
