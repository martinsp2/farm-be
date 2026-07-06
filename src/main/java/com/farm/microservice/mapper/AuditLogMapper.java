package com.farm.microservice.mapper;

import com.farm.microservice.domain.AuditLog;
import com.farm.microservice.dto.AuditLogResponse;

public class AuditLogMapper {

    public static AuditLogResponse toResponse(AuditLog auditLog) {
        if (auditLog == null) {
            return null;
        }
        return new AuditLogResponse(
                auditLog.getId(),
                auditLog.getHttpMethod(),
                auditLog.getRequestPath(),
                auditLog.getQueryString(),
                auditLog.getResponseStatus(),
                auditLog.getUsername(),
                auditLog.getTimestamp(),
                auditLog.getResponseTimeMillis(),
                auditLog.getIpAddress()
        );
    }
}

