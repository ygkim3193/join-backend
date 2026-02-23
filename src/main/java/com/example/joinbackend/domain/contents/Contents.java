package com.example.joinbackend.domain.contents;

import com.example.joinbackend.adapter.webapi.contents.dto.ContentsModifyRequest;
import com.example.joinbackend.domain.member.Member;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Contents {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seq;

    private String title;

    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @OneToMany(mappedBy = "contents"
            , cascade = CascadeType.ALL
            , fetch = FetchType.LAZY)
    List<Images> images = new ArrayList<>();

    private LocalDateTime createdAt;

    @Builder
    private Contents(String title
            , String content
            , Member member) {
        this.title = title;
        this.content = content;
        this.member = member;
        this.createdAt = LocalDateTime.now();
    }

    public static Contents register(String title
            , String content
            , Member member) {

        return Contents.builder()
                .title(title)
                .content(content)
                .member(member)
                .build();
    }

    public void updateContents(ContentsModifyRequest request, Member member) {
        this.title = request.getTitle();
        this.content = request.getContent();
        this.member = member;
    }
}