package com.example.joinbackend.adapter.security;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.example.joinbackend.application.member.reqired.MemberRepository;
import com.example.joinbackend.domain.member.Member;
import com.example.joinbackend.domain.member.constants.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final MemberRepository memberRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Member member = memberRepository.findById(Long.valueOf(username))
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found: " + username)
                );

        Set<GrantedAuthority> authorities = Stream.of(Role.values())
                .map(role -> new SimpleGrantedAuthority(member.getRole().name()))
                .collect(Collectors.toSet());

        return new org.springframework.security.core.userdetails.User(
                member.getId().toString(),
                member.getPassword(),
                authorities
        );
    }
}