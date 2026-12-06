package com.example.matcha.service;

import com.example.matcha.dto.*;
import com.example.matcha.entity.MemberUser;
import com.example.matcha.entity.Promotion;
import com.example.matcha.repository.MemberUserRepository;
import com.example.matcha.repository.PromotionRepository;
import com.example.matcha.repository.ReplyRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Log4j2
@Transactional
public class PromotionService {

    private final ModelMapper modelMapper;
    private final PromotionRepository promotionRepository;
    private final MemberUserRepository memberUserRepository;
    private final PromotionImageService promotionImageService; // PromotionImageService 주입
    private final ReplyService replyService;


    // 카테고리 한글변경
    private String getCategoryText(String category) {
        switch (category) {
            case "1": return "한식";
            case "2": return "중식";
            case "3": return "일식";
            case "4": return "양식";
            case "5": return "카페&간식";
            default: return "";
        }
    }

    public Long register(PromotionDTO promotionDTO, String email, List<MultipartFile> imageFiles) throws IOException {

        log.info(email);

        MemberUser memberUser = memberUserRepository.findMemberUserByEmail(email);
        if (memberUser == null) {
            throw new IllegalArgumentException("가입되지 않은 아이디입니다." + email);
        }

        Promotion promotion = modelMapper.map(promotionDTO, Promotion.class);
        String writer = memberUser.getNickName();


        // 이미지 파일 업로드
        if (imageFiles != null && !imageFiles.isEmpty()) {
            // Promotion 저장 후 ID를 얻고, 이미지 업로드 처리
            promotionImageService.savePromotionImage(promotion, imageFiles);
        }
        promotion.setWriter(writer);
        promotion.setWorkTime(promotionDTO.getWorkTime()+ "~" +promotionDTO.getWorkTime2());
        promotion.setAddress(promotionDTO.getAddress() + " " + promotionDTO.getAddress2());
        promotionRepository.save(promotion);

        return promotion.getPno();
    }

    public Long modify(PromotionDTO promotionDTO, List<MultipartFile> imageFiles,List<Long> delInoList) throws IOException {
        log.info("모디파이 들어온 워크타임1 :"  + promotionDTO.getWorkTime());
        log.info("모디파이 들어온 워크타임2 :"  + promotionDTO.getWorkTime2());
        Promotion promotion  = Promotion.of(promotionDTO);

        promotionRepository.findById(promotionDTO.getPno());

        log.info("모디파이 서비스 pno:"+promotion.getPno());
        //이미지 업데이트
        if (imageFiles != null && !imageFiles.isEmpty()) {
            promotionImageService.updatePromotionImages(promotion,imageFiles);
        }
        //이미지 삭제
        if (delInoList != null && !delInoList.isEmpty() ){
            promotionImageService.delIno(delInoList);
        }
        log.info("모디파이 업데이트 내용 : " + promotion);
        promotion.update(promotionDTO);
        promotion.setWorkTime(promotionDTO.getWorkTime()+"~"+promotionDTO.getWorkTime2());
        promotionRepository.save(promotion);
        return promotion.getPno();
    }


    //조회수 증가 메소드
    @Transactional
    public void incrementViewCount(Long pno) {

        Promotion promotion = promotionRepository.findById(pno).orElseThrow(EntityNotFoundException::new);
        //조회수 추가 메소드
        promotion.incrementViewCount();

        promotionRepository.save(promotion);
    }

    public PromotionDTO read(Long pno) {

        Promotion promotion = promotionRepository.findById(pno).orElseThrow(EntityNotFoundException::new);

        List<ImageDTO>imageDTO = promotionImageService.getImagesByPromotionPno(pno);

        imageDTO.forEach(imageDTO1 -> log.info(imageDTO));

        PromotionDTO promotionDTO = modelMapper.map(promotion, PromotionDTO.class);
        log.info(promotionDTO);

        promotionDTO.setImageDTOList(imageDTO);

        //날짜 포맷
        LocalDateTime workDate = promotion.getRegDate();
        LocalDateTime truncatedDate = workDate.truncatedTo(ChronoUnit.MINUTES); //초 제거
        promotionDTO.setRegDate(truncatedDate);

        //주소 스플릿 dto에 저장
        String address = promotion.getAddress();

        String[] addressParts = address.split(" ");

        if (addressParts.length == 2) {
            promotionDTO.setAddress(addressParts[0].trim());  // 공백 기준 앞부분

            promotionDTO.setAddress2(addressParts[1].trim()); // 공백 기준 뒷부분
        } else {
            throw new IllegalArgumentException("작업 시간 형식이 잘못되었습니다.");
        }


        // ~ 기준으로 workTime을 나누기
        String workTime = promotion.getWorkTime();
        String[] workTimeParts = workTime.split("~");

        if (workTimeParts.length == 2) {
            promotionDTO.setWorkTime(workTimeParts[0].trim());  // ~기준 앞부분
            promotionDTO.setWorkTime2(workTimeParts[1].trim()); // ~기준 뒷부분
//            log.info("워크타임1 : "+workTimeParts[0]);
//            log.info("워크타임2 : "+workTimeParts[1]);
        } else {
            throw new IllegalArgumentException("작업 시간 형식이 잘못되었습니다.");
        }

        return promotionDTO;
    }


    public PageResponseDTO<PromotionDTO> list(PageRequestDTO pageRequestDTO, String category) {
        Page<Promotion> promotionPage = promotionRepository.searchByCategoryAndKeyword(
            pageRequestDTO.getTypes(),
            pageRequestDTO.getKeyword(),
            pageRequestDTO.getPageable("pno"),
            category
        );

        List<PromotionDTO> promotionDTOList = promotionPage.getContent().stream()
            .map(promotion -> {
                PromotionDTO dto = modelMapper.map(promotion, PromotionDTO.class);

                // 카테고리 텍스트 설정
                dto.setCategory(getCategoryText(promotion.getCategory()));

                // 이미지 리스트 설정
                List<ImageDTO> imagesDTO = promotionImageService.getImagesByPromotionPno(dto.getPno());
                dto.setImageDTOList(imagesDTO);


                // 대표 이미지 설정
                ImageDTO representativeImage = imagesDTO.stream()
                    .filter(image -> "Y".equals(image.getRepimgYn()))
                    .findFirst()
                    .orElse(null);

                // 썸네일 URL 설정
                if (representativeImage != null) {
                    dto.setThumbnailUrl(representativeImage.getImageUrl()+'/'+'s'+"_");  // 수정됨
                } else if (!imagesDTO.isEmpty()) {
                    // 첫 번째 이미지를 썸네일로 설정
                    dto.setThumbnailUrl(imagesDTO.get(0).getImageUrl()+'/'+'s'+"_");  // 수정됨
                } else {
                    dto.setThumbnailUrl(""); // 썸네일이 없는 경우 빈 문자열
                }


                if (!imagesDTO.isEmpty()) {
                    ImageDTO firstImage = imagesDTO.get(0);
                    dto.setImageName(firstImage.getImageName());
                    dto.setOriginName(firstImage.getOriginName());
                    dto.setImageUrl(firstImage.getImageUrl());
                    dto.setRepimgYn(firstImage.getRepimgYn());
                }

                return dto;
            })
            .collect(Collectors.toList());

        return PageResponseDTO.<PromotionDTO>withAll()
            .pageRequestDTO(pageRequestDTO)
            .DTOList(promotionDTOList)
            .total((int) promotionPage.getTotalElements())
            .build();
    }



    public void remove(Long pno) {

        log.info("삭제 컨트롤러에 들어온 pno"+pno);
        promotionImageService.deletePromotionImages(pno);

        // Promotion 삭제
        promotionRepository.deleteById(pno);
    }
}
