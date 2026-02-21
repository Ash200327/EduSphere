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
@Table(name = "theses")
public class Thesis extends BaseEntity {

    @ManyToOne(optional = false)
    private Student student;

    @Column(nullable = false)
    private String title;

    @ManyToOne(optional = false)
    private Faculty supervisor;

    private LocalDate submissionDate;
}
