package com.org.naac.service;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnProperty(name = "app.mongodb.initialize-collections", havingValue = "true", matchIfMissing = true)
public class MongoCollectionInitializer implements ApplicationRunner {
    private final MongoTemplate mongoTemplate;
    private final List<String> collectionNames;

    public MongoCollectionInitializer(MongoTemplate mongoTemplate,
                                      @Value("${app.mongodb.collections:users,counters}") String[] collectionNames) {
        this.mongoTemplate = mongoTemplate;
        this.collectionNames = List.of(collectionNames);
    }

    @Override
    public void run(ApplicationArguments args) {
        for (String collectionName : collectionNames) {
            if (!mongoTemplate.collectionExists(collectionName)) {
                mongoTemplate.createCollection(collectionName);
            }
            mongoTemplate.executeCommand(new Document("collMod", collectionName)
                    .append("validator", new Document("$jsonSchema", schemaFor(collectionName)))
                    .append("validationLevel", "moderate")
                    .append("validationAction", "error"));
            if ("users".equals(collectionName)) {
                migrateLegacyUserFields();
            } else if ("institutions".equals(collectionName)) {
                migrateLegacyInstitutionFields();
            }
        }
    }

    private void migrateLegacyUserFields() {
        mongoTemplate.executeCommand(new Document("update", "users")
                .append("updates", List.of(
                        new Document("q", new Document("passwordHash", new Document("$exists", true)))
                                .append("u", List.of(
                                        new Document("$set", new Document("Password",
                                                new Document("$ifNull", List.of("$Password", "$passwordHash")))),
                                        new Document("$unset", "passwordHash")))
                                .append("multi", true),
                        new Document("q", new Document("role", new Document("$exists", true)))
                                .append("u", List.of(
                                        new Document("$set", new Document("Role",
                                                new Document("$ifNull", List.of("$Role", "$role")))),
                                        new Document("$unset", "role")))
                                .append("multi", true),
                        new Document("q", new Document("Role", new Document("$in", List.of("Admin", "admin"))))
                                .append("u", new Document("$set", new Document("Role", "ADMIN")))
                                .append("multi", true),
                        new Document("q", new Document("Role", new Document("$in", List.of("User", "user"))))
                                .append("u", new Document("$set", new Document("Role", "USER")))
                                .append("multi", true),
                        new Document("q", new Document("Gender", new Document("$exists", false)))
                                .append("u", new Document("$set", new Document("Gender", null)))
                                .append("multi", true),
                        new Document("q", new Document("DOE", new Document("$exists", false)))
                                .append("u", new Document("$set", new Document("DOE", null)))
                                .append("multi", true),
                        new Document("q", new Document("DOEReason", new Document("$exists", false)))
                                .append("u", new Document("$set", new Document("DOEReason", null)))
                                .append("multi", true),
                        new Document("q", new Document("CreatedBy", new Document("$exists", false)))
                                .append("u", new Document("$set", new Document("CreatedBy", null)))
                                .append("multi", true),
                        new Document("q", new Document("UpdatedBy", new Document("$exists", false)))
                                .append("u", new Document("$set", new Document("UpdatedBy", null)))
                                .append("multi", true))));
    }

    private void migrateLegacyInstitutionFields() {
        mongoTemplate.executeCommand(new Document("update", "institutions")
                .append("updates", List.of(
                        new Document("q", new Document("CreatedBy", new Document("$exists", false)))
                                .append("u", new Document("$set", new Document("CreatedBy", null)))
                                .append("multi", true),
                        new Document("q", new Document("UpdatedBy", new Document("$exists", false)))
                                .append("u", new Document("$set", new Document("UpdatedBy", null)))
                                .append("multi", true))));
    }

    private Document schemaFor(String collectionName) {
        return switch (collectionName) {
            case "users" -> userSchema();
            case "counters" -> counterSchema();
            case "institutions" -> institutionSchema();
            case "departments" -> departmentSchema();
            default -> new Document("bsonType", "object");
        };
    }

    private Document departmentSchema() {
        Document properties = new Document("_id", stringField())
                .append("DepartmentName", stringField())
                .append("HOD", stringField())
                .append("FacultyCount", new Document("bsonType", List.of("int", "long")).append("minimum", 0))
                .append("StudentCount", new Document("bsonType", List.of("int", "long")).append("minimum", 0))
                .append("Program", new Document("bsonType", "string").append("enum", List.of("BE", "ME")))
                .append("Status", new Document("bsonType", "string").append("enum", List.of("ACTIVE", "INACTIVE")));
        return new Document("bsonType", "object")
                .append("additionalProperties", true)
                .append("required", List.of("_id", "DepartmentName", "HOD", "FacultyCount",
                        "StudentCount", "Program", "Status"))
                .append("properties", properties);
    }

    private Document institutionSchema() {
        Document properties = new Document("_id", stringField())
                .append("InstitutionName", stringField())
                .append("ProfileTitle", new Document("bsonType", List.of("string", "null")))
                .append("Description", new Document("bsonType", List.of("string", "null")))
                .append("InstitutionType", stringField())
                .append("AffiliationStatus", stringField())
                .append("AffiliatingUniversity", new Document("bsonType", List.of("string", "null")))
                .append("CreatedDate", new Document("bsonType", "date"))
                .append("UpdatedDate", new Document("bsonType", "date"))
                .append("CreatedBy", new Document("bsonType", List.of("string", "null")))
                .append("UpdatedBy", new Document("bsonType", List.of("string", "null")));
        return new Document("bsonType", "object")
                .append("additionalProperties", true)
                .append("required", List.of("_id", "InstitutionName", "InstitutionType", "AffiliationStatus",
                        "CreatedDate", "UpdatedDate"))
                .append("properties", properties);
    }

    private Document userSchema() {
        Document properties = new Document("_id", new Document("bsonType", List.of("int", "long")).append("minimum", 1))
                .append("Username", stringField())
                .append("EnrollId", stringField())
                .append("Password", stringField())
                .append("Role", new Document("bsonType", "string").append("enum", List.of("ADMIN", "USER")))
                .append("EmailId", new Document("bsonType", List.of("string", "null")))
                .append("PrimaryMobileNumber", new Document("bsonType", List.of("string", "null")))
                .append("SecondaryMobileNumber", new Document("bsonType", List.of("string", "null")))
                .append("Gender", new Document("bsonType", List.of("string", "null"))
                        .append("enum", java.util.Arrays.asList("Male", "Female", "Transgender", null)))
                .append("Department", stringField())
                .append("DepartmentId", stringField())
                .append("Category", stringField())
                .append("Designation", stringField())
                .append("DOB", new Document("bsonType", "string").append("pattern", "^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))
                .append("DOJ", new Document("bsonType", "string").append("pattern", "^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))
                .append("DOE", new Document("bsonType", List.of("string", "null"))
                        .append("pattern", "^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))
                .append("DOEReason", new Document("bsonType", List.of("string", "null")))
                .append("CreatedDate", new Document("bsonType", "date"))
                .append("UpdatedDate", new Document("bsonType", "date"))
                .append("CreatedBy", new Document("bsonType", List.of("string", "null")))
                .append("UpdatedBy", new Document("bsonType", List.of("string", "null")))
                .append("ProfileImage", new Document("bsonType", List.of("string", "null")));
        return new Document("bsonType", "object")
                .append("additionalProperties", true)
                .append("required", List.of("_id", "Username", "EnrollId", "Password",
                        "Department", "DepartmentId", "Category", "Designation", "DOB", "DOJ", "CreatedDate", "UpdatedDate"))
                .append("properties", properties);
    }

    private Document counterSchema() {
        return new Document("bsonType", "object")
                .append("additionalProperties", true)
                .append("required", List.of("_id", "seq"))
                .append("properties", new Document("_id", stringField())
                        .append("seq", new Document("bsonType", List.of("int", "long")).append("minimum", 0)));
    }

    private Document stringField() {
        return new Document("bsonType", "string").append("minLength", 1);
    }
}