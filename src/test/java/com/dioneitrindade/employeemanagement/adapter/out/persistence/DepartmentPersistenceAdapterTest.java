package com.dioneitrindade.employeemanagement.adapter.out.persistence;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.DepartmentJpaEntity;
import com.dioneitrindade.employeemanagement.adapter.out.persistence.repository.DepartmentJpaRepository;
import com.dioneitrindade.employeemanagement.domain.model.Department;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DepartmentPersistenceAdapterTest {
    private final DepartmentJpaRepository repository = mock(DepartmentJpaRepository.class);
    private final DepartmentPersistenceAdapter adapter = new DepartmentPersistenceAdapter(repository);

    @Test
    void savesDepartmentAndMapsSavedEntityToDomain() {
        when(repository.save(any(DepartmentJpaEntity.class)))
                .thenReturn(new DepartmentJpaEntity(5L, "Engineering", "CC-5"));

        var result = adapter.save(new Department(null, "Engineering", "CC-5"));

        assertEquals(new Department(5L, "Engineering", "CC-5"), result);
        verify(repository).save(any(DepartmentJpaEntity.class));
    }

    @Test
    void returnsMappedDepartmentWhenFound() {
        when(repository.findById(5L)).thenReturn(Optional.of(new DepartmentJpaEntity(5L, "Engineering", "CC-5")));

        assertEquals(Optional.of(new Department(5L, "Engineering", "CC-5")), adapter.findById(5L));
    }

    @Test
    void returnsEmptyWhenDepartmentIsMissing() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertTrue(adapter.findById(5L).isEmpty());
    }
}
