package com.farm.microservice.service;

import com.farm.microservice.domain.AuditLog;
import com.farm.microservice.dto.AuditLogResponse;
import com.farm.microservice.mapper.AuditLogMapper;
import com.farm.microservice.repository.AuditLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void logRequest(String httpMethod, String requestPath, String queryString,
                           Integer responseStatus, Long responseTimeMillis, String ipAddress) {
        String username = getCurrentUsername();
        AuditLog auditLog = new AuditLog(
                httpMethod,
                requestPath,
                queryString,
                responseStatus,
                username,
                LocalDateTime.now(),
                responseTimeMillis,
                ipAddress
        );
        auditLogRepository.save(auditLog);
    }

    public List<AuditLogResponse> getAll() {
        return auditLogRepository.findAll().stream()
                .map(AuditLogMapper::toResponse)
                .toList();
    }

    public List<AuditLogResponse> getByUsername(String username) {
        return auditLogRepository.findByUsername(username).stream()
                .map(AuditLogMapper::toResponse)
                .toList();
    }

    public List<AuditLogResponse> getByRequestPath(String requestPath) {
        return auditLogRepository.findByRequestPath(requestPath).stream()
                .map(AuditLogMapper::toResponse)
                .toList();
    }

    public List<AuditLogResponse> getByHttpMethod(String httpMethod) {
        return auditLogRepository.findByHttpMethod(httpMethod).stream()
                .map(AuditLogMapper::toResponse)
                .toList();
    }

    public List<AuditLogResponse> getByDateRange(LocalDateTime startTime, LocalDateTime endTime) {
        return auditLogRepository.findByTimestampBetween(startTime, endTime).stream()
                .map(AuditLogMapper::toResponse)
                .toList();
    }

    public List<AuditLogResponse> getByUsernameAndDateRange(String username, LocalDateTime startTime, LocalDateTime endTime) {
        return auditLogRepository.findByUsernameAndTimestampBetween(username, startTime, endTime).stream()
                .map(AuditLogMapper::toResponse)
                .toList();
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "ANONYMOUS";
    }
}

