package com.example.matcha.service;

import com.example.matcha.dto.ImageDTO;
import com.example.matcha.entity.Image;
import com.example.matcha.entity.Promotion;
import com.example.matcha.repository.PromotionImageRepository;
import org.modelmapper.ModelMapper;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import net.coobird.thumbnailator.Thumbnailator;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.log4j.Log4j2;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;

@Service
@RequiredArgsConstructor
@Transactional
@Log4j2
public class PromotionImageService {

    @Value("${imgLocation}")
    private String imgLocation;

    private final ModelMapper modelMapper;

    private final PromotionImageRepository promotionImageRepository;

    private final FileService fileService;

    // 날짜별 폴더 생성
    private String makeFolder() {
        String str = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String folderPath = str.replace("/", File.separator);

        File uploadPathFolder = new File(imgLocation, folderPath);
        if (!uploadPathFolder.exists()) {
            uploadPathFolder.mkdirs();
        }

        // Ensure the path uses forward slashes
        return folderPath.replace(File.separator, "/");
    }

    // 이미지 저장
    public void savePromotionImage(Promotion promotion, List<MultipartFile> imageFiles) throws IOException {
        if (imageFiles == null || imageFiles.isEmpty()) {
            log.info("사진이 없습니다.");
            return;
        }

        List<ImageDTO> imageDTOList = new ArrayList<>();
        int index = 0;

        for (MultipartFile multipartFile : imageFiles) {
            if (multipartFile == null || multipartFile.isEmpty() || !multipartFile.getContentType().startsWith("image")) {
                log.warn("이미지 파일이 아닙니다: " + (multipartFile != null ? multipartFile.getOriginalFilename() : "null"));
                continue;
            }

            try {
                ImageDTO imageDTO = processAndSaveImage(multipartFile, promotion, index == 0);
                imageDTOList.add(imageDTO);
                index++;
            } catch (IOException e) {
                log.error("사진 저장 중 오류 발생", e);
                throw e;  // 예외를 다시 던져 트랜잭션 롤백을 유도
            }
        }
    }

    // 이미지 처리 및 저장
    private ImageDTO processAndSaveImage(MultipartFile multipartFile, Promotion promotion, boolean isRepresentative) throws IOException {
        String originName = multipartFile.getOriginalFilename();
        String fileName = originName.substring(originName.lastIndexOf("\\") + 1);

        String uuid = UUID.randomUUID().toString();
        String folderPath = makeFolder();

        // 파일 저장
        String savedFileName = fileService.uploadFile(imgLocation + File.separator + folderPath, fileName, multipartFile.getBytes());

        // 썸네일 생성
        String thumbnailSaveName = imgLocation + File.separator + folderPath + File.separator + "s_" + savedFileName;
        File thumbnailFile = new File(thumbnailSaveName);
        Thumbnailator.createThumbnail(new File(imgLocation + File.separator + folderPath + File.separator + savedFileName), thumbnailFile, 300, 300);

        ImageDTO imageDTO = createImageDTO(savedFileName, folderPath, promotion.getPno(), isRepresentative);

        Image image = createImageEntity(imageDTO, originName, promotion);
        promotionImageRepository.save(image);

        return imageDTO;
    }

    public List<ImageDTO> getImagesByPromotionPno(Long pno) {
        List<Image> images = promotionImageRepository.findByPromotionPno(pno);

        return images.stream()
            .map(image -> {
                ImageDTO imageDTO = modelMapper.map(image, ImageDTO.class);
//                log.info("imageservice에서 찾아온 pno: " + image.getPromotion().getPno());
                imageDTO.setPno(image.getPromotion().getPno());

                return imageDTO;
            })
            .collect(Collectors.toList());
    }

    // ImageDTO 설정
    private ImageDTO createImageDTO(String imageName, String folderPath, Long pno, boolean isRepresentative) {
        log.info("이미지 DTO 설정 중 pno: " + pno);
        ImageDTO imageDTO = new ImageDTO();
        imageDTO.setImageName(imageName);
        imageDTO.setImageUrl(folderPath);
        imageDTO.setPno(pno);
        imageDTO.setRepimgYn(isRepresentative ? "Y" : "N");
        return imageDTO;
    }

    private Image createImageEntity(ImageDTO imageDTO, String originName, Promotion promotion) {
        Image image = new Image();
        image.updatePromotionImg(imageDTO.getImageName(), originName, imageDTO.getImageUrl(), promotion, imageDTO.getRepimgYn());
        return image;
    }

    // 이미지 삭제
    public void deletePromotionImages(Long pno) {
        List<Image> images = promotionImageRepository.findByPromotionPno(pno);

        if (images != null && !images.isEmpty()) {
            images.forEach(image -> {
                try {
                    String originalImagePath = imgLocation + File.separator + image.getImageUrl() + File.separator + image.getImageName();
                    String thumbnailImagePath = imgLocation + File.separator + image.getImageUrl() + File.separator + "s_" + image.getImageName();

                    // 파일 삭제
                    fileService.deleteFile(originalImagePath);
                    fileService.deleteFile(thumbnailImagePath);

                    // DB에서 삭제
                    promotionImageRepository.delete(image);

                } catch (Exception e) { // IOException 대신 일반 예외 처리
                    log.error("파일 삭제 중 오류 발생: 파일명 = {}, 경로 = {}, 예외 메시지 = {}",
                        image.getImageName(),
                        image.getImageUrl(),
                        e.getMessage(),
                        e);
                }
            });
        }
    }


    //ino 참조 삭제
    public void delIno(List<Long> delIno) {
        delIno.forEach(aLong -> log.info("들어온 delino :" + delIno));
        for(Long ino: delIno){
            log.info("for문 delIno:"+ino);
            promotionImageRepository.deleteById(ino);
        }
    }

    // 이미지 업데이트
    public void updatePromotionImages(Promotion promotion, List<MultipartFile> imageFiles) throws IOException {
        savePromotionImage(promotion, imageFiles);
    }
}
