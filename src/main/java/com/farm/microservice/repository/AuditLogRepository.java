package com.farm.microservice.repository;

import com.farm.microservice.domain.AuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends MongoRepository<AuditLog, String> {
    List<AuditLog> findByUsername(String username);

    List<AuditLog> findByRequestPath(String requestPath);

    List<AuditLog> findByHttpMethod(String httpMethod);

    List<AuditLog> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);

    List<AuditLog> findByUsernameAndTimestampBetween(String username, LocalDateTime startTime, LocalDateTime endTime);
}

