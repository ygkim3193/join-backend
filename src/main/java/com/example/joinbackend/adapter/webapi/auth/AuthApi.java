package com.example.joinbackend.adapter.webapi.auth;

import com.example.joinbackend.adapter.webapi.auth.dto.JwtResponse;
import com.example.joinbackend.adapter.webapi.auth.dto.LoginRequest;
import com.example.joinbackend.adapter.webapi.auth.dto.TokenRefreshRequest;
import com.example.joinbackend.adapter.webapi.dto.ApiResponse;
import com.example.joinbackend.application.auth.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthApi {



    private final TokenService tokenService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JwtResponse>> loginMember(@RequestBody LoginRequest dto) {

        JwtResponse token = tokenService.register(dto);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.ok(true, "성공", token));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<JwtResponse>> refresh(@RequestBody TokenRefreshRequest request) {

        JwtResponse refershToken = tokenService.refresh(request.refreshToken());

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.ok(true, "성공", refershToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logoutUser(@RequestBody TokenRefreshRequest request) {

        tokenService.deleteByUser(request.refreshToken());

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.ok(true, "Logout successful"));
    }
}
