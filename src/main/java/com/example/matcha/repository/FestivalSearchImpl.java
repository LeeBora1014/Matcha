package com.example.matcha.repository;

import com.example.matcha.dto.FestivalDTO;
import com.example.matcha.dto.FestivalSearchDTO;
import com.example.matcha.dto.QFestivalDTO;
import com.example.matcha.entity.Festival;
import com.example.matcha.entity.QFestival;
import com.example.matcha.entity.QImage;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.QueryResults;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPQLQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.support.QuerydslRepositorySupport;
import org.thymeleaf.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Log4j2
public class FestivalSearchImpl implements FestivalSearch {

    //public FestivalSearchImpl() {super(Festival.class);}

    private JPAQueryFactory jpaQueryFactory;

    public FestivalSearchImpl(EntityManager em) {
        jpaQueryFactory = new JPAQueryFactory(em);}

    //검색 조건
    //등록기간 검색
    private BooleanExpression regDateAfter(String searchDateType){
        //1일, 1주, 1개월, 6개월
        LocalDateTime localDateTime = LocalDateTime.now(); //현재

        if (StringUtils.equals("all", searchDateType) || searchDateType == null) {
            return null;
        } else if (StringUtils.equals("1d", searchDateType)) {
            //1일 전
            localDateTime = localDateTime.minusDays(1);
        } else if (StringUtils.equals("1w", searchDateType)) {
            //1주 전
            localDateTime = localDateTime.minusWeeks(1);
        } else if (StringUtils.equals("1m", searchDateType)) {
            //1달 전
            localDateTime = localDateTime.minusMonths(1);
        } else if (StringUtils.equals("6m", searchDateType)) {
            //6달 전
            localDateTime = localDateTime.minusMonths(6);
        }

        return QFestival.festival.regDate.after(localDateTime);
    }

    //모집상태 검색
    private BooleanExpression searchStatusEq(String festivalStatus) {
        //입력값이 없으면 null

        if (festivalStatus != null){

            if (festivalStatus == "") {
                //입력이 없을시 전체
                return QFestival.festival.festivalStatus.isNotNull();
            }
            return QFestival.festival.festivalStatus.eq(festivalStatus);

        } else {
            return null;
        }

        //return festivalStatus == null ? QFestival.festival.festivalStatus.isNotNull() : QFestival.festival.festivalStatus.eq(festivalStatus);
    }

    //제목,내용,제목+내용 : 키워드 검색
    private BooleanExpression searchByLike(String searchBy, String searchQuery){
        //제목, 내용, 제목+내용를 키워드로 검색

        if (StringUtils.equals("title", searchBy)){
            //제목
            return QFestival.festival.title.like("%" + searchQuery + "%");

        } else if (StringUtils.equals("content", searchBy)){
            //내용
            return QFestival.festival.content.like("%" + searchQuery + "%");

        } else if (StringUtils.equals("titleContent", searchBy)){
            //제목+내용
            return QFestival.festival.title.like("%" + searchQuery + "%")
                    .or(QFestival.festival.content.like("%" + searchQuery + "%"));

        } else {
            return null;
        }
    }




    @Override
    public Page<Festival> searchAll(String[] types, String keyword, Pageable pageable) {

//        QFestival festival = QFestival.festival;
//        QImage image = QImage.image;
//
////        System.out.println(festival);
//
//        JPQLQuery<Festival> query = from(festival);
//
////        System.out.println(query);
//        if ( (types != null && types.length > 0 && keyword != null) ) {
//            BooleanBuilder booleanBuilder = new BooleanBuilder();
//
//            for (String string : types) {
//                switch (string) {
//                    case "t" :
//                        booleanBuilder.or(festival.title.contains(keyword));
//                        break;
//                    case "c" :
//                        booleanBuilder.or(festival.content.contains(keyword));
//                        break;
//                    case "tc" :
//                        booleanBuilder.or(festival.title.contains(keyword));
//                        booleanBuilder.or(festival.content.contains(keyword));
//                        break;
//                }
//            }
//
//            query.where(booleanBuilder);
//            System.out.println("검색조건 추가 : " + query);
//
//        } //if
//
//        query.where(festival.fno.gt(0L));
//        System.out.println("fno가 0보다 큰 조건 : " + query);
//
//        //페이징
//        this.getQuerydsl().applyPagination(pageable, query);
//
//        List<Festival> festivalList = query.fetch(); //실행
//        Long count = query.fetchCount(); //row 수

       // return new PageImpl<>(festivalList, pageable, count);
        return null;

    }

    @Override
    public Page<FestivalDTO> searchAllFestival(FestivalSearchDTO festivalSearchDTO, Pageable pageable) {
        QFestival festival = QFestival.festival;
        QImage image = QImage.image;

        QueryResults<FestivalDTO> result = jpaQueryFactory.select(
                        new QFestivalDTO(
                                festival.fno,
                                festival.title,
                                festival.festivalStatus,
                                festival.content,
                                festival.writer,
                                festival.viewCount,
                                festival.regDate,
                                image.imageUrl,
                                image.imageName
                        )
                )
                .from(festival)
                .leftJoin(image).on(image.festival.fno.eq(festival.fno))
                .where(image.imageUrl.isNull().or(image.repimgYn.eq("Y")))
                .where(regDateAfter(festivalSearchDTO.getSearchDateType()),
                        searchStatusEq(festivalSearchDTO.getFestivalStatus()),
                        searchByLike(festivalSearchDTO.getSearchBy(), festivalSearchDTO.getSearchQuery()))
                .orderBy(festival.regDate.desc())
                .offset(pageable.getOffset()) //몇 번부터 시작
                .limit(pageable.getPageSize()) //size = 10
                .fetchResults();

        List<FestivalDTO> content = result.getResults();
        long total = result.getTotal();

        return new PageImpl<>(content, pageable, total);
    }


}
