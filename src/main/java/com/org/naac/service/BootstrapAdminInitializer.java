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
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Component
@ConditionalOnProperty(name = "app.security.bootstrap-admin.enabled", havingValue = "true", matchIfMissing = true)
public class BootstrapAdminInitializer implements ApplicationRunner {
    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final SequenceService sequenceService;
    private final MongoTemplate mongoTemplate;
    private final String username;
    private final String password;
    private final String sampleUsername;
    private final String sampleEnrollId;
    private final String samplePassword;
    private final boolean sampleUsersEnabled;

    public BootstrapAdminInitializer(UsersRepository usersRepository,
                                     PasswordEncoder passwordEncoder,
                                     SequenceService sequenceService,
                                     MongoTemplate mongoTemplate,
                                     @Value("${app.security.bootstrap-admin.username:admin}") String username,
                                     @Value("${app.security.bootstrap-admin.password:admin123}") String password,
                                     @Value("${app.security.sample-user.username:test.user}") String sampleUsername,
                                     @Value("${app.security.sample-user.enroll-id:TEST-USER-001}") String sampleEnrollId,
                                     @Value("${app.security.sample-user.password:TestUser123!}") String samplePassword,
                                     @Value("${app.security.sample-user.enabled:true}") boolean sampleUsersEnabled) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = passwordEncoder;
        this.sequenceService = sequenceService;
        this.mongoTemplate = mongoTemplate;
        this.username = username;
        this.password = password;
        this.sampleUsername = sampleUsername;
        this.sampleEnrollId = sampleEnrollId;
        this.samplePassword = samplePassword;
        this.sampleUsersEnabled = sampleUsersEnabled;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!usersRepository.existsByUsername(username)
                && !mongoTemplate.exists(Query.query(Criteria.where("_id").is(username)), "users")) {
            Instant now = Instant.now();
            usersRepository.save(new Users(sequenceService.nextUserSno(), username, "admin",
                    passwordEncoder.encode(password), UsersRole.ADMIN, "admin@venkateshwara.com", "9565874544", "9658774722", Gender.Male,
                    "Administration", "cse-be", "ADMIN", "Principal", "1974-11-21", "1994-11-21",
                    null, null, now, now, "admin", "admin", "https://kommodo.ai/i/WH6fUEkDzjG1eyDmyqeR"));
        }
        if (sampleUsersEnabled) {
            seedSampleUsers();
        }
    }

    private void seedSampleUsers() {
        String enrollIdPrefix = this.sampleEnrollId.replaceFirst("\\d+$", "");
        if (enrollIdPrefix.equals(this.sampleEnrollId)) {
            enrollIdPrefix += "-";
        }

        List<DepartmentAssignment> departments = List.of(
                new DepartmentAssignment("CSE", "cse-be"),
                new DepartmentAssignment("ECE", "ece-be"),
                new DepartmentAssignment("EEE", "eee-be"),
                new DepartmentAssignment("MECH", "mech-be"));

        for (int sampleNumber = 1; sampleNumber <= 9; sampleNumber++) {
            String usernameSuffix = String.format(Locale.ROOT, "%02d", sampleNumber);
            String enrollIdSuffix = String.format(Locale.ROOT, "%03d", sampleNumber);
            String sampleUsername = sampleNumber == 1 ? this.sampleUsername : this.sampleUsername + "." + usernameSuffix;
            String sampleEnrollId = sampleNumber == 1
                    ? this.sampleEnrollId
                    : enrollIdPrefix + enrollIdSuffix;
            DepartmentAssignment department = departments.get((sampleNumber - 1) % departments.size());
            UsersRole role = sampleNumber <= 2 ? UsersRole.ADMIN : UsersRole.USER;
            seedSampleUser(sampleUsername, sampleEnrollId, enrollIdSuffix, department, role);
        }
    }

    private void seedSampleUser(String sampleUsername, String sampleEnrollId, String enrollIdSuffix,
                                DepartmentAssignment department, UsersRole role) {
        Optional<Users> byUsername = usersRepository.findByUsername(sampleUsername);
        Optional<Users> byEnrollId = usersRepository.findByEnrollId(sampleEnrollId);
        Users existing = byUsername.filter(user -> sampleEnrollId.equals(user.enrollId()))
                .orElseGet(() -> byEnrollId.filter(user -> sampleUsername.equals(user.username())).orElse(null));

        if (existing == null) {
            if (byUsername.isPresent() || byEnrollId.isPresent()) {
                return;
            }

            Instant now = Instant.now();
            usersRepository.save(new Users(sequenceService.nextUserSno(), sampleUsername, sampleEnrollId,
                    passwordEncoder.encode(samplePassword), role, sampleUsername + "@example.com",
                    "555" + enrollIdSuffix + "0000", null, Gender.Male, department.name(), department.id(),
                    "Teaching", "Assistant Professor", "1995-01-15", "2020-01-15", null, null,
                    now, now, "admin", "admin", null));
            return;
        }

        if (existing.role() != role || !department.name().equals(existing.department())
                || !department.id().equals(existing.departmentId())) {
            usersRepository.save(new Users(existing.sno(), existing.username(), existing.enrollId(),
                    existing.password(), role, existing.emailId(), existing.primaryMobileNumber(),
                    existing.secondaryMobileNumber(), existing.gender(), department.name(), department.id(),
                    existing.category(), existing.designation(), existing.dob(), existing.doj(), existing.doe(),
                    existing.doeReason(), existing.createdDate(), Instant.now(), existing.createdBy(), "admin",
                    existing.profileImage()));
        }
    }

    private record DepartmentAssignment(String name, String id) {
    }
}
