package com.example.joinbackend.domain.member;

import java.util.regex.Pattern;

public record Email(String email) {

    // 이메일 도메인의 최소/최대 길이
    private static final int MIN_DOMAIN_LENGTH = 2;
    private static final int MAX_DOMAIN_LENGTH = 7;

    // 이메일 형식 검증을 위한 정규식
    private static final Pattern EMAIL_VALIDATION_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*" +  // local-part
                    "@" +                                              // @ 기호
                    "(?:[a-zA-Z0-9-]+\\.)+" +                         // 서브도메인
                    "[a-zA-Z]{" + MIN_DOMAIN_LENGTH + "," + MAX_DOMAIN_LENGTH + "}$"  // 최상위 도메인
    );

    public Email {
        if (!EMAIL_VALIDATION_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("이메일 형식이 바르지 않습니다: " + email);
        }
    }
}