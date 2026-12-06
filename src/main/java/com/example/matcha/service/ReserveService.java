package com.example.matcha.service;

import com.example.matcha.dto.*;
import com.example.matcha.entity.Festival;
import com.example.matcha.entity.Promotion;
import com.example.matcha.entity.Reserve;
import com.example.matcha.repository.FestivalRepository;
import com.example.matcha.repository.PromotionRepository;
import com.example.matcha.repository.ReserveRepository;
import jakarta.persistence.Converter;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Log4j2
public class ReserveService {

    private final ReserveRepository reserveRepository;
    private final ModelMapper modelMapper;
    private final PromotionRepository promotionRepository;


    public void register(ReserveDTO reserveDTO, String writer) {

        Optional<Promotion> promotion =promotionRepository.findById(reserveDTO.getPno());

        Reserve reserve = modelMapper.map(reserveDTO, Reserve.class);

        reserve.setPromotion(promotion.orElseThrow(EntityNotFoundException::new));

        reserve.setWorkDate(reserveDTO.getWorkDate()+"~"+reserveDTO.getWorkDate2());
        reserve.setWriter(writer);
        reserveRepository.save(reserve);
    }


    public void remove(Long reno) {
        reserveRepository.findById(reno).orElseThrow(EntityNotFoundException::new);

        reserveRepository.deleteById(reno);
    }


    public ReserveDTO read(Long reno) {
        Reserve reserve = reserveRepository.findById(reno).orElseThrow(EntityNotFoundException::new);
        String writer = reserve.getWriter();
        log.info(writer);

        ReserveDTO reserveDTO = modelMapper.map(reserve, ReserveDTO.class);
        log.info(reserveDTO.getPno());

        Promotion promotion = promotionRepository.findById(reserve.getPromotion().getPno()).orElseThrow(EntityNotFoundException::new);
        log.info(promotion.getTruckName());
        PromotionDTO promotionDTO = modelMapper.map(promotion,PromotionDTO.class);

        //날짜 포맷
        String workDate = reserve.getWorkDate();
        String[] parts = workDate.split("~");

        if (parts.length == 2) {
            DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");


            LocalDateTime workDate1 = LocalDateTime.parse(parts[0].trim(), inputFormatter);
            LocalDateTime workDate2 = LocalDateTime.parse(parts[1].trim(), inputFormatter);


            String formattedWorkDate1 = workDate1.format(outputFormatter);
            String formattedWorkDate2 = workDate2.format(outputFormatter);

            reserveDTO.setWorkDate(formattedWorkDate1);
            reserveDTO.setWorkDate2(formattedWorkDate2);
        } else {
            throw new IllegalArgumentException("작업 시간 형식이 잘못되었습니다.");
        }
        reserveDTO.setPno(promotionDTO.getPno());
        reserveDTO.setTruckName(promotionDTO);
        reserveDTO.setOfferer(writer);
        log.info(reserveDTO);

        return reserveDTO;
    }

    public ReserveDTO answer(ReserveDTO reserveDTO,Long reno){
        log.info(reno);
        Optional<Reserve> reserve = reserveRepository.findById(reno);

        Reserve reserve1 = reserve.orElseThrow();   //예외처리

        reserve1.answer(reserveDTO);    //받아온 dto값을 find한 db에 셋

        reserveRepository.save(reserve1); //최종

        return reserveDTO;
    }

    public PageResponseDTO<ReserveDTO> getAllReserves(PageRequestDTO pageRequestDTO) {

        Pageable pageable = pageRequestDTO.getPageable("reno");

        Page<Reserve> result = reserveRepository.findAllByOrderByRegDateDesc(pageable);

        List<ReserveDTO> dtoList = result.getContent().stream()
            .map(reserve -> {
                ReserveDTO reserveDTO = modelMapper.map(reserve, ReserveDTO.class);

                // PromotionDTO 설정
                PromotionDTO promotionDTO = modelMapper.map(reserve.getPromotion(), PromotionDTO.class);
                reserveDTO.setTruckName(promotionDTO);
                reserveDTO.setOfferer(reserve.getWriter());

                return reserveDTO;
            })
            .collect(Collectors.toList());

        return PageResponseDTO.<ReserveDTO>withAll()
            .pageRequestDTO(pageRequestDTO)
            .DTOList(dtoList)
            .total((int) result.getTotalElements())
            .build();
    }

    public List<Reserve> getMemberReserve(String writer){
        return reserveRepository.findByWriter(writer);
    }

    public List<Reserve> getReserveOfPromotion(String writer){
        return reserveRepository.findByPromotion(writer);
    }



}
