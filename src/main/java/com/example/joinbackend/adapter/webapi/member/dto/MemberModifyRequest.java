package com.example.joinbackend.adapter.webapi.member.dto;

import jakarta.validation.constraints.Email;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(toBuilder = true)
public class MemberModifyRequest {

    private Long id;
    private String name;
    @Email private String email;
    private String password;

    public MemberModifyRequest encryptPassword(MemberModifyRequest request
            , String password) {

       return request.toBuilder()
               .password(password)
               .build();
    }
}
