package com.farm.microservice.repository;

import com.farm.microservice.domain.Field;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FieldRepository extends MongoRepository<Field, String> {
}

