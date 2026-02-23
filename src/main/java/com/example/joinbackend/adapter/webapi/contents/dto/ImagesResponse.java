package com.example.joinbackend.adapter.webapi.contents.dto;

import com.example.joinbackend.domain.contents.Images;

import java.beans.ConstructorProperties;
import java.time.LocalDateTime;
import java.util.List;

public record ImagesResponse(Long seq
        , String originalFileName
        , String accessFileName
        , LocalDateTime createdAt) {

    @ConstructorProperties({"seq", "originalFileName", "accessFileName", "createdAt"})
    public ImagesResponse {
    }

    public static ImagesResponse of(Images image) {
        return new ImagesResponse(image.getSeq()
                , image.getOriginalFileName()
                , image.getAccessFileName()
                , image.getCreatedAt());
    }

    public static List<ImagesResponse> of(List<Images> images) {
        if(images == null) {
            return List.of();
        }

        return images.stream().map(ImagesResponse::of).toList();
    }
}
