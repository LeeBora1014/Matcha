package com.example.matcha.dto;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ImageDTO {


    private Long ino;   //이미지 참조 번호

    private String imageName;   // UUID + 이미지 이름

    private String originName;   // 이미지 이름

    private String imageUrl;   // 이미지 경로

    private String repimgYn;   // 대표 이미지 여부

    private Long pno;

    private Long fno;

    private Long bno;





/*
    public ImageDTO setBno(Long bno) {
        this.bno = bno;
        return this;
    }*/
}
