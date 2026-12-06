package com.example.matcha.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReplyDTO {

    private Long rno;

    private	Long pno;

    private	Long bno;

    @NotBlank(message = "댓글 내용은 필수로 입력해 주세요")
    private	String comment;

    @NotBlank
    private String writer;

    private LocalDateTime regDate;

    public ReplyDTO setPno(Long pno) {
        this.pno = pno;
        return this;
    }
}
