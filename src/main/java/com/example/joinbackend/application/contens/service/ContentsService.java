package com.example.joinbackend.application.contens.service;

import com.example.joinbackend.adapter.webapi.contents.dto.ContentsModifyRequest;
import com.example.joinbackend.adapter.webapi.contents.dto.ContentsRegisterRequest;
import com.example.joinbackend.adapter.webapi.contents.dto.ContentsResponse;
import com.example.joinbackend.adapter.webapi.contents.dto.ContentsSearchRequest;
import com.example.joinbackend.application.contens.provided.ContentsRegister;
import com.example.joinbackend.application.contens.reqired.ContentsRepository;
import com.example.joinbackend.application.contens.reqired.ImagesRepository;
import com.example.joinbackend.application.contens.reqired.JooqContentsRepository;
import com.example.joinbackend.application.member.service.MemberService;
import com.example.joinbackend.domain.contents.Contents;
import com.example.joinbackend.domain.contents.Images;
import com.example.joinbackend.domain.member.Member;
import com.nimbusds.oauth2.sdk.util.CollectionUtils;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRED, rollbackFor={Exception.class})
public class ContentsService implements ContentsRegister {

    private final JooqContentsRepository jooqContentsRepository;
    @Value("${file.upload-dir}")
    private String fileUploadDir;

    private final EntityManager em;

    private final MemberService memberService;

    private final ContentsRepository contentsRepository;
    private final ImagesRepository imagesRepository;

    @Override
    public List<ContentsResponse> findContentsListByCondition(ContentsSearchRequest request) {
        return jooqContentsRepository.findContentsListByCondition(request);
    }

    @Override
    public Optional<List<Contents>> findByMemberId(long memberId) {
        return contentsRepository.findByMemberId(memberId);
    }

    @Override
    public Contents findBySeq(long seq) {
        return contentsRepository.findBySeq(seq)
                .orElseThrow(() -> new IllegalArgumentException("등록 된 컨텐츠가 없습니다."));
    }

    public Contents findBySeqWithImages(long seq) {
        return contentsRepository.findBySeqWithImages(seq)
                .orElseThrow(() -> new IllegalArgumentException("등록 된 컨텐츠가 없습니다."));
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor={Exception.class})
    public Contents register(ContentsRegisterRequest request, List<MultipartFile> images) {

        if (request == null) {
            throw new IllegalArgumentException("요청 정보가 없습니다.");
        } else if (request.getMemberId() == null || request.getMemberId() <= 0) {
            throw new IllegalArgumentException("회원 id가 없습니다.");
        }

        Member member = memberService.findById(request.getMemberId());

        Contents content = Contents.register(request.getTitle()
                , request.getContent()
                , member);

        this.checkUploadImageEmpty(images);

        for(var uploadImage : images) {
            String originalFileName = uploadImage.getOriginalFilename();

            if(StringUtils.hasText(originalFileName)) {
                String accessFileName = this.setAccessFileName(originalFileName);

                Images image = this.setImageRegister(content, originalFileName, accessFileName);

                this.uploadImageFile(uploadImage, image.getAccessFileName());
            }
        }

        contentsRepository.save(content);

        em.flush();

        return this.findBySeqWithImages(content.getSeq());
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor={Exception.class})
    public Contents update(long contentsSeq
            , ContentsModifyRequest request
            , String[] imageSeqArr
            , List<MultipartFile> images) {

        if (request == null) {
            throw new IllegalArgumentException("요청 정보가 없습니다.");
        } else if (request.getMemberId() == null || request.getMemberId() <= 0) {
            throw new IllegalArgumentException("회원 id가 없습니다.");
        }

        Contents content = this.findBySeq(contentsSeq);

        Member member = memberService.findById(request.getMemberId());

        content.updateContents(request, member);

        contentsRepository.save(content);

        this.checkUploadImageEmpty(images);

        for(int i = 0; i < imageSeqArr.length; i++){
            MultipartFile uploadImage = images.get(i);
            String originalFileName = uploadImage.getOriginalFilename();
            long imageSeq = getImageSeq(imageSeqArr[i]);

            Images image = imagesRepository.findBySeqAndContentsSeq(imageSeq, content.getSeq())
                    .orElse(null);

            String existImageAccessFileName = image != null ? image.getAccessFileName() : "";

            if(StringUtils.hasText(originalFileName)) {
                String accessFileName = this.setAccessFileName(originalFileName);

                if(image != null) {
                    image.updateImage(originalFileName, accessFileName);
                } else {
                    this.setImageRegister(content, originalFileName, accessFileName);
                }

                this.uploadImageFile(uploadImage, accessFileName);
            }

            this.deleteImageFile(existImageAccessFileName);
        }

        em.flush();

        return this.findBySeqWithImages(content.getSeq());
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor={Exception.class})
    public void delete(long contentsSeq) {

        List<Images> deleteImages = imagesRepository.findByContentsSeq(contentsSeq)
                .orElseThrow(() -> new IllegalArgumentException("삭제 할 이미지가 없습니다."));

        for(Images image : deleteImages) {
            this.deleteImage(image);
        }

        Contents contents = this.findBySeq(contentsSeq);

        contentsRepository.delete(contents);
    }

    private void checkUploadImageEmpty(List<MultipartFile> images) {
        if(CollectionUtils.isEmpty(images)) {
            throw new IllegalArgumentException("저장 할 이미지가 없습니다.");
        }
    }

    private long getImageSeq(String imageSeq) {
        if(StringUtils.hasText(imageSeq)) {
            return Long.parseLong(imageSeq);
        }

        return 0;
    }

    private String setAccessFileName(String originalFileName) {
        String extension = originalFileName.substring(originalFileName.lastIndexOf(".") + 1);
        String uniqueId = UUID.randomUUID().toString();

        return uniqueId + "." + extension;
    }

    private Images setImageRegister(Contents saveContent
            , String originalFileName
            , String accessFileName) {

        return Images.register(saveContent
                , originalFileName
                , accessFileName);
    }

    private void uploadImageFile(MultipartFile uploadImage, String imageAccessFileName) {
        Path uploadPath = Paths.get(fileUploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new IllegalArgumentException("폴더를 생성 할 수 없습니다.");
        }

        Path target = uploadPath.resolve(imageAccessFileName);

        try {
            uploadImage.transferTo(target.toFile());
        } catch (IOException e) {
            throw new IllegalArgumentException("이미지 업로드 에러");
        }
    }

    private void deleteImage(Images image) {
        if(image != null) {
            imagesRepository.delete(image);
            this.deleteImageFile(image.getAccessFileName());
        }
    }

    private void deleteImageFile(String imageAccessFileName) {
        try {
            if(StringUtils.hasText(imageAccessFileName)) {
                Path uploadPath = Paths.get(fileUploadDir).toAbsolutePath().normalize();
                Path target = uploadPath.resolve(imageAccessFileName);

                Files.delete(target);
            }
        } catch (IOException e) {
            throw new IllegalArgumentException(e);
        }
    }
}
