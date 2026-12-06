package com.example.matcha.dto;

import com.example.matcha.entity.Promotion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.modelmapper.ModelMapper;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionDTO {

    private Long pno;   //푸드트럭 글 참조 번호

    @NotBlank(message = "상호명을 입력해 주세요")
    @Size(min = 1, max = 20, message = "상호명은 1~20글자 사이로 입력해 주세요")
    private String truckName;   // 푸드트럭 상호명

    @NotBlank(message = "음식 카테고리를 선택해 주세요")
    private String category; // 카테고리 //한식, 중식, 양식, 일식, 간식&카페

    @NotBlank(message = "메뉴내용을 입력해 주세요")
    private String menu;  // 메뉴 내용

    @NotBlank(message = "시/도를 선택해 주세요")
    private String address;  // 활동 지역

    @NotBlank(message = "구/군 선택해 주세요")
    private String address2;  // 활동 지역2

    @NotBlank(message = "오픈시간을 입력해 주세요")
    private String workTime;  // 운영시간

    @NotBlank(message = "마감시간을 입력해 주세요")
    private String workTime2;  // 운영시간

    @NotBlank(message = "홍보내용을 입력해 주세요")
    private String content;  // 홍보내용

    @Builder.Default
    private int viewCount = 0; // 조회수

    private String writer;

    private LocalDateTime regDate; // 작성시간

    private String imageName;   // UUID + 이미지 이름

    private String originName;   // 이미지 이름

    private String imageUrl;   // 이미지 경로

    private String repimgYn;   // 대표 이미지 여부

    private String thumbnailUrl;  // 썸네일 이미지 URL

    private List<ImageDTO> imageDTOList; // 이미지 리스트

    private static ModelMapper modelMapper = new ModelMapper();


    public static PromotionDTO of(Promotion promotion) {
        return modelMapper.map(promotion, PromotionDTO.class);
    }

    public PromotionDTO setImageDTOList(List<ImageDTO> imageDTOList) {
        this.imageDTOList = imageDTOList;
        return this;
    }


}