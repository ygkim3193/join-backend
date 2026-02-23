package com.example.joinbackend.adapter.webapi.member;

import com.example.joinbackend.adapter.webapi.dto.ApiResponse;
import com.example.joinbackend.adapter.webapi.member.dto.MemberModifyRequest;
import com.example.joinbackend.adapter.webapi.member.dto.MemberRegisterRequest;
import com.example.joinbackend.adapter.webapi.member.dto.MemberResponse;
import com.example.joinbackend.adapter.webapi.member.dto.MemberSearchRequest;
import com.example.joinbackend.application.member.service.MemberService;
import com.example.joinbackend.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/member")
public class MemberApi {

    private final MemberService memberService;

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<MemberResponse>>> listMembers(MemberSearchRequest request) {
        List<MemberResponse> memberList = memberService.findMemberListByCondition(request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.ok(true, "성공", memberList));
    }

    @GetMapping("/detail/{id}")
    public ResponseEntity<ApiResponse<MemberResponse>> member(@PathVariable("id") String id) {
        Member member = memberService.findById(Long.parseLong(id));
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.ok(true, "성공",
                        MemberResponse.of(member)));
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<MemberResponse>> createMember(@RequestBody MemberRegisterRequest request) {
        Member saved = memberService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(true, "성공", MemberResponse.of(saved)));
    }

    @PutMapping("/modify")
    public ResponseEntity<ApiResponse<MemberResponse>> modifyMember(@RequestBody MemberModifyRequest request) {
        Member modify = memberService.update(request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.ok(true, "성공", MemberResponse.of(modify)));
    }
}
