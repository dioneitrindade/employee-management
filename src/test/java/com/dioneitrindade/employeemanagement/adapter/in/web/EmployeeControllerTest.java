package com.dioneitrindade.employeemanagement.adapter.in.web;

import com.dioneitrindade.employeemanagement.adapter.in.web.dto.CreateEmployeeRequest;
import com.dioneitrindade.employeemanagement.application.port.in.CreateEmployeeCommand;
import com.dioneitrindade.employeemanagement.application.port.in.EmployeeUseCase;
import com.dioneitrindade.employeemanagement.domain.model.Employee;
import com.dioneitrindade.employeemanagement.domain.model.EmployeeStatus;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmployeeControllerTest {
    private final EmployeeUseCase useCase = mock(EmployeeUseCase.class);
    private final EmployeeController controller = new EmployeeController(useCase);

    @Test
    void returnsAllEmployees() {
        var employees = List.of(employee(3L));
        when(useCase.findAll()).thenReturn(employees);

        assertEquals(employees, controller.findAll());
        verify(useCase).findAll();
    }

    @Test
    void createsEmployeeAndReturnsCreatedResponse() {
        var request = new CreateEmployeeRequest("Ada", "ada@example.test", 2L, 4L, EmployeeStatus.ACTIVE);
        var employee = employee(7L);
        when(useCase.create(new CreateEmployeeCommand("Ada", "ada@example.test", 2L, 4L,
                EmployeeStatus.ACTIVE))).thenReturn(employee);

        var response = controller.create(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(employee, response.getBody());
        assertEquals("/employees/7", response.getHeaders().getLocation().getPath());
    }

    @Test
    void deletesEmployeeAndReturnsNoContent() {
        var response = controller.delete(7L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(useCase).delete(7L);
    }

    @Test
    void searchesEmployeesByDepartment() {
        var employees = List.of(employee(7L));
        when(useCase.searchByDepartment("Engineering")).thenReturn(employees);

        assertEquals(employees, controller.search("Engineering"));
        verify(useCase).searchByDepartment("Engineering");
    }

    private Employee employee(Long id) {
        return new Employee(id, "Ada", "ada@example.test", 2L, 4L,
                Instant.parse("2026-01-01T00:00:00Z"), EmployeeStatus.ACTIVE);
    }
}
