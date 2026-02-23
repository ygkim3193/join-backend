package com.example.joinbackend.application.auth.reqired;

import com.example.joinbackend.domain.auth.Token;
import com.example.joinbackend.domain.member.Member;
import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface TokenRepository extends Repository<Token, Long> {

    Optional<Token> findByRefreshToken(String refreshToken);

    Optional<Token> findByMember(Member member);

    Token save(Token token);

    void deleteByMember(Member member);

    void delete(Token token);
}
