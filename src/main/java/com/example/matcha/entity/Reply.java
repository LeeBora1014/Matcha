package com.example.matcha.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@ToString
public class Reply extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long rno;   // 댓글 참조번호

    @Column(nullable = false)
    private String comment;   // 댓글 내용

    @Column(nullable = false)
    private String writer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pno")
    private Promotion promotion;    // 트럭 참조

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bno")
    private Board board;        //  게시판 참조

    public void changeComment(String comment){
        this.comment = comment;
    }



}
