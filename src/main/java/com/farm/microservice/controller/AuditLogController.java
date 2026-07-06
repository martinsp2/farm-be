package com.farm.microservice.controller;

import com.farm.microservice.dto.AuditLogResponse;
import com.farm.microservice.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/audit-logs")
@Tag(name = "Audit Logs", description = "API call audit trail and tracking")
@SecurityRequirement(name = "bearer")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all audit logs", description = "Retrieve all API call audit logs (admin only)")
    public ResponseEntity<List<AuditLogResponse>> getAll() {
        return ResponseEntity.ok(auditLogService.getAll());
    }

    @GetMapping("/user/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get audit logs by user", description = "Retrieve audit logs for a specific user (admin only)")
    public ResponseEntity<List<AuditLogResponse>> getByUsername(@PathVariable String username) {
        return ResponseEntity.ok(auditLogService.getByUsername(username));
    }

    @GetMapping("/endpoint")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get audit logs by endpoint", description = "Retrieve audit logs for a specific endpoint path (admin only)")
    public ResponseEntity<List<AuditLogResponse>> getByRequestPath(@RequestParam String path) {
        return ResponseEntity.ok(auditLogService.getByRequestPath(path));
    }

    @GetMapping("/method/{method}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get audit logs by HTTP method", description = "Retrieve audit logs for a specific HTTP method (admin only)")
    public ResponseEntity<List<AuditLogResponse>> getByHttpMethod(@PathVariable String method) {
        return ResponseEntity.ok(auditLogService.getByHttpMethod(method));
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get audit logs by date range", description = "Retrieve audit logs within a date/time range (admin only)")
    public ResponseEntity<List<AuditLogResponse>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return ResponseEntity.ok(auditLogService.getByDateRange(startTime, endTime));
    }

    @GetMapping("/user-date-range")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get audit logs by user and date range", description = "Retrieve audit logs for a specific user within a date/time range (admin only)")
    public ResponseEntity<List<AuditLogResponse>> getByUsernameAndDateRange(
            @RequestParam String username,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        return ResponseEntity.ok(auditLogService.getByUsernameAndDateRange(username, startTime, endTime));
    }
}

