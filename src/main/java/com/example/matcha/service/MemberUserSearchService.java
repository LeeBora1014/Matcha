package com.example.matcha.service;

import com.example.matcha.entity.MemberUser;
import com.example.matcha.entity.QMemberUser;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.JPQLQuery;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.support.QuerydslRepositorySupport;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@Log4j2
public class MemberUserSearchService extends QuerydslRepositorySupport {

    public MemberUserSearchService() {
        super(MemberUser.class);
    }

    public Page<MemberUser> searchAll(String[] types, String keyword, Pageable pageable) {

        QMemberUser memberUser = QMemberUser.memberUser;

        JPQLQuery<MemberUser> query = from(memberUser);

        if( (types != null  && types.length >0) && keyword !=null   ){

            BooleanBuilder booleanBuilder = new BooleanBuilder();

            for(String string : types){
                switch (string){
                    case "e":
                        booleanBuilder.or(memberUser.email.contains(keyword));
                        break;
                    case "p":
                        booleanBuilder.or(memberUser.phoneNumber.contains(keyword));
                        break;
                    case "n":
                        booleanBuilder.or(memberUser.name.contains(keyword));
                        break;
                    case "r":
                        booleanBuilder.or(memberUser.role.stringValue().contains(keyword));
                        break;
                    case "ni":
                        booleanBuilder.or(memberUser.nickName.contains(keyword));
                        break;

                }
            }
            query.where(booleanBuilder);

        }//if

        query.where(memberUser.uno.gt(0L));

        //페이징
        this.getQuerydsl().applyPagination(pageable, query);


        List<MemberUser> memberUserList = query.fetch();
        long count = query.fetchCount();
        return new PageImpl<>(memberUserList, pageable, count);
    }
}
