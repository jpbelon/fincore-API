package com.jpbelon.fincore.service;

import com.jpbelon.fincore.domain.Role;
import com.jpbelon.fincore.domain.User;
import com.jpbelon.fincore.exception.DuplicateEmailException;
import com.jpbelon.fincore.exception.InvalidCredentialsException;
import com.jpbelon.fincore.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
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

    public String login(
            String email,
            String password
    ) {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(
                        InvalidCredentialsException::new
                );

        boolean passwordMatches =
                passwordEncoder.matches(
                        password,
                        user.getPassword()
                );

        if (!passwordMatches) {
            throw new InvalidCredentialsException();
        }

        return jwtService.generateToken(user);
    }
}