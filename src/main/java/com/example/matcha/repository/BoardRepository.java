package com.example.matcha.repository;

import com.example.matcha.entity.Board;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BoardRepository extends JpaRepository<Board, Long>, BoardSearch {

    //카테고리별 구분
    List<Board> findByCategoryOrderByRegDateDesc (String category);

    //공지만 찾기
    @Query("select b from Board b where b.category = '1' order by b.regDate desc")
    List<Board> findNotice ();

    @Query("SELECT b FROM Board b WHERE b.writer = :nickName")
    List<Board> findByWriter(String nickName);

}
