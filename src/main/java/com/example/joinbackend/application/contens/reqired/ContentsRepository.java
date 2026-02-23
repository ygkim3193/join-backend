package com.example.joinbackend.application.contens.reqired;

import com.example.joinbackend.domain.contents.Contents;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface ContentsRepository extends Repository<Contents, Long> {

    Optional<List<Contents>> findByMemberId(Long memberId);

    Optional<Contents> findBySeq(Long seq);

    @Query("SELECT c FROM Contents c LEFT JOIN FETCH c.images i WHERE c.seq = :seq")
    Optional<Contents> findBySeqWithImages(Long seq);

    Contents save(Contents contents);

    void delete(Contents contents);
}
