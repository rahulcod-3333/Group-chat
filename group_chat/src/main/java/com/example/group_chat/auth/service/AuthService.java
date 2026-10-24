package com.example.group_chat.auth.service;


import com.example.group_chat.auth.dto.*;
import com.example.group_chat.enums.GlobalRole;
import com.example.group_chat.enums.UserStatus;
import com.example.group_chat.friend.graph.UserGraphNode;
import com.example.group_chat.friend.repo.UserGraphRepo;
import com.example.group_chat.security.JwtService;
import com.example.group_chat.user.entity.RefreshToken;
import com.example.group_chat.user.entity.User;
import com.example.group_chat.user.repo.RefreshTokenRepo;
import com.example.group_chat.user.repo.UserRepository;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.neo4j.driver.AuthToken;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Set;

@RequiredArgsConstructor
@Service
public class AuthService {

private final UserRepository userRepository;
private final PasswordEncoder passwordEncoder;
private final UserGraphRepo userGraphRepo;
private final ModelMapper modelMapper;
private final AuthenticationManager authenticationManager;
private final JwtService jwtService;
private final RefreshTokenRepo refreshTokenRepo;

    public UserDto signup(SignUpRequest request) {
        String email = request.getEmail();
        if(userRepository.existsByEmail(email)){
           throw new ResponseStatusException(HttpStatus.CONFLICT , "An account with this email is already exist");
        }
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(new HashSet<>(Set.of(GlobalRole.USER)))
                .status(UserStatus.OFFLINE)
                .build();

        User saveduser = userRepository.save(user);
        UserGraphNode graphNode = UserGraphNode.builder()
                .name(saveduser.getName())
                .userId(saveduser.getId())
                .build();

        userGraphRepo.save(graphNode);
        return modelMapper.map(saveduser , UserDto.class);

    }

    @Transactional
    public AuthTokenPair login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                   new UsernamePasswordAuthenticationToken(loginRequest.getEmail() , loginRequest.getPassword())
        );
        User user = (User) authentication.getPrincipal();
        return issueTokenPair(user);
    }


    private AuthTokenPair issueTokenPair(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        RefreshToken storeToken = RefreshToken.builder()
                .tokenHash(sha256(refreshToken))
                .user(user)
                .expiresAt(
                        jwtService.getExpiration(refreshToken)
                                .toInstant()
                                .atOffset(ZoneOffset.UTC)
                                .toLocalDateTime()
                )
                .revoked(false)
                .build();

        refreshTokenRepo.save(storeToken);

        return new AuthTokenPair(accessToken , refreshToken);
    }

    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }

    @Transactional
    public AuthTokenPair getRefreshToken(String refreshTokenRequest) throws Exception {
        Claims claims = jwtService.extractClaims(refreshTokenRequest);

        if (!"refresh".equals(claims.get("type", String.class))) {
            throw invalidRefreshToken();
        }

        Long userId = jwtService.getUserIdFromClaims(claims);
        String tokenHash = sha256(refreshTokenRequest);

        RefreshToken storedToken = refreshTokenRepo
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(this::invalidRefreshToken);

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        if (storedToken.isRevoked()
                || !storedToken.getUser().getId().equals(userId)
                || !storedToken.getExpiresAt().isAfter(now)) {
            throw invalidRefreshToken();
        }

        storedToken.setRevoked(true);
        refreshTokenRepo.save(storedToken);

        return issueTokenPair(storedToken.getUser());
    }


    private ResponseStatusException invalidRefreshToken() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid, expired, or revoked refresh token"
        );
    }
    @Transactional
    public void logout(String refreshToken) {
        Claims claims = jwtService.extractClaims(refreshToken);

        if (!"refresh".equals(claims.get("type", String.class))) {
            throw invalidRefreshToken();
        }

        Long userId = jwtService.getUserIdFromClaims(claims);
        String tokenHash = sha256(refreshToken);

        refreshTokenRepo.findByTokenHashForUpdate(tokenHash)
                .ifPresent(storedToken -> {
                    if (storedToken.getUser().getId().equals(userId)) {
                        storedToken.setRevoked(true);
                        refreshTokenRepo.save(storedToken);
                    }
                });
    }
}
