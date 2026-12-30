package com.org.naac.service;

import org.bson.Document;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
public class SequenceService {
    private final MongoTemplate mongo;

    public SequenceService(MongoTemplate mongo) { this.mongo = mongo; }

    public Integer nextUserSno() {
        long highestExistingSno = highestExistingUserSno();
        Query counterQuery = Query.query(Criteria.where("_id").is("users"));
        try {
            mongo.upsert(counterQuery, new Update().setOnInsert("seq", highestExistingSno), "counters");
        } catch (DuplicateKeyException ignored) {
            // Another application instance initialized the counter concurrently.
        }
        mongo.updateFirst(counterQuery, new Update().max("seq", highestExistingSno), "counters");

        Document counter = mongo.findAndModify(
                counterQuery,
                new Update().inc("seq", 1),
                FindAndModifyOptions.options().returnNew(true),
                Document.class,
                "counters");
        return Math.toIntExact(((Number) counter.get("seq")).longValue());
    }

    private long highestExistingUserSno() {
        Document highestSno = mongo.findOne(Query.query(Criteria.where("Sno").gt(0))
                        .with(Sort.by(Sort.Direction.DESC, "Sno")),
                Document.class, "users");
        Document highestId = mongo.findOne(new BasicQuery(new Document("_id", new Document("$type", "number")))
                        .with(Sort.by(Sort.Direction.DESC, "_id")),
                Document.class, "users");
        long sno = highestSno == null ? 0 : ((Number) highestSno.get("Sno")).longValue();
        long id = highestId == null ? 0 : ((Number) highestId.get("_id")).longValue();
        return Math.max(sno, id);
    }
}