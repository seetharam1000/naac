package com.org.naac.repository;

import com.org.naac.model.Users;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UsersRepository extends MongoRepository<Users, Integer> {
    Optional<Users> findByUsername(String username);

    Optional<Users> findByEnrollId(String enrollId);

    boolean existsByUsername(String username);
}