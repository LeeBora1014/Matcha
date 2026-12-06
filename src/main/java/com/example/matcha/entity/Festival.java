package com.example.matcha.entity;
import com.example.matcha.dto.FestivalDTO;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;
import org.modelmapper.ModelMapper;

@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor

public class Festival extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long fno;   //행사 글 참조 번호

    @Column(nullable = false)
    private String title;   // 제목

    @Column(nullable = false)
    private String festivalStatus; // 모집 여부

    @Column(columnDefinition = "TEXT",nullable = false)
    private String content;  // 내용

    @Column(nullable = false)
    private String writer;

    @ColumnDefault("0")
    private int viewCount; // 조회수

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "user_id", nullable = false)
//    private MemberUser memberUser;

    private static ModelMapper modelMapper = new ModelMapper();

    public static Festival of(FestivalDTO festivalDTO) {
        return modelMapper.map(festivalDTO, Festival.class);
    }

}
