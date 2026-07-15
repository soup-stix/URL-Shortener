package org.example.common.service;

import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.example.common.entities.Counter;
import org.example.common.exception.DatabaseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@Component
public class CounterService {

    @Autowired
    private final MongoTemplate mongoTemplate;

    public Counter incrementAndGet(String counterId) {

        try {
            Query query = Query.query(
                    Criteria.where("_id").is(counterId)
            );

            Update update = new Update().inc("value", 1);

            return mongoTemplate.findAndModify(
                    query,
                    update,
                    FindAndModifyOptions.options()
                            .returnNew(true)
                            .upsert(true),
                    Counter.class
            );

        } catch (DataAccessException ex) {
            log.error("Database Exception: Unable to Increment Counter");
            throw new DatabaseException(
                    "Unable to increment counter",
                    ex
            );
        }
    }
}