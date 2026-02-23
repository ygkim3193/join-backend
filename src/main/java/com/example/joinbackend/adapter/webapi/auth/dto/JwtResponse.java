package com.example.joinbackend.adapter.webapi.auth.dto;


public record JwtResponse(String accessToken
        , String refreshToken
        , String tokenType ) {

    public static JwtResponse of(String accessToken, String refreshToken) {
        return new JwtResponse(accessToken, refreshToken, "Bearer");
    }
}
