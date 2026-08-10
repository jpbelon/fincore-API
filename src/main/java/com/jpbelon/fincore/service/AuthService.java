package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Role;
import com.jpbelon.fincore.domain.User;
import com.jpbelon.fincore.exception.DuplicateEmailException;
import com.jpbelon.fincore.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(
            String email,
            String password
    ) {

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(email);
        }

        String encodedPassword =
                passwordEncoder.encode(password);

        User user = new User(
                email,
                encodedPassword,
                Role.ROLE_CUSTOMER
        );

        return userRepository.save(user);
    }
}