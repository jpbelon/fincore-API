package com.jpbelon.fincore.repository;

import com.jpbelon.fincore.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository
        extends JpaRepository<Account, Long> {
}