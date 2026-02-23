package com.example.joinbackend.domain.auth;

import com.example.joinbackend.domain.member.Member;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Token {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seq;

    @OneToOne
    @JoinColumn(name = "member_id")
    private Member member;

    @Column(nullable = false, unique = true)
    private String refreshToken;

    @Column(nullable = false)
    private LocalDateTime expiryDate;

    @Builder
    private Token(Member member, String refreshToken, LocalDateTime expiryDate) {
        this.member = member;
        this.refreshToken = refreshToken;
        this.expiryDate = expiryDate;
    }

    public static Token register(Member member, String refreshToken, LocalDateTime expiryDate) {
        return Token.builder()
                .member(member)
                .refreshToken(refreshToken)
                .expiryDate(expiryDate)
                .build();
    }

    public void refresh(String refreshToken, LocalDateTime expiryDate) {
        this.refreshToken = refreshToken;
        this.expiryDate = expiryDate;
    }
}