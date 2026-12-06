package com.example.matcha.entity;


import com.example.matcha.dto.PromotionDTO;
import com.example.matcha.dto.ReserveDTO;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Getter
@Setter
@ToString
public class Reserve extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reno;   // 예약 참조 번호

    @Column(nullable = false)
    private String workDate;   // 예약 요청날

    @Column(nullable = false)
    private String address;   // 지역

    @Column(nullable = false)
    private String content;   // 신청 내용

    @Column(nullable = false)
    private String reserveStatus;   // 예약 상태

    private String comment;   // 예약 취소 사유

    private String writer; // 글 작성자

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pno", nullable = false)
    private Promotion promotion;  // 연결된 트럭게시판 참조번호

    public void answer(ReserveDTO reserveDTO) {
        if (reserveDTO.getComment() != null) {
            this.comment= reserveDTO.getComment();
        }
        if (reserveDTO.getReserveStatus() != null) {
            this.reserveStatus = reserveDTO.getReserveStatus();
        }

    }//dto따로 만들 필요있는지 확인! 우선 reserveDTO사용

}
