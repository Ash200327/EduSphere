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
@Table(name = "compliance_audits")
public class ComplianceAudit extends BaseEntity {

    @ManyToOne(optional = false)
    private AppUser officer;

    @Column(nullable = false)
    private String scope;

    @Column(length = 2000)
    private String findings;

    private LocalDate date;
}
