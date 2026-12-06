package com.example.matcha.repository;

import com.example.matcha.dto.BoardDTO;
import com.example.matcha.dto.BoardSearchDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BoardSearch {

    //키워드 검색 + 이미지 (내림차)
    Page<BoardDTO> searchBoard (BoardSearchDTO boardSearchDTO, Pageable pageable);
}
