package com.example.matcha.repository;

import com.example.matcha.entity.Board;
import com.example.matcha.entity.Festival;
import com.example.matcha.entity.Image;
import com.example.matcha.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PromotionImageRepository extends JpaRepository<Image, Long> {

    List<Image> findByPromotionPno(Long pno);


}
