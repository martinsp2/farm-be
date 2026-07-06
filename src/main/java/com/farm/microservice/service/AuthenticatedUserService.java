package com.farm.microservice.service;

public interface AuthenticatedUserService {

    String currentUsernameOrSystem();

    boolean isAdmin();

    boolean canAccess(String createdBy);
}

