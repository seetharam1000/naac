package com.org.naac.service;

import com.org.naac.dto.UserPayload;
import com.org.naac.enums.UsersRole;
import com.org.naac.model.Users;
import com.org.naac.repository.UsersRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final SequenceService sequenceService;
    private final CurrentUserService currentUserService;
    private final long tokenTtlSeconds;

    public UserService(UsersRepository usersRepository, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder,
                       SequenceService sequenceService, CurrentUserService currentUserService,
                       @Value("${TOKEN_TTL_SECONDS}") long tokenTtlSeconds) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.sequenceService = sequenceService;
        this.currentUserService = currentUserService;
        this.tokenTtlSeconds = tokenTtlSeconds;
    }

    public UserPayload registerUser(UserPayload input) {
        if (input == null || input.username() == null || input.username().isBlank()
                || input.password() == null || input.password().isBlank() || input.role() == null
                || isMissingProfileData(input)) {
            return registrationFailure("Required registration details are missing");
        }
        if (usersRepository.existsByUsername(input.username())) {
            return registrationFailure("Username already exists");
        }
        if (usersRepository.findByEnrollId(input.enrollId()).isPresent()) {
            return registrationFailure("Enrollment ID already exists");
        }

        Instant now = Instant.now();
        String actorEnrollId = currentUserService.currentEnrollId();
        Users user = usersRepository.save(new Users(sequenceService.nextUserSno(), input.username(), input.enrollId(),
                passwordEncoder.encode(input.password()), input.role(), input.emailId(), input.primaryMobileNumber(),
                input.secondaryMobileNumber(), input.gender(), input.department(), input.departmentId(), input.category(),
                input.designation(), input.dob(), input.doj(), input.doe(), input.doeReason(), now, now,
                actorEnrollId, actorEnrollId, input.profileImage()));

        return new UserPayload(user.username(), null, user.enrollId(), user.department(), user.departmentId(), user.category(),
                user.designation(), user.dob(), user.doj(), user.doe(), user.doeReason(), user.createdDate(),
                user.updatedDate(),
                user.createdBy(), user.updatedBy(), user.role(), user.emailId(), user.primaryMobileNumber(),
                user.secondaryMobileNumber(), user.gender(), true, null, "User registered successfully",
                user.profileImage());
    }

    private boolean isMissingProfileData(UserPayload input) {
        return input.enrollId() == null || input.enrollId().isBlank()
                || input.emailId() == null || input.emailId().isBlank()
                || input.primaryMobileNumber() == null || input.primaryMobileNumber().isBlank()
                || input.department() == null || input.department().isBlank()
                || input.departmentId() == null || input.departmentId().isBlank()
                || input.category() == null || input.category().isBlank()
                || input.designation() == null || input.designation().isBlank()
                || input.gender() == null
                || input.dob() == null || input.dob().isBlank()
                || input.doj() == null || input.doj().isBlank();
    }

    private UserPayload registrationFailure(String message) {
        return new UserPayload(null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, false, null, message, null);
    }

    public UserPayload loginCheck(String enrollId, String password) {
        if (enrollId == null || enrollId.isBlank() || password == null || password.isBlank()) {
            return invalidCredentials();
        }

        Optional<Users> account = usersRepository.findByEnrollId(enrollId);
        if (account.isEmpty() || account.get().password() == null || account.get().password().isBlank()
                || !passwordEncoder.matches(password, account.get().password())) {
            return invalidCredentials();
        }

        Users user = account.get();
        UsersRole role = user.role() == null ? UsersRole.USER : user.role();
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("naac")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(tokenTtlSeconds))
                .subject(user.username())
                .claim("roles", List.of(role.name()))
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();

        return new UserPayload(user.username(), null, user.enrollId(), user.department(), user.departmentId(), user.category(),
                user.designation(), user.dob(), user.doj(), user.doe(), user.doeReason(), user.createdDate(),
                user.updatedDate(),
                user.createdBy(), user.updatedBy(), role, user.emailId(), user.primaryMobileNumber(),
                user.secondaryMobileNumber(), user.gender(), true, token, "Login successful", user.profileImage());
    }

    private UserPayload invalidCredentials() {
        return new UserPayload(null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, false, null,
                "Invalid enrollment ID or password", null);
    }
}
