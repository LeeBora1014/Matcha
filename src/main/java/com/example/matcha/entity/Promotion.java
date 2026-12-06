package com.example.matcha.entity;

import com.example.matcha.dto.FestivalDTO;
import com.example.matcha.dto.PromotionDTO;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.ColumnDefault;
import org.modelmapper.ModelMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@ToString
public class Promotion extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long pno;   //푸드트럭 글 참조 번호

    @Column(nullable = false)
    private String truckName;   // 푸드트럭 상호명

    @Column(nullable = false)
    private String category; // 카테고리 //한식, 중식, 양식, 일식, 간식&카페

    @Column(nullable = false)
    private String menu;  // 메뉴 내용

    @Column(nullable = false)
    private String address;  // 활동 지역

    @Column(nullable = false)
    private String workTime;  // 운영시간

    @Column(nullable = false)
    private String content;  // 홍보내용

    @ColumnDefault("0")
    private int viewCount; // 조회수

    @Column(nullable = false)
    private String writer; // 작성자 :유저의 닉네임





    private static ModelMapper modelMapper = new ModelMapper();

    public static Promotion of(PromotionDTO promotionDTO) {
        return modelMapper.map(promotionDTO, Promotion.class);
    }


    // 조회수 증가 메서드
    public void incrementViewCount() {
        this.viewCount += 1;
    }


    public void update(PromotionDTO promotionDTO) {
        this.truckName = promotionDTO.getTruckName();
        this.category = promotionDTO.getCategory();
        this.menu = promotionDTO.getMenu();
        this.address = promotionDTO.getAddress()+" "+promotionDTO.getAddress2();
        this.content = promotionDTO.getContent();
    }

    @OneToMany(mappedBy = "promotion" , cascade = CascadeType.ALL, orphanRemoval = true
        , fetch = FetchType.LAZY)
    private List<Reply> replies = new ArrayList<>();

    //홍보글 삭제시 예약글 삭제
    @OneToMany(mappedBy = "promotion" , cascade = CascadeType.ALL, orphanRemoval = true
            , fetch = FetchType.LAZY)
    private List<Reserve> reserves = new ArrayList<>();

}
