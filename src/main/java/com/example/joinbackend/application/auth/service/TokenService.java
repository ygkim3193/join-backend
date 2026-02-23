package com.example.joinbackend.application.auth.service;

import com.example.joinbackend.adapter.security.JwtTokenProvider;
import com.example.joinbackend.adapter.webapi.auth.dto.JwtResponse;
import com.example.joinbackend.adapter.webapi.auth.dto.LoginRequest;
import com.example.joinbackend.application.auth.provided.TokenRegister;
import com.example.joinbackend.application.auth.reqired.TokenRepository;
import com.example.joinbackend.application.member.service.MemberService;
import com.example.joinbackend.domain.auth.Token;
import com.example.joinbackend.domain.member.Member;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRED, rollbackFor={Exception.class})
public class TokenService implements TokenRegister {

    @Value("${jwt.refresh.expiration}")
    private long refreshTokenValidityMs;

    private final EntityManager em;

    private final UserDetailsService userDetailsService;

    private final MemberService memberService;

    private final AuthenticationManager authenticationManager;

    private final JwtTokenProvider tokenProvider;

    private final TokenRepository tokenRepository;

    @Override
    public Token findByRefreshToken(String refreshToken) {
        if(!StringUtils.hasText(refreshToken)) {
            throw new IllegalArgumentException("재발급 토튼값이 없습니다.");
        }

        return tokenRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new IllegalArgumentException("토큰 정보가 없습니다."));
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = {Exception.class})
    public JwtResponse register(LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String accessToken = tokenProvider.createAccessToken(userDetails.getUsername(), userDetails.getAuthorities());

        Member member = memberService.findById(Long.parseLong(userDetails.getUsername()));

        // 기존 토큰 있으면 제거 → 재사용 방지
        tokenRepository.findByMember(member)
                .ifPresent(token -> {
                    tokenRepository.delete(token);
                    em.flush();
                });

        Token newToken = Token.register(member
                , UUID.randomUUID().toString()
                , LocalDateTime.now().plus(refreshTokenValidityMs, ChronoUnit.MILLIS));

        tokenRepository.save(newToken);

        return JwtResponse.of(accessToken, newToken.getRefreshToken());
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = {Exception.class})
    public JwtResponse refresh(String refreshToken) {

        Token token = this.findByRefreshToken(refreshToken);

        UserDetails userDetails = userDetailsService.loadUserByUsername(token.getMember().getId().toString());

        String accessToken = tokenProvider.createAccessToken(userDetails.getUsername(), userDetails.getAuthorities());

        token.refresh(UUID.randomUUID().toString()
                , LocalDateTime.now().plus(refreshTokenValidityMs, ChronoUnit.MILLIS));

        return JwtResponse.of(accessToken, token.getRefreshToken());
    }

    @Override
    public void deleteByUser(String refreshToken) {
        Token token = this.findByRefreshToken(refreshToken);
        tokenRepository.deleteByMember(token.getMember());
    }
}
