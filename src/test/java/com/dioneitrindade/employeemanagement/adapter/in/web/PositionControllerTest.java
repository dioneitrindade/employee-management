package com.dioneitrindade.employeemanagement.adapter.in.web;

import com.dioneitrindade.employeemanagement.adapter.in.web.dto.CreatePositionRequest;
import com.dioneitrindade.employeemanagement.application.port.in.CreatePositionCommand;
import com.dioneitrindade.employeemanagement.application.port.in.PositionUseCase;
import com.dioneitrindade.employeemanagement.domain.model.Position;
import com.dioneitrindade.employeemanagement.domain.model.PositionLevel;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PositionControllerTest {
    private final PositionUseCase useCase = mock(PositionUseCase.class);
    private final PositionController controller = new PositionController(useCase);

    @Test
    void createsPositionAndReturnsCreatedResponse() {
        var position = new Position(8L, "Architect", PositionLevel.SENIOR);
        when(useCase.create(new CreatePositionCommand("Architect", PositionLevel.SENIOR))).thenReturn(position);

        var response = controller.create(new CreatePositionRequest("Architect", PositionLevel.SENIOR));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(position, response.getBody());
        assertEquals("/positions/8", response.getHeaders().getLocation().getPath());
        verify(useCase).create(new CreatePositionCommand("Architect", PositionLevel.SENIOR));
    }
}
