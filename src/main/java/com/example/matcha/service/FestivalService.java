package com.example.matcha.service;

import com.example.matcha.dto.*;
import com.example.matcha.entity.Board;
import com.example.matcha.entity.Festival;
import com.example.matcha.entity.Image;
import com.example.matcha.repository.FestivalBoardImageRepository;
import com.example.matcha.repository.FestivalRepository;
import com.example.matcha.repository.FestivalSearch;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Log4j2
public class FestivalService {

    private final FestivalRepository festivalRepository;
    private final FestivalBoardImageService festivalBoardImageService;
    private final FestivalBoardImageRepository festivalBoardImageRepository;
    private final ModelMapper modelMapper;

    //행사 게시글 등록
    public void register(FestivalDTO festivalDTO, List<MultipartFile> festivalImgFileList) throws IOException {
        log.info("서비스에 들어온 값 : " + festivalDTO);

        Festival festival = Festival.of(festivalDTO);

        log.info("변환된 festival : " + festival);
        log.info(festivalImgFileList);
        festivalBoardImageService.saveFestivalImg(festival, festivalImgFileList);

        festivalRepository.save(festival);
    }

    //리스트 기본형
    public List<FestivalDTO> list(){
        List<Festival> festivalList = festivalRepository.findAll();

        festivalList.forEach(festival -> log.info(festival));

        List<FestivalDTO> festivalDTOList = festivalList.stream()
                .map(festival -> modelMapper.map(festival, FestivalDTO.class))
                .collect(Collectors.toList());

        festivalDTOList.forEach(festival -> log.info(festival));

        return festivalDTOList;

    }

    //페이징DTO 사용 페이징처리
    public PageResponseDTO<FestivalDTO> searchList (PageRequestDTO pageRequestDTO){
        String[] types = pageRequestDTO.getTypes();

        String keyword = pageRequestDTO.getKeyword();

        Pageable pageable = pageRequestDTO.getPageable("fno");

        Page<Festival> festivalPage = festivalRepository.searchAll(types, keyword, pageable);

        List<FestivalDTO> festivalDTOList =
                festivalPage.getContent().stream()
                        .map(festival -> modelMapper.map(festival, FestivalDTO.class))
                        .collect(Collectors.toList());

        return PageResponseDTO.<FestivalDTO>withAll()
                .pageRequestDTO(pageRequestDTO)
                .DTOList(festivalDTOList)
                .total((int)festivalPage.getTotalElements())
                .build();

    }

    //검색 기능 및 이미지 기능 및 페이징처리 목록
    public Page<FestivalDTO> festivalSearchList (FestivalSearchDTO festivalSearchDTO, Pageable pageable) {
        return festivalRepository.searchAllFestival(festivalSearchDTO, pageable);
    }

    //행사 게시글 상세보기
    public FestivalDTO festivalRead(Long fno) {
        Festival festival = festivalRepository.findById(fno)
                .orElseThrow(EntityNotFoundException::new);
        FestivalDTO festivalDTO = FestivalDTO.of(festival);

        List<Image> imageList = festivalBoardImageRepository.findByFestival(festival);
        imageList.forEach(image -> log.info(image));

        List<ImageDTO> imageDTOList = imageList.stream()
                .map(image -> modelMapper.map(image, ImageDTO.class))
                .collect(Collectors.toList());

        imageDTOList.forEach(imageDTO -> log.info(imageDTO));

        festivalDTO.setImageDTOList(imageDTOList);

        return festivalDTO;
    }

    //조회수 증가
    public void festivalClick(Long fno){
        Festival festival = festivalRepository.findById(fno)
                .orElseThrow(EntityNotFoundException::new);

        int view = festival.getViewCount();
        log.info("view1 :" + festival.getViewCount());
        view += 1;

        festival.setViewCount(view);
        log.info("view2 :" + festival.getViewCount());

    }

    //게시글 수정
    public void festivalModify(FestivalDTO festivalDTO, List<MultipartFile> festivalImgFileList, Long[] delInos) throws IOException {
        log.info("서비스 DTO : " + festivalDTO);

        Festival festival = Festival.of(festivalDTO);
        log.info("서비스 Entity : " + festival);

        festivalBoardImageService.updateFestivalImg(festival, festivalImgFileList, delInos);
        festivalRepository.save(festival);

    }

    //게시글 삭제
    public void festivalRemove(Long fno) throws Exception {
        List<Image> imageList = festivalBoardImageRepository.findByFestivalFno(fno);
        for (Image image : imageList) {
            festivalBoardImageService.deleteImage(image.getIno());
        }
        festivalRepository.deleteById(fno);
    }

}
