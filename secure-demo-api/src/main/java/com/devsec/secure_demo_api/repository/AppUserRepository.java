package com.devsec.secure_demo_api.repository;

import com.devsec.secure_demo_api.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    /** Used by the login flow to load the user for password verification. */
    Optional<AppUser> findByUsername(String username);

    /** Used during registration to check for duplicate usernames. */
    boolean existsByUsername(String username);

    /** Used during registration to check for duplicate emails. */
    boolean existsByEmail(String email);
}


