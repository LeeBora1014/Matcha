package com.example.matcha.repository;

import com.example.matcha.dto.BoardDTO;
import com.example.matcha.dto.BoardSearchDTO;
import com.example.matcha.dto.QBoardDTO;
import com.example.matcha.entity.QBoard;
import com.example.matcha.entity.QFestival;
import com.example.matcha.entity.QImage;
import com.querydsl.core.QueryResults;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.thymeleaf.util.StringUtils;

import java.util.List;

@Log4j2
public class BoardSearchImpl implements BoardSearch {

    private JPAQueryFactory jpaQueryFactory;

    public BoardSearchImpl(EntityManager em) {
        jpaQueryFactory = new JPAQueryFactory(em);
    }

    //키워드 검색 : 제목, 내용, 작성자, 제목+내용
    private BooleanExpression searchByLike(String searchBy, String searchQuery){
        //제목, 내용, 제목+내용를 키워드로 검색 //작성자 추가예정

        if (StringUtils.equals("title", searchBy)){
            //제목
            return QBoard.board.title.like("%" + searchQuery + "%");

        } else if (StringUtils.equals("content", searchBy)){
            //내용
            return QBoard.board.content.like("%" + searchQuery + "%");

        } else if (StringUtils.equals("writer", searchBy)){
            //내용
            return QBoard.board.writer.like("%" + searchQuery + "%");

        } else if (StringUtils.equals("titleContent", searchBy)){
            //제목+내용
            return QBoard.board.title.like("%" + searchQuery + "%")
                    .or(QBoard.board.content.like("%" + searchQuery + "%"));

        } else {
            return null;
        }
    }

    @Override
    public Page<BoardDTO> searchBoard(BoardSearchDTO boardSearchDTO, Pageable pageable) {

        QBoard board = QBoard.board;
        QImage image = QImage.image;

        QueryResults<BoardDTO> result = jpaQueryFactory.select(
                new QBoardDTO(
                        board.bno,
                        board.category,
                        board.title,
                        board.content,
                        board.writer,
                        board.viewCount,
                        board.regDate
                )
        )
                .from(board)
                .where(board.category.eq(boardSearchDTO.getCategory()))
                .where(searchByLike(boardSearchDTO.getSearchBy(), boardSearchDTO.getSearchQuery()))
                .orderBy(board.regDate.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetchResults();

        List<BoardDTO> content = result.getResults();
        long total = result.getTotal();

        return new PageImpl<>(content, pageable, total);
    }
}
