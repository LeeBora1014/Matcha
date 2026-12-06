package com.example.matcha.repository;

import com.example.matcha.entity.Board;
import com.example.matcha.entity.Reply;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReplyRepository extends JpaRepository<Reply, Long> {

    @Query("select r from Reply r where r.promotion.pno = :pno")
    Page<Reply> listOfPromotion(Long pno, Pageable pageable);

    @Query("select r from Reply r where r.board.bno = :bno")
    Page<Reply> listOfBoard(Long bno, Pageable pageable);

    @Query("select r from Reply r where r.writer = :nickName")
    List<Reply> findByWriter(@Param("nickName") String nickName);
}
