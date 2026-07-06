package com.farm.microservice.service;

import com.farm.microservice.domain.AuditLog;
import com.farm.microservice.dto.AuditLogResponse;
import com.farm.microservice.repository.AuditLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    private AuditLogService auditLogService;

    @BeforeEach
    void setUp() {
        auditLogService = new AuditLogService(auditLogRepository);
    }

    @Test
    void testLogRequest() {
        // Arrange
        String httpMethod = "GET";
        String requestPath = "/api/v1/fields";
        String queryString = "limit=10";
        Integer responseStatus = 200;
        Long responseTimeMillis = 125L;
        String ipAddress = "192.168.1.1";

        // Act
        auditLogService.logRequest(httpMethod, requestPath, queryString, responseStatus, responseTimeMillis, ipAddress);

        // Assert
        verify(auditLogRepository, times(1)).save(any(AuditLog.class));
    }

    @Test
    void testGetByUsername() {
        // Arrange
        String username = "testuser";
        AuditLog log1 = new AuditLog("GET", "/api/v1/fields", null, 200, username, LocalDateTime.now(), 100L, "192.168.1.1");
        AuditLog log2 = new AuditLog("POST", "/api/v1/fields", null, 201, username, LocalDateTime.now(), 150L, "192.168.1.1");

        when(auditLogRepository.findByUsername(username)).thenReturn(List.of(log1, log2));

        // Act
        List<AuditLogResponse> result = auditLogService.getByUsername(username);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getHttpMethod()).isEqualTo("GET");
        assertThat(result.get(1).getHttpMethod()).isEqualTo("POST");
        verify(auditLogRepository, times(1)).findByUsername(username);
    }

    @Test
    void testGetByRequestPath() {
        // Arrange
        String requestPath = "/api/v1/fields";
        AuditLog log1 = new AuditLog("GET", requestPath, null, 200, "user1", LocalDateTime.now(), 100L, "192.168.1.1");
        AuditLog log2 = new AuditLog("POST", requestPath, null, 201, "user2", LocalDateTime.now(), 150L, "192.168.1.2");

        when(auditLogRepository.findByRequestPath(requestPath)).thenReturn(List.of(log1, log2));

        // Act
        List<AuditLogResponse> result = auditLogService.getByRequestPath(requestPath);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getUsername()).isEqualTo("user1");
        assertThat(result.get(1).getUsername()).isEqualTo("user2");
        verify(auditLogRepository, times(1)).findByRequestPath(requestPath);
    }

    @Test
    void testGetByHttpMethod() {
        // Arrange
        String httpMethod = "GET";
        AuditLog log1 = new AuditLog(httpMethod, "/api/v1/fields", null, 200, "user1", LocalDateTime.now(), 100L, "192.168.1.1");
        AuditLog log2 = new AuditLog(httpMethod, "/api/v1/cattle", null, 200, "user2", LocalDateTime.now(), 150L, "192.168.1.2");

        when(auditLogRepository.findByHttpMethod(httpMethod)).thenReturn(List.of(log1, log2));

        // Act
        List<AuditLogResponse> result = auditLogService.getByHttpMethod(httpMethod);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getHttpMethod()).isEqualTo("GET");
        assertThat(result.get(1).getHttpMethod()).isEqualTo("GET");
        verify(auditLogRepository, times(1)).findByHttpMethod(httpMethod);
    }

    @Test
    void testGetByDateRange() {
        // Arrange
        LocalDateTime startTime = LocalDateTime.of(2026, 5, 1, 0, 0);
        LocalDateTime endTime = LocalDateTime.of(2026, 5, 19, 23, 59);
        AuditLog log1 = new AuditLog("GET", "/api/v1/fields", null, 200, "user1", LocalDateTime.of(2026, 5, 10, 12, 0), 100L, "192.168.1.1");
        AuditLog log2 = new AuditLog("POST", "/api/v1/fields", null, 201, "user2", LocalDateTime.of(2026, 5, 15, 15, 0), 150L, "192.168.1.2");

        when(auditLogRepository.findByTimestampBetween(startTime, endTime)).thenReturn(List.of(log1, log2));

        // Act
        List<AuditLogResponse> result = auditLogService.getByDateRange(startTime, endTime);

        // Assert
        assertThat(result).hasSize(2);
        verify(auditLogRepository, times(1)).findByTimestampBetween(startTime, endTime);
    }

    @Test
    void testGetByUsernameAndDateRange() {
        // Arrange
        String username = "testuser";
        LocalDateTime startTime = LocalDateTime.of(2026, 5, 1, 0, 0);
        LocalDateTime endTime = LocalDateTime.of(2026, 5, 19, 23, 59);
        AuditLog log1 = new AuditLog("GET", "/api/v1/fields", null, 200, username, LocalDateTime.of(2026, 5, 10, 12, 0), 100L, "192.168.1.1");
        AuditLog log2 = new AuditLog("POST", "/api/v1/cattle", null, 201, username, LocalDateTime.of(2026, 5, 15, 15, 0), 150L, "192.168.1.1");

        when(auditLogRepository.findByUsernameAndTimestampBetween(username, startTime, endTime)).thenReturn(List.of(log1, log2));

        // Act
        List<AuditLogResponse> result = auditLogService.getByUsernameAndDateRange(username, startTime, endTime);

        // Assert
        assertThat(result).hasSize(2);
        verify(auditLogRepository, times(1)).findByUsernameAndTimestampBetween(username, startTime, endTime);
    }

    @Test
    void testGetAll() {
        // Arrange
        AuditLog log1 = new AuditLog("GET", "/api/v1/fields", null, 200, "user1", LocalDateTime.now(), 100L, "192.168.1.1");
        AuditLog log2 = new AuditLog("POST", "/api/v1/cattle", null, 201, "user2", LocalDateTime.now(), 150L, "192.168.1.2");

        when(auditLogRepository.findAll()).thenReturn(List.of(log1, log2));

        // Act
        List<AuditLogResponse> result = auditLogService.getAll();

        // Assert
        assertThat(result).hasSize(2);
        verify(auditLogRepository, times(1)).findAll();
    }
}

