package com.example.matcha.repository;

import com.example.matcha.entity.Festival;
import com.example.matcha.entity.Promotion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

public interface PromotionSearch {

    Page<Promotion> searchByCategoryAndKeyword(String[] types, String keyword, Pageable pageable, String category) ;
}
