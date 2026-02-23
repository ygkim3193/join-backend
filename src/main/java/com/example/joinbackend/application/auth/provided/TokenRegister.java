package com.example.joinbackend.application.auth.provided;

import com.example.joinbackend.adapter.webapi.auth.dto.JwtResponse;
import com.example.joinbackend.adapter.webapi.auth.dto.LoginRequest;
import com.example.joinbackend.domain.auth.Token;

public interface TokenRegister {

    Token findByRefreshToken(String refreshToken);

    JwtResponse register(LoginRequest request);

    JwtResponse refresh(String refreshToken);

    void deleteByUser(String refreshToken);
}
