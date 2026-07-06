package com.farm.microservice.repository;

import com.farm.microservice.domain.Crop;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CropRepository extends MongoRepository<Crop, String> {
}

