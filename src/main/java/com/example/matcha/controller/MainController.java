package com.example.matcha.controller;

import com.example.matcha.dto.FestivalDTO;
import com.example.matcha.dto.PageRequestDTO;
import com.example.matcha.dto.PageResponseDTO;
import com.example.matcha.dto.PromotionDTO;
import com.example.matcha.service.FestivalService;
import com.example.matcha.service.MainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequiredArgsConstructor
@Log4j2
public class MainController {

    private final MainService mainService;

    @org.springframework.beans.factory.annotation.Value("${matcha.maps.app-key}")
    private String mapKey;
    @org.springframework.beans.factory.annotation.Value("${matcha.public-data.service-key}")
    private String publicDataKey;

    @GetMapping("/")
    public String main (PageRequestDTO pageRequestDTO,
                        Model model){
        pageRequestDTO.setSize(4);
        log.info("pageRequestDTO : " + pageRequestDTO);
        log.info("현재 page : " + pageRequestDTO.getPage());

        PageResponseDTO<FestivalDTO> festivalDTOPageResponseDTO =
                mainService.mainFestival(pageRequestDTO);

        log.info("festivalDTOPageResponseDTO : " + festivalDTOPageResponseDTO);

        model.addAttribute("festivals", festivalDTOPageResponseDTO);
        model.addAttribute("mapKey", mapKey);
        model.addAttribute("publicDataKey", publicDataKey);

        return "main";}

    @GetMapping("/mainPromotion/{page}")
    public @ResponseBody ResponseEntity mainPromotionPage(PageRequestDTO pageRequestDTO){
        pageRequestDTO.setSize(4);
        log.info("promotion pageRequestDTO : " + pageRequestDTO);
        log.info("현재 page : " + pageRequestDTO.getPage());

        PageResponseDTO<PromotionDTO> promotionDTOPageResponseDTO =
                mainService.mainPromotion(pageRequestDTO);

        log.info(promotionDTOPageResponseDTO);

        return new ResponseEntity(promotionDTOPageResponseDTO, HttpStatus.OK);

    }

    @GetMapping("/mainFestival/{page}")
    public @ResponseBody ResponseEntity mainFestivalPage(PageRequestDTO pageRequestDTO){
        pageRequestDTO.setSize(4);
        log.info("festival pageRequestDTO : " + pageRequestDTO);
        log.info("현재 page : " + pageRequestDTO.getPage());

        PageResponseDTO<FestivalDTO> festivalDTOPageResponseDTO =
                mainService.mainFestival(pageRequestDTO);

        log.info(festivalDTOPageResponseDTO);

        return new ResponseEntity(festivalDTOPageResponseDTO, HttpStatus.OK);

    }

    @GetMapping("/error")
    public String error(){
        return "/error";
    }


}
