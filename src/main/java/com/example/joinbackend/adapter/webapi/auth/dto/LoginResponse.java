package com.example.joinbackend.adapter.webapi.auth.dto;

import com.example.joinbackend.domain.member.constants.Role;

public record LoginResponse(String id
        , String username
        , Role role) {
}
