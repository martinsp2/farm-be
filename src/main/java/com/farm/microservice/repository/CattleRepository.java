package com.farm.microservice.repository;

import com.farm.microservice.domain.Cattle;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CattleRepository extends MongoRepository<Cattle, String> {
}

