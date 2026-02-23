package com.example.joinbackend.domain.member;

import java.time.LocalDateTime;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.NaturalId;

import com.example.joinbackend.adapter.webapi.member.dto.MemberRegisterRequest;
import com.example.joinbackend.adapter.webapi.member.dto.MemberModifyRequest;
import com.example.joinbackend.domain.member.constants.Role;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;


@Entity
@Getter
@ToString
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Embedded
    @NaturalId(mutable = true)
    private Email email;

    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    private LocalDateTime createdAt;

    @Builder
    private Member(String name, String email, String password, Role role) {
        this.name = name;
        this.email = new Email(email);
        this.password = password;
        this.createdAt = LocalDateTime.now();
        this.role = role;
    }

    public static Member register(MemberRegisterRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("요청이 비어있습니다.");
        } else if (StringUtils.isBlank(request.getName())) {
            throw new IllegalArgumentException("이름을 입력해주세요.");
        } else if (StringUtils.isBlank(request.getEmail())) {
            throw new IllegalArgumentException("이메일을 입력해주세요.");
        } else if (StringUtils.isBlank(request.getPassword()) || request.getPassword().length() < 6) {
            throw new IllegalArgumentException("비밀번호는 6자 이상이어야 합니다.");
        }

        return Member.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password((request.getPassword()))
                .role(request.getRole())
                .build();
    }

    public void updateProfile(MemberModifyRequest request) {
        this.name = request.getName();
        this.email = new Email(request.getEmail());
        this.password = request.getPassword();
    }
}
