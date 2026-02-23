package com.example.joinbackend.application.contens.reqired;

import com.example.joinbackend.adapter.webapi.contents.dto.ContentsResponse;
import com.example.joinbackend.adapter.webapi.contents.dto.ContentsSearchRequest;
import com.example.joinbackend.adapter.webapi.contents.dto.ImagesResponse;
import com.example.joinbackend.adapter.webapi.member.dto.MemberInfo;
import lombok.RequiredArgsConstructor;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.example.joinbackend.jooq.public_.Tables.*;
import static org.jooq.impl.DSL.*;


@Repository
@RequiredArgsConstructor
public class JooqContentsRepository {

    private final DSLContext dslContext;

    public List<ContentsResponse> findContentsListByCondition(ContentsSearchRequest request){

        return dslContext.select(
                        CONTENTS.SEQ,
                        CONTENTS.TITLE,
                        CONTENTS.CONTENT,
                        CONTENTS.MEMBER_ID,
                        row(
                                MEMBERS.ID,
                                MEMBERS.NAME
                        ).mapping(MemberInfo::new).as("member"),
                        CONTENTS.CREATED_AT
                )
                .from(CONTENTS)
                .innerJoin(MEMBERS).on(CONTENTS.MEMBER_ID.eq(MEMBERS.ID))
                .where(this.findContentsListCondition(request))
                .fetchInto(ContentsResponse.class);
    }

    private Condition findContentsListCondition(ContentsSearchRequest request) {
        Condition condition = noCondition();

        if(StringUtils.hasText(request.keywordType()) && StringUtils.hasText(request.keyword())) {
            String keywordType = StringUtils.trimAllWhitespace(request.keywordType());
            String keyword = StringUtils.trimAllWhitespace(request.keyword());

            condition = switch (keywordType) {
                case "name" -> condition.and(MEMBERS.NAME.like("%" + keyword + "%"));
                case "title" -> condition.and(CONTENTS.TITLE.like("%" + keyword + "%"));
                default -> condition;
            };
        }

        return condition;
    }
}
