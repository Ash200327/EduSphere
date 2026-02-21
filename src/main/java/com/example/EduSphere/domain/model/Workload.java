package com.example.EduSphere.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "workloads")
public class Workload extends BaseEntity {

    @ManyToOne(optional = false)
    private Faculty faculty;

    @ManyToOne(optional = false)
    private Course course;

    private Integer hours;

    private String semester;
}
