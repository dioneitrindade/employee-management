package com.dioneitrindade.employeemanagement.adapter.out.persistence.entity;

import com.dioneitrindade.employeemanagement.domain.model.PositionLevel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "positions")
public class PositionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PositionLevel level;

    protected PositionJpaEntity() {
    }

    public PositionJpaEntity(Long id, String title, PositionLevel level) {
        this.id = id;
        this.title = title;
        this.level = level;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public PositionLevel getLevel() { return level; }
}
