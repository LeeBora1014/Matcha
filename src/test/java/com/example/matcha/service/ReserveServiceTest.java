package com.example.matcha.service;

import com.example.matcha.dto.PromotionDTO;
import com.example.matcha.dto.ReserveDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ReserveServiceTest {

    @Autowired
    private ReserveService reserveService;



    @Test
    public void registerTest() {
        PromotionDTO promotionDTO = new PromotionDTO();


      for (int i = 0; i < 100; i++) {
        ReserveDTO reserveDTO = ReserveDTO.builder()
        .workDate("08:00~19:00")
            .address("서울 강남구")
            .content("ㅎㅇㅎㅇ")
            .reserveStatus("예약중")
            .pno(1L)
            .build();


        reserveService.register(reserveDTO);
      }



    }




}