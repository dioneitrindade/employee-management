package com.dioneitrindade.employeemanagement.adapter.out.persistence.repository;

import com.dioneitrindade.employeemanagement.adapter.out.persistence.entity.EmployeeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeJpaRepository extends JpaRepository<EmployeeJpaEntity, Long> {

    @Query("select e from EmployeeJpaEntity e, DepartmentJpaEntity d " +
           "where e.departmentId = d.id and lower(d.name) = lower(:department)")
    List<EmployeeJpaEntity> searchByDepartment(@Param("department") String department);
}
