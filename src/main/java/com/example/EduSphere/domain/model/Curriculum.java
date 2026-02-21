package com.example.EduSphere.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "curricula")
public class Curriculum extends BaseEntity {

    @ManyToOne(optional = false)
    private Course course;

    @Column(nullable = false, length = 1000)
    private String description;

    @Lob
    @Column(nullable = false)
    private String modulesJson;
}
