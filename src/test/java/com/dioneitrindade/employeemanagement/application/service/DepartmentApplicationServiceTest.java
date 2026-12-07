package com.dioneitrindade.employeemanagement.application.service;

import com.dioneitrindade.employeemanagement.application.port.in.CreateDepartmentCommand;
import com.dioneitrindade.employeemanagement.application.port.out.DepartmentPersistencePort;
import com.dioneitrindade.employeemanagement.domain.model.Department;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DepartmentApplicationServiceTest {
    private final DepartmentPersistencePort persistence = mock(DepartmentPersistencePort.class);
    private final DepartmentApplicationService service = new DepartmentApplicationService(persistence);

    @Test
    void createsAndReturnsPersistedDepartment() {
        var expected = new Department(42L, "Engineering", "CC-100");
        when(persistence.save(any(Department.class))).thenReturn(expected);

        var result = service.create(new CreateDepartmentCommand("Engineering", "CC-100"));

        assertEquals(expected, result);
        verify(persistence).save(new Department(null, "Engineering", "CC-100"));
    }

    @Test
    void propagatesPersistenceFailure() {
        when(persistence.save(any(Department.class))).thenThrow(new IllegalStateException("database unavailable"));

        assertThrows(IllegalStateException.class,
                () -> service.create(new CreateDepartmentCommand("Engineering", "CC-100")));
    }
}
