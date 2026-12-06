package com.example.matcha.entity;

import com.example.matcha.dto.BoardDTO;
import com.example.matcha.dto.FestivalDTO;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.ColumnDefault;
import org.modelmapper.ModelMapper;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@ToString
public class Board extends BaseEntity{

    @Id
    @Column(nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bno;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String content;

    @Column(nullable = false)
    private String writer;

    @ColumnDefault("0")
    private int	viewCount;

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "user_id", nullable = false)
//    private MemberUser memberUser;

    private static ModelMapper modelMapper = new ModelMapper();

    public static Board of(BoardDTO boardDTO) {
        return modelMapper.map(boardDTO, Board.class);
    }

    @OneToMany(mappedBy = "board" , cascade = CascadeType.ALL, orphanRemoval = true
            , fetch = FetchType.LAZY)
    private List<Reply> replies = new ArrayList<>();



}
