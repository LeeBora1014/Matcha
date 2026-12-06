package com.example.matcha.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class FestivalSearchDTO {

    private String searchDateType; //등록일시

    private String festivalStatus; //모집상태

    private String searchBy; //검색조건

    private String searchQuery; //키워드

}
