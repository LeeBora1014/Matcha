package com.example.matcha.dto;

import com.example.matcha.entity.BaseEntity;
import com.example.matcha.entity.Promotion;
import com.example.matcha.entity.Reserve;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.modelmapper.ModelMapper;

import java.time.LocalDateTime;


@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReserveDTO extends BaseEntity {
    private static ModelMapper modelMapper = new ModelMapper();

    private Long reno;   // 예약 참조 번호

    @NotBlank
    private String workDate;   // 출장요청 기간

    @NotBlank
    private String workDate2;   // 출장요청 기간2

    @NotBlank
    private String address;   // 지역

    @NotBlank
    private	String	content;    //신청 내용
    @Builder.Default()
    private	String	reserveStatus ="예약중";  //예약 상태

    private	String	comment;    //예약 취소 사유
//    @NotBlank
//    private	String	receiver;   //예약받는 푸드트럭 사장

    private	String	offerer;    //예약 신청자

    private Long pno;

    private String truckName;

    public ReserveDTO setTruckName(PromotionDTO promotionDTO) {
        this.truckName = promotionDTO.getTruckName();
        return this;
    }

    private	LocalDateTime date; //예약 신청 및 수정 시간

    private	LocalDateTime mod_date; //수정 시간

    //엔티티 변환
    public static ReserveDTO of(Reserve reserve){

        return modelMapper.map(reserve, ReserveDTO.class);
    }

    public ReserveDTO setOfferer(String writer) {
       this.offerer = writer;
       return this;
    }
}
