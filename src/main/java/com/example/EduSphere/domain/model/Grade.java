package com.example.EduSphere.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "grades")
public class Grade extends BaseEntity {

    @ManyToOne(optional = false)
    private Exam exam;

    @ManyToOne(optional = false)
    private Student student;

    private Double score;

    @Column(nullable = false)
    private String grade;
}
