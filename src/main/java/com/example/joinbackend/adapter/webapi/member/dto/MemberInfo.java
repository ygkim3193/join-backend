package com.example.joinbackend.adapter.webapi.member.dto;

import com.example.joinbackend.domain.member.Member;

public record MemberInfo(Long id
        , String name) {

    public static MemberInfo from(Member member) {
        return new MemberInfo(member.getId()
                , member.getName());
    }
}
