package com.example.matcha.repository;

import com.example.matcha.dto.FestivalDTO;
import com.example.matcha.entity.Board;
import com.example.matcha.entity.Festival;
import com.example.matcha.entity.Promotion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FestivalRepository extends JpaRepository<Festival, Long>, FestivalSearch {

    @Query("SELECT f FROM Festival f WHERE f.writer = :nickName")
    List<Festival> findByWriter(@Param("nickName") String nickName);

    //메인에서 사용하는 List
    @Query("select f from Festival f left outer join Image i on f.fno = i.festival.fno order by f.regDate desc")
    Page<Festival> mainFestivalList(Pageable pageable);

}
