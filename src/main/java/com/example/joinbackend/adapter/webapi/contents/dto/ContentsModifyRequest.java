package com.example.joinbackend.adapter.webapi.contents.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(toBuilder = true)
public class ContentsModifyRequest {

    private String title;
    private String content;
    private Long memberId;
}
