package com.bridgepointsocialservices.bps_backend.service.auth;

import com.bridgepointsocialservices.bps_backend.config.JwtService;
import com.bridgepointsocialservices.bps_backend.domain.user.Token;
import com.bridgepointsocialservices.bps_backend.domain.user.TokenType;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.dto.auth.AuthenticationRequest;
import com.bridgepointsocialservices.bps_backend.dto.auth.AuthenticationResponse;
import com.bridgepointsocialservices.bps_backend.dto.auth.RegisterRequest;
import com.bridgepointsocialservices.bps_backend.exception.UserAlreadyExistsException;
import com.bridgepointsocialservices.bps_backend.repository.TokenRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    
    public AuthenticationResponse register(RegisterRequest request) {        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("User with email " + request.getEmail() + " already exists");
        }
          // Create user with encoded password
        var user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .isAdmin(false)
                .metadata(new HashMap<>())  // Initialize with empty map - object string
                .build();
        
        var savedUser = userRepository.save(user);
        
        // Add user claims to JWT
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("firstName", user.getFirstName());
        extraClaims.put("lastName", user.getLastName());
        extraClaims.put("isAdmin", user.isAdmin());
        
        var jwtToken = jwtService.generateToken(extraClaims, user);
        var refreshToken = jwtService.generateRefreshToken(user);
        
        // Save the token
        saveUserToken(savedUser, jwtToken);
        
        return AuthenticationResponse.builder()
                .accessToken(jwtToken)
                .refreshToken(refreshToken)
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .firstName(savedUser.getFirstName())
                .lastName(savedUser.getLastName())
                .isAdmin(savedUser.isAdmin())
                .build();
    }
    
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow();
        
        // Add user claims to JWT
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("firstName", user.getFirstName());
        extraClaims.put("lastName", user.getLastName());
        extraClaims.put("isAdmin", user.isAdmin());
        
        var jwtToken = jwtService.generateToken(extraClaims, user);
        var refreshToken = jwtService.generateRefreshToken(user);
        
        // Revoke all existing tokens for this user
        revokeAllUserTokens(user);
        
        // Save the new token
        saveUserToken(user, jwtToken);
        
        return AuthenticationResponse.builder()
                .accessToken(jwtToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .isAdmin(user.isAdmin())
                .build();
    }
    
    private void saveUserToken(User user, String jwtToken) {
        // Calculate expiration date based on JWT expiration
        Instant expiresAt = Instant.now().plus(24, ChronoUnit.HOURS); // 24 hour expiration

        var token = Token.builder()
                .user(user)
                .token(jwtToken)
                .tokenType(TokenType.BEARER)
                .expired(false)
                .revoked(false)
                .expiresAt(expiresAt)
                .build();
                
        tokenRepository.save(token);
    }
    
    private void revokeAllUserTokens(User user) {
        var validUserTokens = tokenRepository.findAllValidTokensByUser(user.getId());
        if (validUserTokens.isEmpty()) {
            return;
        }
        
        validUserTokens.forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });
        
        tokenRepository.saveAll(validUserTokens);
    }
    
    public void refreshToken(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        final String refreshToken;
        final String userEmail;
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return;
        }
        
        refreshToken = authHeader.substring(7);
        userEmail = jwtService.extractUsername(refreshToken);
        
        if (userEmail != null) {
            var user = userRepository.findByEmail(userEmail)
                    .orElseThrow();
                    
            if (jwtService.isTokenValid(refreshToken, user)) {
                // Add user claims to JWT
                Map<String, Object> extraClaims = new HashMap<>();
                extraClaims.put("firstName", user.getFirstName());
                extraClaims.put("lastName", user.getLastName());
                extraClaims.put("isAdmin", user.isAdmin());
                
                var accessToken = jwtService.generateToken(extraClaims, user);
                
                // Revoke all existing tokens
                revokeAllUserTokens(user);
                
                // Save the new token
                saveUserToken(user, accessToken);
                
                var authResponse = AuthenticationResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .userId(user.getId())
                        .email(user.getEmail())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .isAdmin(user.isAdmin())
                        .build();
                        
                new ObjectMapper().writeValue(response.getOutputStream(), authResponse);
            }
        }
    }
}
