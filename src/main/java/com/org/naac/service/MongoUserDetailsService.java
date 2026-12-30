package com.org.naac.service;

import com.org.naac.model.Users;
import com.org.naac.repository.UsersRepository;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MongoUserDetailsService implements UserDetailsService {
    private final UsersRepository usersRepository;
    private final MongoTemplate mongoTemplate;

    public MongoUserDetailsService(UsersRepository usersRepository, MongoTemplate mongoTemplate) {
        this.usersRepository = usersRepository;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users account = usersRepository.findByUsername(username).orElse(null);
        if (account != null) {
            return User.withUsername(account.username())
                    .password(account.password())
                    .roles(account.role().name())
                    .build();
        }

        Document legacyAccount = mongoTemplate.findById(username, Document.class, "users");
        if (legacyAccount == null) {
            throw new UsernameNotFoundException("User not found");
        }
        String encodedPassword = (String) legacyAccount.getOrDefault("Password", legacyAccount.get("passwordHash"));
        String role = (String) legacyAccount.getOrDefault("role", "USER");
        if (encodedPassword == null) {
            throw new UsernameNotFoundException("User not found");
        }
        return User.withUsername(username)
                .password(encodedPassword)
                .roles(role.replaceFirst("^ROLE_", ""))
                .build();
    }
}
