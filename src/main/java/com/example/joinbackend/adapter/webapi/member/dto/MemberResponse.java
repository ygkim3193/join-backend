package com.example.joinbackend.adapter.webapi.member.dto;

import java.beans.ConstructorProperties;
import java.time.LocalDateTime;
import java.util.List;

import com.example.joinbackend.domain.member.Member;
import com.example.joinbackend.domain.member.constants.Role;

public record MemberResponse(Long id
        , String name
        , String email
        , String password
        , Role role
        , LocalDateTime createdAt) {

    @ConstructorProperties({"id", "name", "email", "password", "role", "createdAt"})
    public MemberResponse {
    }

    public static MemberResponse of(Member member) {
        String email = member.getEmail() == null ? null : member.getEmail().email();
        return new MemberResponse(member.getId()
                , member.getName()
                , email
                , member.getPassword()
                , member.getRole()
                , member.getCreatedAt());
    }

    public static List<MemberResponse> of(List<Member> members) {
        if(members == null) {
            return List.of();
        }

        return members.stream().map(MemberResponse::of).toList();
    }
}
