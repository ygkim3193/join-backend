package com.example.joinbackend.application.member.reqired;

import com.example.joinbackend.domain.member.Email;
import com.example.joinbackend.domain.member.Member;
import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface MemberRepository extends Repository<Member, Long> {

    Optional<Member> findById(Long id);

    Optional<Member> findByName(String name);

    Optional<Member> findByEmail(Email email);

    Member save(Member member);
}
