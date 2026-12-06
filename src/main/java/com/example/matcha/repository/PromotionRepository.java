package com.example.matcha.repository;

import com.example.matcha.entity.Board;
import com.example.matcha.entity.Promotion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PromotionRepository extends JpaRepository<Promotion,Long>, PromotionSearch {

    @Query("SELECT p FROM Promotion p WHERE p.createBy = :nickName")
    List<Promotion> findByWriter(@Param("nickName") String nickName);

    //메인에서 사용하는 List
    @Query("select p from Promotion p left outer join Image i on p.pno = i.promotion.pno order by p.regDate desc")
    Page<Promotion> mainPromotionList(Pageable pageable);


}



