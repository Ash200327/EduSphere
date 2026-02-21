package com.example.EduSphere.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "research_projects")
public class ResearchProject extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @ManyToOne(optional = false)
    private Faculty faculty;

    @ManyToOne(optional = false)
    private Student student;

    private LocalDate startDate;

    private LocalDate endDate;
}
