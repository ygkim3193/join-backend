package com.example.joinbackend.adapter.webapi.member;

import com.example.joinbackend.adapter.webapi.member.dto.MemberModifyRequest;
import com.example.joinbackend.adapter.webapi.member.dto.MemberRegisterRequest;
import com.example.joinbackend.domain.member.constants.Role;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.restdocs.AutoConfigureRestDocs;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.payload.PayloadDocumentation.*;
import static org.springframework.restdocs.request.RequestDocumentation.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureRestDocs
class MemberApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void memberList() throws Exception {
        mockMvc.perform(get("/member/list")
                        .param("keywordType", "name")
                        .param("keyword", "호호호")
                        .characterEncoding(StandardCharsets.UTF_8.name())
                )
                .andExpect(status().isOk())
                .andDo(document("member/list"
                        , relaxedQueryParameters(
                                parameterWithName("keywordType").description("검색조건(id, name)"),
                                parameterWithName("keyword").description("검색어")
                        )
                        , responseFields(
                                fieldWithPath("status").description("상태"),
                                fieldWithPath("success").description("성공여부"),
                                fieldWithPath("message").description("메세지"),
                                fieldWithPath("data").description("결과"),
                                fieldWithPath("data[].id").description("아이디"),
                                fieldWithPath("data[].name").description("이름"),
                                fieldWithPath("data[].email").description("이메일"),
                                fieldWithPath("data[].password").description("비밀번호"),
                                fieldWithPath("data[].role").description("권한:ROLE_ADMIN,ROLE_USER"),
                                fieldWithPath("data[].createdAt").description("생성일자")
                        )));
    }

    @Test
    void memberDetail() throws Exception {
        mockMvc.perform(get("/member/detail/{id}", 1))
                .andExpect(status().isOk())
                .andDo(document("member/detail"
                        , pathParameters(parameterWithName("id").description("사용자 ID"))
                        , responseFields(
                                fieldWithPath("status").description("상태"),
                                fieldWithPath("success").description("성공여부"),
                                fieldWithPath("message").description("메세지"),
                                fieldWithPath("data.id").description("아이디"),
                                fieldWithPath("data.name").description("이름"),
                                fieldWithPath("data.email").description("이메일"),
                                fieldWithPath("data.password").description("비밀번호"),
                                fieldWithPath("data.role").description("권한:ROLE_ADMIN,ROLE_USER"),
                                fieldWithPath("data.createdAt").description("생성일자")
                        )));
    }

    @Test
    void createMember() throws Exception {

        MemberRegisterRequest request = MemberRegisterRequest.builder()
                .name("호호호")
                .email("c@b.com")
                .password("123456")
                .role(Role.ROLE_ADMIN)
                .build();

        String requestBody = new ObjectMapper().writeValueAsString(request);
        mockMvc.perform(post("/member/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andDo(document("member/create"
                        , requestFields(
                                fieldWithPath("name").description("이름"),
                                fieldWithPath("email").description("이메일"),
                                fieldWithPath("password").description("비밀번호"),
                                fieldWithPath("role").description("권한:ROLE_ADMIN,ROLE_USER")
                        )
                        , responseFields(
                                fieldWithPath("status").description("상태"),
                                fieldWithPath("success").description("성공여부"),
                                fieldWithPath("message").description("메세지"),
                                fieldWithPath("data.id").description("아이디"),
                                fieldWithPath("data.name").description("이름"),
                                fieldWithPath("data.email").description("이메일"),
                                fieldWithPath("data.password").description("비밀번호"),
                                fieldWithPath("data.role").description("권한"),
                                fieldWithPath("data.createdAt").description("생성일자")
                        )));
    }

    @Test
    void updateMember() throws Exception {
        MemberModifyRequest request = MemberModifyRequest.builder()
                .id(1L)
                .name("하하하")
                .email("b@b.com")
                .password("123456")
                .build();

        String requestBody = new ObjectMapper().writeValueAsString(request);
        mockMvc.perform(put("/member/modify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andDo(document("member/modify"
                        , requestFields(
                                fieldWithPath("id").description("아이디"),
                                fieldWithPath("name").description("이름"),
                                fieldWithPath("email").description("이메일"),
                                fieldWithPath("password").description("비밀번호")
                        )
                        , responseFields(
                                fieldWithPath("status").description("상태"),
                                fieldWithPath("success").description("성공여부"),
                                fieldWithPath("message").description("메세지"),
                                fieldWithPath("data.id").description("아이디"),
                                fieldWithPath("data.name").description("이름"),
                                fieldWithPath("data.email").description("이메일"),
                                fieldWithPath("data.password").description("비밀번호"),
                                fieldWithPath("data.role").description("권한:ROLE_ADMIN,ROLE_USER"),
                                fieldWithPath("data.createdAt").description("생성일자")
                        )));
    }
}