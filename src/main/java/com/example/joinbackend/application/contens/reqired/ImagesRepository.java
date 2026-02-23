package com.example.joinbackend.application.contens.reqired;

import com.example.joinbackend.domain.contents.Images;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface ImagesRepository extends Repository<Images, Long> {

    List<Images> findAll();

    Optional<List<Images>> findByContentsSeq(Long contentsSeq);

    Optional<Images> findBySeqAndContentsSeq(Long id, Long contentsSeq);

    Images save(Images image);

    void delete(Images image);
}
