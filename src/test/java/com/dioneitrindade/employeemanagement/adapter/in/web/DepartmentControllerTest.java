package com.dioneitrindade.employeemanagement.adapter.in.web;

import com.dioneitrindade.employeemanagement.adapter.in.web.dto.CreateDepartmentRequest;
import com.dioneitrindade.employeemanagement.application.port.in.CreateDepartmentCommand;
import com.dioneitrindade.employeemanagement.application.port.in.DepartmentUseCase;
import com.dioneitrindade.employeemanagement.domain.model.Department;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DepartmentControllerTest {
    private final DepartmentUseCase useCase = mock(DepartmentUseCase.class);
    private final DepartmentController controller = new DepartmentController(useCase);

    @Test
    void createsDepartmentAndReturnsCreatedResponse() {
        var department = new Department(12L, "Engineering", "CC-12");
        when(useCase.create(new CreateDepartmentCommand("Engineering", "CC-12"))).thenReturn(department);

        var response = controller.create(new CreateDepartmentRequest("Engineering", "CC-12"));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(department, response.getBody());
        assertEquals("/departments/12", response.getHeaders().getLocation().getPath());
        verify(useCase).create(new CreateDepartmentCommand("Engineering", "CC-12"));
    }
}
