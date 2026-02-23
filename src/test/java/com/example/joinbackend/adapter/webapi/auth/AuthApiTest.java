package com.example.joinbackend.adapter.webapi.auth;

import com.example.joinbackend.adapter.webapi.auth.dto.LoginRequest;
import com.example.joinbackend.adapter.webapi.auth.dto.TokenRefreshRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.restdocs.AutoConfigureRestDocs;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.payload.PayloadDocumentation.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureRestDocs
class AuthApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void login() throws Exception {

        LoginRequest request = new LoginRequest("1", "123456");
        
        String requestBody = new ObjectMapper().writeValueAsString(request);
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andDo(document("auth/login"
                        , requestFields(
                                fieldWithPath("username").description("아이디"),
                                fieldWithPath("password").description("비밀번호")
                        )
                        , responseFields(
                                fieldWithPath("status").description("상태"),
                                fieldWithPath("success").description("성공여부"),
                                fieldWithPath("message").description("메세지"),
                                fieldWithPath("data.accessToken").description("accessToken"),
                                fieldWithPath("data.refreshToken").description("refreshToken"),
                                fieldWithPath("data.tokenType").description("tokenType")
                        )));
    }

    @Test
    void refresh() throws Exception {

        TokenRefreshRequest request = new TokenRefreshRequest("360c1e9b-f442-4ccf-be36-ed15fa536aaa");

        String requestBody = new ObjectMapper().writeValueAsString(request);
        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andDo(document("auth/refresh"
                        , requestFields(
                                fieldWithPath("refreshToken").description("토큰")
                        )
                        , responseFields(
                                fieldWithPath("status").description("상태"),
                                fieldWithPath("success").description("성공여부"),
                                fieldWithPath("message").description("메세지"),
                                fieldWithPath("data.accessToken").description("accessToken"),
                                fieldWithPath("data.refreshToken").description("refreshToken"),
                                fieldWithPath("data.tokenType").description("tokenType")
                        )));
    }

    @Test
    void logout() throws Exception {

        TokenRefreshRequest request = new TokenRefreshRequest("c7bf1058-88f7-44c5-a42b-dad9cc6e48a4");

        String requestBody = new ObjectMapper().writeValueAsString(request);
        mockMvc.perform(post("/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andDo(document("auth/logout"
                        , requestFields(
                                fieldWithPath("refreshToken").description("토큰")
                        )
                        , responseFields(
                                fieldWithPath("status").description("상태"),
                                fieldWithPath("success").description("성공여부"),
                                fieldWithPath("message").description("메세지"),
                                fieldWithPath("data").description("data")
                        )));
    }
}