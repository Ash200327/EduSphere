package com.example.EduSphere.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

@Getter
@Setter
@Entity
@Immutable
@Table(name = "audit_logs")
public class AuditLog extends BaseEntity {

    @ManyToOne(optional = false)
    private AppUser user;

    @Column(nullable = false)
    private String action;

    @Column(nullable = false)
    private String resource;
}
