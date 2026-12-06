package com.example.matcha.service;

import com.example.matcha.dto.PromotionDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PromotionServiceTest {

    @Autowired
    private PromotionService promotionService;


//프로모션 더미 100개 생성
//    @Test
//    public void saveTest() {
//        String email = "a@a.a"; //생성되어있는 유저이메일 입력
//        for (int i = 0; i < 100; i++) {
//            PromotionDTO promotionDTO = PromotionDTO.builder()
//                .truckName("달려라 중식 " + i)  // Ensure truckName is within the valid length
//                .category("1")  // Make sure this matches one of the expected categories
//                .menu("짜장면,짬뽕")  // Ensure menu is not blank
//                .address("부천시")  // Ensure address is not blank
//                .workTime("오전10:00~오후07:00")  // Ensure workTime is not blank
//                .content("맛있어요! " + i)  // Ensure content is not blank
//                .writer("1")
//                .build();
//
//            Long pno = promotionService.register(promotionDTO, email);
//        }
//
//    }





//    @Test
//    public void modiTest() {
//
//        PromotionDTO promotionDTO = PromotionDTO.builder()
//                .pno(1L)
//                .address("서울 강남구")
//                .menu("짜장면,짬뽛")
//                .content("맛있ㅇ욯ㅎㅎㅎㅎㅎ")
//                .workTime("10:00~23:00")
//                .category("중식")
//                .truckName("달려라 중식")
//                .build();
//
//
//
//        promotionService.modify(promotionDTO, promotionDTO.getPno());
//
//
//    }



}