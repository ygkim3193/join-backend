package com.example.joinbackend.application.member.reqired;

import com.example.joinbackend.adapter.webapi.member.dto.MemberResponse;
import com.example.joinbackend.adapter.webapi.member.dto.MemberSearchRequest;
import lombok.RequiredArgsConstructor;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

import static com.example.joinbackend.jooq.public_.Tables.MEMBERS;
import static org.jooq.impl.DSL.noCondition;


@Repository
@RequiredArgsConstructor
public class JooqMemberRepository {

    private final DSLContext dslContext;

    public List<MemberResponse> findMemberListByCondition(MemberSearchRequest request){

        return dslContext.select(
                        MEMBERS.ID,
                        MEMBERS.NAME,
                        MEMBERS.PASSWORD,
                        MEMBERS.EMAIL,
                        MEMBERS.ROLE,
                        MEMBERS.CREATED_AT
                )
                .from(MEMBERS)
                .where(this.findMemberListCondition(request))
                .fetchInto(MemberResponse.class);
    }

    private Condition findMemberListCondition(MemberSearchRequest request) {
        Condition condition = noCondition();

        if(StringUtils.hasText(request.keywordType()) && StringUtils.hasText(request.keyword())) {
            String keywordType = StringUtils.trimAllWhitespace(request.keywordType());
            String keyword = StringUtils.trimAllWhitespace(request.keyword());

            condition = switch (keywordType) {
                case "id" -> condition.and(MEMBERS.ID.like("%" + keyword + "%"));
                case "name" -> condition.and(MEMBERS.NAME.like("%" + keyword + "%"));
                default -> condition;
            };
        }

        return condition;
    }
}
