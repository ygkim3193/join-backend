package com.example.joinbackend.application.member.provided;

import com.example.joinbackend.adapter.webapi.member.dto.MemberModifyRequest;
import com.example.joinbackend.adapter.webapi.member.dto.MemberResponse;
import com.example.joinbackend.adapter.webapi.member.dto.MemberSearchRequest;
import com.example.joinbackend.domain.member.Member;
import com.example.joinbackend.adapter.webapi.member.dto.MemberRegisterRequest;

import java.util.List;
import java.util.Optional;

public interface MemberRegister {

    List<MemberResponse> findMemberListByCondition(MemberSearchRequest request);

    Member findById(long id);

    Optional<Member> findByName(String name);

    Member register(MemberRegisterRequest registerRequest);

    Member update(MemberModifyRequest registerRequest);
}
