package com.farm.microservice.dto;

import java.time.LocalDateTime;

public class AuditLogResponse {
    private String id;
    private String httpMethod;
    private String requestPath;
    private String queryString;
    private Integer responseStatus;
    private String username;
    private LocalDateTime timestamp;
    private Long responseTimeMillis;
    private String ipAddress;

    public AuditLogResponse() {
    }

    public AuditLogResponse(String id, String httpMethod, String requestPath, String queryString,
                            Integer responseStatus, String username, LocalDateTime timestamp,
                            Long responseTimeMillis, String ipAddress) {
        this.id = id;
        this.httpMethod = httpMethod;
        this.requestPath = requestPath;
        this.queryString = queryString;
        this.responseStatus = responseStatus;
        this.username = username;
        this.timestamp = timestamp;
        this.responseTimeMillis = responseTimeMillis;
        this.ipAddress = ipAddress;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public void setHttpMethod(String httpMethod) {
        this.httpMethod = httpMethod;
    }

    public String getRequestPath() {
        return requestPath;
    }

    public void setRequestPath(String requestPath) {
        this.requestPath = requestPath;
    }

    public String getQueryString() {
        return queryString;
    }

    public void setQueryString(String queryString) {
        this.queryString = queryString;
    }

    public Integer getResponseStatus() {
        return responseStatus;
    }

    public void setResponseStatus(Integer responseStatus) {
        this.responseStatus = responseStatus;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Long getResponseTimeMillis() {
        return responseTimeMillis;
    }

    public void setResponseTimeMillis(Long responseTimeMillis) {
        this.responseTimeMillis = responseTimeMillis;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
}

