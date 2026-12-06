package com.example.matcha.dto;

import com.example.matcha.entity.Festival;
import com.example.matcha.entity.MemberUser;
import com.querydsl.core.annotations.QueryProjection;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
public class FestivalDTO {

    private Long fno;   //행사 글 참조 번호

    @NotBlank
    @Size(min = 1, max = 20)
    private String title;   // 제목

    @NotBlank
    private String festivalStatus; // 모집 여부

    @NotBlank
    private String content;  // 내용

    @NotBlank
    private String writer;

    @Builder.Default
    private int viewCount = 0; // 조회수

    public FestivalDTO() {
    }

    //private MemberUser memberUser;

    private LocalDateTime regDate;

    private String imageUrl;   // 이미지 경로
    private String imageName; // uuid + 이미지 이름

    private List<ImageDTO> imageDTOList; //이미지 리스트

    public FestivalDTO setImageDTOList(List<ImageDTO> imageDTOList) {
        this.imageDTOList = imageDTOList;
        return this;
    }

    private List<Long> inos; //이미지 참조 번호 리스트

    private static ModelMapper modelMapper = new ModelMapper();

    public static FestivalDTO of(Festival festival) {
        return modelMapper.map(festival, FestivalDTO.class);
    }


    // 객체는 우리가 일반적으로 알고 있는 객체 = 현실세계의 어쩌구 저쩌구 하는걸 일치시킬려고 만들어낸 묶음
    //ㅡ런데 어쩌구 저꺼구 스프링에서 사용하려면 그 객체들을 자동주입하도록 하는것들이 빈~ 빈은 의존성을 주입해준다.
    // @Component == 빈   @controller 들어가면 @Component가 있다. 이건 빈
    //일반적으로 만드는 dto를 (BoardDTO boardDTO) 이런식으로 파라미터로 받아서 사용하려면 빈등록이 되어있어야 한다.
    //그런데 FestivalDTO는 현재 빈이 아니였다. 왜? 빈일려면 빈에 대한 어노테이션을 붙여주던가 빈의 조건 규칙에 의해서 하낟.
    // 빈 5가지 가 있다. 프라이빗이여야한다 핃드값이 패키지가 디폴트가 아니여야한다. 위치 경로
    // getter setter  // 기본생성자가 있어야한다.  지금상황은 기본생성자가 없다  왜 ? 생성자는 아무것도 없으면 >> 기본생성자 있음
    // 생성자가 하나라도 생기는 순간 기본생성자는 없다 만들어줘야한다. >> 그래서 빈이 아니다.

    @QueryProjection
    public FestivalDTO(Long fno, String title, String festivalStatus, String content, String writer, int viewCount, LocalDateTime regDate, String imageUrl, String imageName) {
        this.fno = fno;
        this.title = title;
        this.festivalStatus = festivalStatus;
        this.content = content;
        this.writer = writer;
        this.viewCount = viewCount;
        this.regDate = regDate;
        this.imageUrl = imageUrl;
        this.imageName = imageName;
    }
}
