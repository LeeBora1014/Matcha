package com.example.matcha.service;

import com.example.matcha.dto.*;
import com.example.matcha.entity.Festival;
import com.example.matcha.entity.Image;
import com.example.matcha.entity.Promotion;
import com.example.matcha.repository.FestivalBoardImageRepository;
import com.example.matcha.repository.FestivalRepository;
import com.example.matcha.repository.PromotionImageRepository;
import com.example.matcha.repository.PromotionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Log4j2
public class MainService {

    private final PromotionRepository promotionRepository;
    private final FestivalRepository festivalRepository;
    private final PromotionImageRepository promotionImageRepository;
    private final FestivalBoardImageRepository festivalBoardImageRepository;
    private final ModelMapper modelMapper;

    //푸드트럭 메인 페이징처리 목록
    public PageResponseDTO<PromotionDTO> mainPromotion(PageRequestDTO pageRequestDTO){

        Page<Promotion> mainPromotions = promotionRepository.mainPromotionList(pageRequestDTO.getPageable());

        List<PromotionDTO> mainPromotionDTOS
                = mainPromotions.getContent().stream()
                .map(promotion -> modelMapper.map(promotion, PromotionDTO.class)
                        .setImageDTOList(promotionImageRepository
                                .findByPromotionPno(promotion.getPno())
                                .stream().map(image -> modelMapper.map(image, ImageDTO.class))
                                .collect(Collectors.toList()))).toList();

        PageResponseDTO<PromotionDTO> promotionDTOPageResponseDTO
                = new PageResponseDTO<>(pageRequestDTO, mainPromotionDTOS, (int)mainPromotions.getTotalElements());

        return promotionDTOPageResponseDTO;

    }

    //행사 메인 페이징처리 목록
    public PageResponseDTO<FestivalDTO> mainFestival(PageRequestDTO pageRequestDTO){

        Page<Festival> mainFestivals = festivalRepository.mainFestivalList(pageRequestDTO.getPageable());

        List<FestivalDTO> mainFestivalDTOS
                = mainFestivals.getContent().stream()
                .map(festival -> modelMapper.map(festival, FestivalDTO.class)
                        .setImageDTOList(festivalBoardImageRepository
                                .findByFestivalFno(festival.getFno())
                                .stream().map(image -> modelMapper.map(image, ImageDTO.class))
                                .collect(Collectors.toList()))).toList();

        PageResponseDTO<FestivalDTO> festivalDTOPageResponseDTO
                = new PageResponseDTO<>(pageRequestDTO, mainFestivalDTOS, (int)mainFestivals.getTotalElements());

        return festivalDTOPageResponseDTO;

    }

}
