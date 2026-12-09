package com.medicare.repository;

import com.medicare.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Finds a user by email during authentication.
    Optional<User> findByEmailIgnoreCase(String email);

    // Checks whether an email is already registered.
    boolean existsByEmailIgnoreCase(String email);
}