package com.example.EduSphere.domain.model;

import com.example.EduSphere.domain.enums.ComplianceEntityType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "compliance_records")
public class ComplianceRecord extends BaseEntity {

    @Column(nullable = false)
    private String entityId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComplianceEntityType type;

    @Column(nullable = false)
    private String result;

    private LocalDate date;

    @Column(length = 1000)
    private String notes;
}
