package com.example.joinbackend.application.contens.provided;

import com.example.joinbackend.domain.contents.Images;

import java.util.List;
import java.util.Optional;

public interface ImagesRegister {

    List<Images> findAll();

    Optional<List<Images>> findByMemberId(Long memberId);

    void delete(Images image);

}
