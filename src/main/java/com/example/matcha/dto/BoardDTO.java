package com.example.matcha.dto;

import com.example.matcha.entity.Board;
import com.querydsl.core.annotations.QueryProjection;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.ColumnDefault;
import org.modelmapper.ModelMapper;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@ToString
public class BoardDTO {

    private Long bno;

    @NotBlank
    private String category;

    @NotBlank
    @Size(min = 1, max = 20)
    private String title;

    @NotBlank
    private String content;

    @NotBlank
    private String writer;

    @Builder.Default
    private int	viewCount = 0;

    private LocalDateTime regDate;

    private List<ImageDTO> imageDTOList; //이미지 리스트
    private List<Long> inos; //이미지 참조 번호 리스트

    private static ModelMapper modelMapper = new ModelMapper();

    public static BoardDTO of(Board board) {
        return modelMapper.map(board, BoardDTO.class);
    }

    public BoardDTO () {}

    @QueryProjection
    public BoardDTO(Long bno, String category, String title, String content, String writer, int viewCount, LocalDateTime regDate) {
        this.bno = bno;
        this.category = category;
        this.title = title;
        this.content = content;
        this.writer = writer;
        this.viewCount = viewCount;
        this.regDate = regDate;
    }
}
