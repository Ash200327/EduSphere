package com.example.EduSphere.service;

import com.example.EduSphere.domain.model.AuditLog;
import com.example.EduSphere.repository.AppUserRepository;
import com.example.EduSphere.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final AppUserRepository appUserRepository;

    public AuditService(AuditLogRepository auditLogRepository, AppUserRepository appUserRepository) {
        this.auditLogRepository = auditLogRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public void log(String actorEmail, String action, String resource) {
        appUserRepository.findByEmailIgnoreCase(actorEmail).ifPresent(user -> {
            AuditLog auditLog = new AuditLog();
            auditLog.setUser(user);
            auditLog.setAction(action);
            auditLog.setResource(resource);
            auditLogRepository.save(auditLog);
        });
    }
}
