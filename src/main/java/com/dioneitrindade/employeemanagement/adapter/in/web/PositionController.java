package com.dioneitrindade.employeemanagement.adapter.in.web;

import com.dioneitrindade.employeemanagement.adapter.in.web.dto.CreatePositionRequest;
import com.dioneitrindade.employeemanagement.application.port.in.CreatePositionCommand;
import com.dioneitrindade.employeemanagement.application.port.in.PositionUseCase;
import com.dioneitrindade.employeemanagement.domain.model.Position;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/positions")
public class PositionController {

    private final PositionUseCase useCase;

    public PositionController(PositionUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public ResponseEntity<Position> create(@Valid @RequestBody CreatePositionRequest request) {
        var position = useCase.create(new CreatePositionCommand(request.title(), request.level()));
        return ResponseEntity.created(URI.create("/positions/" + position.id())).body(position);
    }
}
