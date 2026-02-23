package com.example.joinbackend.application.contens.provided;

import com.example.joinbackend.adapter.webapi.contents.dto.ContentsModifyRequest;
import com.example.joinbackend.adapter.webapi.contents.dto.ContentsRegisterRequest;
import com.example.joinbackend.adapter.webapi.contents.dto.ContentsResponse;
import com.example.joinbackend.adapter.webapi.contents.dto.ContentsSearchRequest;
import com.example.joinbackend.domain.contents.Contents;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface ContentsRegister {

    List<ContentsResponse> findContentsListByCondition(ContentsSearchRequest request);

    Optional<List<Contents>> findByMemberId(long memberId);

    Contents findBySeq(long seq);

    Contents register(ContentsRegisterRequest request, List<MultipartFile> images);

    Contents update(long seq, ContentsModifyRequest request, String[] imageSeqArr, List<MultipartFile> images);

    void delete(long seq);

}
