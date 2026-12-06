package com.example.matcha.repository;

import com.example.matcha.entity.Board;
import com.example.matcha.entity.Festival;
import com.example.matcha.entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface FestivalBoardImageRepository extends JpaRepository<Image, Long> {

//    List<Image> findByPromotionPnoOrderByInoAsc(Long ino);
//
//    Image findByPromotionPnoAndRepimgYn (Long ino,String repimgYn);

    List<Image> findByBoard(Board board);

    List<Image> findByBoardBno (Long bno);

    List<Image> findByFestival(Festival festival);

    List<Image> findByFestivalFno(Long fno);

    
}
