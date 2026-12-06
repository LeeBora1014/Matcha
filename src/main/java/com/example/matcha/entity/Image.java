package com.example.matcha.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@ToString
public class Image extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long ino;   //이미지 참조 번호

    @Column(nullable = false)
    private String imageName;   // UUID + 이미지 이름

    @Column(nullable = false)
    private String originName;   // 이미지 이름

    @Column(nullable = false)
    private String imageUrl;   // 이미지 경로

    @Column(nullable = false)
    private String repimgYn;   // 대표 이미지 여부

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pno")
    private Promotion promotion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fno")
    private Festival festival;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bno")
    private Board board;

    public void updateImg(String imageName, String originName, String imageUrl){
        this.imageName = imageName;
        this.originName = originName;
        this.imageUrl = imageUrl;
    }

    public void updateBoardImg(String imageName, String originName, String imageUrl, Board board, String repimgYn){
        this.imageName = imageName;
        this.originName = originName;
        this.imageUrl = imageUrl;
        this.board = board;
        this.repimgYn = repimgYn;
    }

    public void updateFestivalImg(String imageName, String originName, String imageUrl, Festival festival, String repimgYn){
        this.imageName = imageName;
        this.originName = originName;
        this.imageUrl = imageUrl;
        this.festival = festival;
        this.repimgYn = repimgYn;
    }

    public void updatePromotionImg(String imageName, String originName, String imageUrl, Promotion promotion, String repimgYn){
        this.imageName = imageName;
        this.originName = originName;
        this.imageUrl = imageUrl;
        this.promotion = promotion;
        this.repimgYn = repimgYn;
    }

}
