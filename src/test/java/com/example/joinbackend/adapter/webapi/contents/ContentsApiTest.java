package com.example.joinbackend.adapter.webapi.contents;

import com.example.joinbackend.adapter.webapi.contents.dto.ContentsModifyRequest;
import com.example.joinbackend.adapter.webapi.contents.dto.ContentsRegisterRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.restdocs.AutoConfigureRestDocs;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.payload.PayloadDocumentation.*;
import static org.springframework.restdocs.request.RequestDocumentation.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureRestDocs
class ContentsApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contentsList() throws Exception {
        mockMvc.perform(get("/contents/list")
                        .param("keywordType", "name")
                        .param("keyword", "호호호")
                        .characterEncoding(StandardCharsets.UTF_8.name())
                )
                .andExpect(status().isOk())
                .andDo(document("contents/list"
                        , relaxedQueryParameters(
                                parameterWithName("keywordType").description("검색조건(name, title)"),
                                parameterWithName("keyword").description("검색어")
                        )
                        , responseFields(
                                fieldWithPath("status").description("상태"),
                                fieldWithPath("success").description("성공여부"),
                                fieldWithPath("message").description("메세지"),
                                fieldWithPath("data").description("결과"),
                                fieldWithPath("data[].seq").description("일련번호"),
                                fieldWithPath("data[].title").description("제목"),
                                fieldWithPath("data[].content").description("내용"),
                                fieldWithPath("data[].member.id").description("회원아이디"),
                                fieldWithPath("data[].member.name").description("회원이름"),
                                fieldWithPath("data[].images").description("이미지 목록"),
                                fieldWithPath("data[].createdAt").description("생성일자")
                        )));
    }

    @Test
    void contentsDetail() throws Exception {
        mockMvc.perform(get("/contents/{contentsSeq}", 1))
                .andExpect(status().isOk())
                .andDo(document("contents/detail"
                        , pathParameters(parameterWithName("contentsSeq").description("컨텐츠 일련번호"))
                        , responseFields(
                                fieldWithPath("status").description("상태"),
                                fieldWithPath("success").description("성공여부"),
                                fieldWithPath("message").description("메세지"),
                                fieldWithPath("data").description("결과"),
                                fieldWithPath("data.seq").description("일련번호"),
                                fieldWithPath("data.title").description("제목"),
                                fieldWithPath("data.content").description("내용"),
                                fieldWithPath("data.member.id").description("회원아이디"),
                                fieldWithPath("data.member.name").description("회원이름"),
                                fieldWithPath("data.images[].seq").description("이미지 일련번호"),
                                fieldWithPath("data.images[].originalFileName").description("이미지 원본파일명"),
                                fieldWithPath("data.images[].accessFileName").description("이미지 접근파일명"),
                                fieldWithPath("data.images[].createdAt").description("이미지 등록날짜"),
                                fieldWithPath("data.createdAt").description("생성일자")
                        )));
    }

    @Test
    void createContents() throws Exception {

        MockMultipartFile mockFile1 = new MockMultipartFile(
                "images",
                "test-image1.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "file content 1".getBytes(StandardCharsets.UTF_8)
        );

        MockMultipartFile mockFile2 = new MockMultipartFile(
                "images",
                "test-image2.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "file content 2".getBytes(StandardCharsets.UTF_8)
        );

        ContentsRegisterRequest request = ContentsRegisterRequest.builder()
                .memberId(1L)
                .title("제목")
                .content("내용")
                .build();

        MockMultipartFile dataPart = new MockMultipartFile(
                "data", // **@RequestPart("data")와 일치하는 이름**
                null, // 파일이 아니므로 originalFilename은 null
                MediaType.APPLICATION_JSON_VALUE, // Content Type은 JSON
                new ObjectMapper().writeValueAsString(request).getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/contents/create")
                        .file(dataPart)
                        .file(mockFile1)
                        .file(mockFile2)
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isCreated())
                .andDo(document("/contents/create"
                        , requestParts(
                                partWithName("data").description("컨텐츠 내용"),
                                partWithName("images").description("업로드 이미지")
                        )
                        , requestPartFields("data",
                                fieldWithPath("title").description("제목"),
                                fieldWithPath("content").description("내용"),
                                fieldWithPath("memberId").description("회원아이디")
                        )
                        , responseFields(
                                fieldWithPath("status").description("상태"),
                                fieldWithPath("success").description("성공여부"),
                                fieldWithPath("message").description("메세지"),
                                fieldWithPath("data.seq").description("일련번호"),
                                fieldWithPath("data.title").description("제목"),
                                fieldWithPath("data.content").description("내용"),
                                fieldWithPath("data.member.id").description("등록자 아이디"),
                                fieldWithPath("data.member.name").description("등록자"),
                                fieldWithPath("data.images[].seq").description("이미지 일련번호"),
                                fieldWithPath("data.images[].originalFileName").description("이미지 원본파일명"),
                                fieldWithPath("data.images[].accessFileName").description("이미지 접근파일명"),
                                fieldWithPath("data.images[].createdAt").description("이미지 등록날짜"),
                                fieldWithPath("data.createdAt").description("생성일자")
                        )));
    }

    @Test
    void modifyContents() throws Exception {

        /*MockMultipartFile mockFile1 = new MockMultipartFile(
                "images", (byte[]) null
        );*/

        MockMultipartFile mockFile1 = new MockMultipartFile(
                "images",
                "test-image1.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "file content 1".getBytes(StandardCharsets.UTF_8)
        );

        MockMultipartFile mockFile2 = new MockMultipartFile(
                "images",
                "test-image4.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "file content 4".getBytes(StandardCharsets.UTF_8)
        );

        MockMultipartFile mockFile3 = new MockMultipartFile(
                "images",
                "test-image3.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "file content 3".getBytes(StandardCharsets.UTF_8)
        );

        ContentsModifyRequest request = ContentsModifyRequest.builder()
                .title("제목")
                .content("내용")
                .memberId(1L)
                .build();

        MockMultipartFile dataPart = new MockMultipartFile(
                "data", // **@RequestPart("data")와 일치하는 이름**
                null, // 파일이 아니므로 originalFilename은 null
                MediaType.APPLICATION_JSON_VALUE, // Content Type은 JSON
                new ObjectMapper().writeValueAsString(request).getBytes(StandardCharsets.UTF_8)
        );

        List<String> imageSeqArr = new ArrayList<>();
        imageSeqArr.add("");
        imageSeqArr.add("2");
        imageSeqArr.add("");

        MockMultipartFile imageSeqPart = new MockMultipartFile(
                "imageSeqArr", // **@RequestPart("data")와 일치하는 이름**
                null, // 파일이 아니므로 originalFilename은 null
                MediaType.APPLICATION_JSON_VALUE, // Content Type은 JSON
                new ObjectMapper().writeValueAsString(imageSeqArr).getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/contents/{contentsSeq}", 1L)
                        .file(dataPart)
                        .file(imageSeqPart)
                        .file(mockFile1)
                        .file(mockFile2)
                        .file(mockFile3)
                        .with(mockRequest -> {
                            mockRequest.setMethod("PATCH");
                            return mockRequest;
                        })
                        .contentType(MediaType.MULTIPART_FORM_DATA))
                .andExpect(status().isCreated())
                .andDo(document("/contents/modify"
                        , pathParameters(parameterWithName("contentsSeq").description("컨텐츠 일련번호"))
                        , requestParts(
                                partWithName("data").description("컨텐츠 내용"),
                                partWithName("imageSeqArr").description("이미지 일련번호 목록"),
                                partWithName("images").description("업로드 이미지")
                        )
                        , requestPartFields("data",
                                fieldWithPath("title").description("제목"),
                                fieldWithPath("content").description("내용"),
                                fieldWithPath("memberId").description("회원아이디")
                        )
                        , responseFields(
                                fieldWithPath("status").description("상태"),
                                fieldWithPath("success").description("성공여부"),
                                fieldWithPath("message").description("메세지"),
                                fieldWithPath("data").description("결과"),
                                fieldWithPath("data.seq").description("일련번호"),
                                fieldWithPath("data.title").description("제목"),
                                fieldWithPath("data.content").description("내용"),
                                fieldWithPath("data.member.id").description("회원아이디"),
                                fieldWithPath("data.member.name").description("회원이름"),
                                fieldWithPath("data.images[].seq").description("이미지 일련번호"),
                                fieldWithPath("data.images[].originalFileName").description("이미지 원본파일명"),
                                fieldWithPath("data.images[].accessFileName").description("이미지 접근파일명"),
                                fieldWithPath("data.images[].createdAt").description("이미지 등록날짜"),
                                fieldWithPath("data.createdAt").description("생성일자")
                        )));
    }

    @Test
    void deleteContents() throws Exception {

        mockMvc.perform(delete("/contents/{contentsSeq}", 1L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent())
                .andDo(document("/contents/delete"
                        , pathParameters(parameterWithName("contentsSeq").description("컨텐츠 일련번호"))
                        , responseFields(
                                fieldWithPath("status").description("상태"),
                                fieldWithPath("success").description("성공여부"),
                                fieldWithPath("message").description("메세지"),
                                fieldWithPath("data").description("데이터")
                        )));
    }
}