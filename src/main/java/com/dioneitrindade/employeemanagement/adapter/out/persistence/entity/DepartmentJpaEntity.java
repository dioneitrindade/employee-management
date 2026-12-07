package com.dioneitrindade.employeemanagement.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "departments")
public class DepartmentJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "cost_center_code", nullable = false, unique = true)
    private String costCenterCode;

    protected DepartmentJpaEntity() {
    }

    public DepartmentJpaEntity(Long id, String name, String costCenterCode) {
        this.id = id;
        this.name = name;
        this.costCenterCode = costCenterCode;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCostCenterCode() { return costCenterCode; }
}
