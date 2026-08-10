package com.jpbelon.fincore.repository;

import com.jpbelon.fincore.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository
        extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);
}