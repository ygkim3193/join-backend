package com.example.joinbackend.adapter.webapi.contents.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ContentsRegisterRequest {

    private Long memberId;
    private String title;
    private String content;
}