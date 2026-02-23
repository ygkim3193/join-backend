package com.example.joinbackend.adapter.webapi.contents;

import com.example.joinbackend.adapter.webapi.contents.dto.ContentsModifyRequest;
import com.example.joinbackend.adapter.webapi.contents.dto.ContentsRegisterRequest;
import com.example.joinbackend.adapter.webapi.contents.dto.ContentsResponse;
import com.example.joinbackend.adapter.webapi.contents.dto.ContentsSearchRequest;
import com.example.joinbackend.adapter.webapi.dto.ApiResponse;
import com.example.joinbackend.application.contens.service.ContentsService;
import com.example.joinbackend.domain.contents.Contents;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/contents")
public class ContentsApi {

    private final ContentsService contentsService;

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<ContentsResponse>>> contentsList(ContentsSearchRequest request) {
        List<ContentsResponse> contentsList = contentsService.findContentsListByCondition(request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.ok(true, "성공", contentsList));
    }

    @GetMapping("/{contentsSeq}")
    public ResponseEntity<ApiResponse<ContentsResponse>> contentsDetail(@PathVariable("contentsSeq") long contentsSeq) {
        Contents contents = contentsService.findBySeq(contentsSeq);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.ok(true, "성공", ContentsResponse.of(contents)));
    }

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ContentsResponse>> createContents(@RequestPart("data") ContentsRegisterRequest request
    , @RequestPart("images") List<MultipartFile> images) {

        Contents saved = contentsService.register(request, images);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(true, "성공", ContentsResponse.of(saved)));
    }

    @PatchMapping(value = "/{contentsSeq}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ContentsResponse>> modifyContents(@PathVariable("contentsSeq") long contentsSeq
            , @RequestPart(value = "data", required = false) ContentsModifyRequest request
            , @RequestPart(value = "imageSeqArr", required = false) String[] imageSeqArr
            , @RequestPart(value = "images", required = false) List<MultipartFile> images) {

        Contents saved = contentsService.update(contentsSeq, request, imageSeqArr, images);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(true, "성공", ContentsResponse.of(saved)));
    }

    @DeleteMapping(value = "/{contentsSeq}")
    public ResponseEntity<ApiResponse<ContentsResponse>> deleteContents(@PathVariable("contentsSeq") long contentsSeq) {
        contentsService.delete(contentsSeq);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.delete(true, "성공"));
    }
}
