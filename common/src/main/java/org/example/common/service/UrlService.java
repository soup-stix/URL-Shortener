package org.example.common.service;

import lombok.RequiredArgsConstructor;
import org.example.common.entities.UrlMapping;
//import org.example.common.repository.UrlRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UrlService {

    @Autowired
    private final MongoTemplate mongoTemplate;

    public UrlMapping insert(UrlMapping mapping) {
        return mongoTemplate.insert(mapping);
    }

    public Optional<UrlMapping> findById(String shortCode) {

        return Optional.ofNullable(
                mongoTemplate.findById(shortCode, UrlMapping.class)
        );
    }

    public boolean exists(String alias) {
        return mongoTemplate.exists(
                Query.query(Criteria.where("_id").is(alias)),
                UrlMapping.class
        );
    }
}