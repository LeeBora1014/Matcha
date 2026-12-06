package com.example.matcha.repository;

import com.example.matcha.entity.Image;
import com.example.matcha.entity.Promotion;

import com.example.matcha.entity.QPromotion;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.JPQLQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.support.QuerydslRepositorySupport;

import java.util.List;

public class PromotionSearchImpl extends QuerydslRepositorySupport implements PromotionSearch {


    public PromotionSearchImpl() {
        super(Promotion.class);
    }


    @Override
    public Page<Promotion> searchByCategoryAndKeyword(String[] types, String keyword, Pageable pageable, String category) {
        QPromotion promotion = QPromotion.promotion;

        JPQLQuery<Promotion> query = from(promotion);

        BooleanBuilder booleanBuilder = new BooleanBuilder();

        if (category != null && !category.isEmpty()) {
            booleanBuilder.and(promotion.category.eq(category));
        }


        if (types != null && types.length > 0 && keyword != null && !keyword.isEmpty()) {
            BooleanBuilder keywordBuilder = new BooleanBuilder();
            for (String type : types) {
                switch (type) {
                    case "t":
                        keywordBuilder.or(promotion.truckName.containsIgnoreCase(keyword));
                        break;
                    case "c":
                        keywordBuilder.or(promotion.content.containsIgnoreCase(keyword));
                        break;
                    case "w":
                        keywordBuilder.or(promotion.createBy.containsIgnoreCase(keyword));
                        break;
                    case "tc":
                        keywordBuilder.or(promotion.truckName.containsIgnoreCase(keyword))
                            .or(promotion.content.containsIgnoreCase(keyword));
                        break;
                }
            }
            booleanBuilder.and(keywordBuilder);
        }

        query.where(booleanBuilder);
        query.orderBy(promotion.regDate.desc());
        query.offset(pageable.getOffset()).limit(pageable.getPageSize());

        List<Promotion> promotionList = query.fetch();
        long count = query.fetchCount();

        return new PageImpl<>(promotionList, pageable, count);
    }


}
