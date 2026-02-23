package com.example.joinbackend.application.member.service;

import com.example.joinbackend.adapter.webapi.member.dto.MemberModifyRequest;
import com.example.joinbackend.adapter.webapi.member.dto.MemberResponse;
import com.example.joinbackend.adapter.webapi.member.dto.MemberSearchRequest;
import com.example.joinbackend.application.member.provided.MemberRegister;
import com.example.joinbackend.application.member.reqired.JooqMemberRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.example.joinbackend.domain.member.Email;
import com.example.joinbackend.domain.member.Member;
import com.example.joinbackend.adapter.webapi.member.dto.MemberRegisterRequest;
import com.example.joinbackend.application.member.reqired.MemberRepository;
import com.example.joinbackend.adapter.handler.exception.DuplicateException;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MemberService implements MemberRegister {

    private final MemberRepository memberRepository;
    private final JooqMemberRepository jooqMemberRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<MemberResponse> findMemberListByCondition(MemberSearchRequest request) {
        return jooqMemberRepository.findMemberListByCondition(request);
    }

    @Override
    public Member findById(long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("조회 된 회원정보가 없습니다."));
    }

    @Override
    public Optional<Member> findByName(String name) {
        return memberRepository.findByName(name);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor={Exception.class})
    public Member register(MemberRegisterRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("요청이 비어있습니다.");
        }

        checkDuplicateEmail(request.getEmail());

        request = request.encryptPassword(request, passwordEncoder.encode(request.getPassword()));
        Member member = Member.register(request);

        return memberRepository.save(member);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor={Exception.class})
    public Member update(MemberModifyRequest request) {
        Member member = this.findById(request.getId());

        request = request.encryptPassword(request, passwordEncoder.encode(request.getPassword()));
        member.updateProfile(request);
        return memberRepository.save(member);
    }

    private void checkDuplicateEmail(String emailStr) {
        Email email = new Email(emailStr); // validates format
        if (memberRepository.findByEmail(email).isPresent()) {
            throw new DuplicateException("이미 존재하는 이메일입니다: " + emailStr);
        }
    }
}
