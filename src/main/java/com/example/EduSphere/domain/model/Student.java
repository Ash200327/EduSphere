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
@Table(name = "students")
public class Student extends BaseEntity {

    @Column(nullable = false)
    private String name;

    private LocalDate dateOfBirth;

    private String gender;

    private String address;

    @Column(nullable = false)
    private String contactInfo;

    private LocalDate enrollmentDate;
}
