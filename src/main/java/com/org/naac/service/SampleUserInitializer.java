/*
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
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@ConditionalOnProperty(name = "app.security.sample-user.enabled", havingValue = "true")
public class SampleUserInitializer implements ApplicationRunner {
    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final SequenceService sequenceService;
    private final String username;
    private final String enrollId;
    private final String password;

    public SampleUserInitializer(UsersRepository usersRepository, PasswordEncoder passwordEncoder,
                                 SequenceService sequenceService,
                                 @Value("${app.security.sample-user.username:test.user}") String username,
                                 @Value("${app.security.sample-user.enroll-id:TEST-USER-001}") String enrollId,
                                 @Value("${app.security.sample-user.password:TestUser123!}") String password) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = passwordEncoder;
        this.sequenceService = sequenceService;
        this.username = username;
        this.enrollId = enrollId;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usersRepository.findByUsername(username).isPresent()
                || usersRepository.findByEnrollId(enrollId).isPresent()) {
            return;
        }

        Instant now = Instant.now();
        usersRepository.save(new Users(sequenceService.nextUserSno(), username, enrollId,
                passwordEncoder.encode(password), UsersRole.USER, "test.user@example.com", "5550001001", null,
                Gender.Male, "Testing", "testing", "Non-Teaching", "Test User", "1995-01-15", "2020-01-15",
                null, null, now, now, "admin", "admin", null));
    }
}*/
