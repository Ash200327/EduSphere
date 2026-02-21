package com.example.EduSphere.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "faculties")
public class Faculty extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String departmentId;

    private String position;

    private LocalDate joinDate;
}
