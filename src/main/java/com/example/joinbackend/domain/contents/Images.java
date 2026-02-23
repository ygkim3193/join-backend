package com.example.joinbackend.domain.contents;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Images {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seq;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contents_seq")
    private Contents contents;

    private String originalFileName;

    private String accessFileName;

    private LocalDateTime createdAt;

    @Builder
    private Images(Contents contents
            , String originalFileName
            , String accessFileName) {

        this.contents = contents;
        if (this.contents != null) {
            this.contents.getImages().add(this);
        }

        this.originalFileName = originalFileName;
        this.accessFileName = accessFileName;
        this.createdAt = LocalDateTime.now();
    }

    public static Images register(Contents contents
            , String originalFileName
            , String accessFileName) {

        return Images.builder()
                .contents(contents)
                .originalFileName(originalFileName)
                .accessFileName(accessFileName)
                .build();
    }

    public void updateImage(String originalFileName
            , String accessFileName) {

        this.originalFileName = originalFileName;
        this.accessFileName = accessFileName;
    }
}