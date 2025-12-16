package com.skillpath.app.service;

import com.skillpath.app.config.JwtService;
import com.skillpath.app.dto.AuthenticationRequest;
import com.skillpath.app.dto.AuthenticationResponse;
import com.skillpath.app.dto.RegisterRequest;
import com.skillpath.app.entity.Provider;
import com.skillpath.app.entity.Role;
import com.skillpath.app.entity.User;
import com.skillpath.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtService jwtService;
        private final AuthenticationManager authenticationManager;

        public AuthenticationResponse register(RegisterRequest request) {
                var user = User.builder()
                                .email(request.getEmail())
                                .password(passwordEncoder.encode(request.getPassword()))
                                .role(Role.USER)
                                .provider(Provider.LOCAL)
                                .build();
                userRepository.save(user);
                var jwtToken = jwtService.generateToken(Map.of("role", user.getRole().name()), user);
                return AuthenticationResponse.builder()
                                .token(jwtToken)
                                .build();
        }

        public AuthenticationResponse authenticate(AuthenticationRequest request) {
                authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                request.getEmail(),
                                                request.getPassword()));
                var user = userRepository.findByEmail(request.getEmail())
                                .orElseThrow();
                var jwtToken = jwtService.generateToken(Map.of("role", user.getRole().name()), user);
                return AuthenticationResponse.builder()
                                .token(jwtToken)
                                .build();
        }

        public String authenticateGoogle(
                        OAuth2AuthenticationToken token) {
                String email = token.getPrincipal().getAttribute("email");
                if (email == null) {
                        throw new RuntimeException("Email not found from Google provider");
                }

                User user = userRepository.findByEmail(email).orElseGet(() -> {
                        return userRepository.save(User.builder()
                                        .email(email)
                                        .password(passwordEncoder.encode("GOOGLE_AUTH_NO_PASS"))
                                        .role(Role.USER)
                                        .provider(Provider.GOOGLE)
                                        .build());
                });

                return jwtService.generateToken(Map.of("role", user.getRole().name()), user);
        }
}
