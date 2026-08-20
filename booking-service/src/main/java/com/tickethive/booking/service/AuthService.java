package com.tickethive.booking.service;

import com.tickethive.booking.domain.AppUser;
import com.tickethive.booking.dto.AuthResponse;
import com.tickethive.booking.dto.LoginRequest;
import com.tickethive.booking.dto.UserSummary;
import com.tickethive.booking.exception.UnauthorizedException;
import com.tickethive.booking.repo.AppUserRepository;
import com.tickethive.booking.security.AuthUser;
import com.tickethive.booking.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AppUserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        AppUser user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        AuthUser principal = new AuthUser(user.getId(), user.getEmail(), user.getDisplayName(), user.getRole().name());
        return new AuthResponse(jwtService.createToken(principal), UserSummary.from(user));
    }

    @Transactional(readOnly = true)
    public List<UserSummary> listUsers() {
        return userRepository.findAllByOrderByCreatedAtAsc().stream().map(UserSummary::from).toList();
    }
}
