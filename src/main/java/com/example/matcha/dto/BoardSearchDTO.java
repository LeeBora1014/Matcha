package com.example.matcha.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class BoardSearchDTO {

    private String searchBy; //검색조건

    private String searchQuery; //키워드

    private String category; //카테고리

}
