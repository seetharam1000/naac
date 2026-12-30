package com.org.naac.service;

import com.org.naac.enums.Gender;
import com.org.naac.enums.UsersRole;
import com.org.naac.model.Users;
import com.org.naac.repository.UsersRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@ConditionalOnProperty(name = "app.security.bootstrap-admin.enabled", havingValue = "true", matchIfMissing = true)
public class BootstrapAdminInitializer implements ApplicationRunner {
    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final SequenceService sequenceService;
    private final MongoTemplate mongoTemplate;
    private final String username;
    private final String password;

    public BootstrapAdminInitializer(UsersRepository usersRepository,
                                     PasswordEncoder passwordEncoder,
                                     SequenceService sequenceService,
                                     MongoTemplate mongoTemplate,
                                     @Value("${app.security.bootstrap-admin.username:admin}") String username,
                                     @Value("${app.security.bootstrap-admin.password:admin123}") String password) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = passwordEncoder;
        this.sequenceService = sequenceService;
        this.mongoTemplate = mongoTemplate;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!usersRepository.existsByUsername(username)
                && !mongoTemplate.exists(Query.query(Criteria.where("_id").is(username)), "users")) {
            Instant now = Instant.now();
            usersRepository.save(new Users(sequenceService.nextUserSno(), username, "admin",
                    passwordEncoder.encode(password), UsersRole.ADMIN, "admin@venkateshwara.com", "9565874544", "9658774722", Gender.Male,
                    "Administration", "ADMIN", "Principal", "1974-11-21", "1994-11-21",
                    null, null, now, now, "admin", "admin", "https://kommodo.ai/i/WH6fUEkDzjG1eyDmyqeR"));
        }
    }
}
