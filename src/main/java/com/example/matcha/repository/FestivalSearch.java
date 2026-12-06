package com.example.matcha.repository;

import com.example.matcha.dto.FestivalDTO;
import com.example.matcha.dto.FestivalSearchDTO;
import com.example.matcha.entity.Festival;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FestivalSearch {

    //제목, 내용만 검색가능 추후 검색 파트에 세부수정 필요
    Page<Festival> searchAll(String[] types, String keyword, Pageable pageable);

    //등록기간, 모집상태, 키워드 검색 + 이미지 (내림차)
    Page<FestivalDTO> searchAllFestival (FestivalSearchDTO festivalSearchDTO, Pageable pageable);


}
