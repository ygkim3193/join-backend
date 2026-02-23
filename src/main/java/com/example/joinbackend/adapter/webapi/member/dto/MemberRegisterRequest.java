package com.example.joinbackend.adapter.webapi.member.dto;

import com.example.joinbackend.domain.member.constants.Role;
import jakarta.validation.constraints.Email;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(toBuilder = true)
public class MemberRegisterRequest {

    private String name;
    @Email private String email;
    private String password;
    private Role role;

    public MemberRegisterRequest encryptPassword(MemberRegisterRequest request
            , String password) {

       return request.toBuilder()
               .password(password)
               .build();
    }
}
