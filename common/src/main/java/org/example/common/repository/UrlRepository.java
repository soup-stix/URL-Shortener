package org.example.common.repository;

import org.example.common.entities.UrlMapping;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

@Repository
@Component
public interface UrlRepository extends MongoRepository<UrlMapping, String> {
}