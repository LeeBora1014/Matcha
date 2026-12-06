package com.example.matcha.repository;

import com.example.matcha.entity.Board;
import com.example.matcha.entity.Promotion;
import com.example.matcha.entity.Reserve;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReserveRepository extends JpaRepository<Reserve, Long> {

    Page<Reserve> findAllByOrderByRegDateDesc(Pageable pageable);

    List<Reserve> findByWriter(String writer);

    @Query("select r from Reserve r where r.promotion.writer = :writer")
    List<Reserve> findByPromotion(String writer);
}
