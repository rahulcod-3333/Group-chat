package com.example.group_chat.auth.controller;

import com.example.group_chat.auth.dto.*;
import com.example.group_chat.auth.service.AuthService;
import com.example.group_chat.exception.ApiResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;


@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<UserDto>> signup(@RequestBody SignUpRequest request){
        UserDto user = authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(user));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequest loginRequest , HttpServletResponse response){
        AuthTokenPair tokenPair = authService.login(loginRequest);
        addRefreshCookie(response ,tokenPair.getRefreshToken() );

        return ResponseEntity.ok(new LoginResponseDto(tokenPair.getAccessToken()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDto> refresh(
            @CookieValue(name = "refreshToken" , required = false)String refreshToken, HttpServletResponse response
    ) throws Exception {

        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token cookie is missing"
            );
        }
        AuthTokenPair tokenPair = authService.getRefreshToken(refreshToken);
        addRefreshCookie(response, tokenPair.getRefreshToken());
        return ResponseEntity.ok(new LoginResponseDto(tokenPair.getAccessToken()));
    }

    private void addRefreshCookie(HttpServletResponse response, String refreshToken){

        Cookie cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/api/v1/auth");
        cookie.setMaxAge(30 * 24 * 60 * 60);
        cookie.setAttribute("SameSite", "Lax");

        response.addCookie(cookie);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @CookieValue(
                    name = "refreshToken",
                    required = false
            ) String refreshToken,
            HttpServletResponse response
    ){

        if (refreshToken != null && !refreshToken.isBlank()) {
            authService.logout(refreshToken);
        }
        Cookie cookie = new Cookie("refreshToken", "");
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/api/v1/auth");
        cookie.setMaxAge(0);
        cookie.setAttribute("SameSite", "Lax");

        response.addCookie(cookie);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

}
