package com.example.joinbackend.adapter.webapi.contents.dto;

import com.example.joinbackend.adapter.webapi.member.dto.MemberInfo;
import com.example.joinbackend.domain.contents.Contents;

import java.beans.ConstructorProperties;
import java.time.LocalDateTime;
import java.util.List;

public record ContentsResponse(Long seq
        , String title
        , String content
        , MemberInfo member
        , List<ImagesResponse> images
        , LocalDateTime createdAt) {

    @ConstructorProperties({"seq", "title", "content", "member", "images", "createdAt"})
    public ContentsResponse {
    }

    public static ContentsResponse of(Contents contents) {
        return new ContentsResponse(contents.getSeq()
                , contents.getTitle()
                , contents.getContent()
                , MemberInfo.from(contents.getMember())
                , ImagesResponse.of(contents.getImages())
                , contents.getCreatedAt());
    }

    public static List<ContentsResponse> of(List<Contents> contents) {
        if(contents == null) {
            return List.of();
        }

        return contents.stream().map(ContentsResponse::of).toList();
    }
}
