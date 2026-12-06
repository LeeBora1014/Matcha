package com.example.matcha.service;

import com.example.matcha.dto.ImageDTO;
import com.example.matcha.entity.Board;
import com.example.matcha.entity.Festival;
import com.example.matcha.entity.Image;
import com.example.matcha.repository.FestivalBoardImageRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.coobird.thumbnailator.Thumbnailator;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.thymeleaf.util.StringUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Log4j2
public class FestivalBoardImageService {

    //이미지 저장 장소
    @Value("${imgLocation}")
    private String ImgLocation;

    //DB 저장용
    private final FestivalBoardImageRepository festivalBoardImageRepository;

    //물리적인 저장용
    private final FileService fileService;

    private final ModelMapper modelMapper;

    //폴더 생성용
    private String makeFolder(){
        String str = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String folderPath = str.replace("/", File.separator); // 2024/07/24 >> 20240724

        File uploadPathFolder = new File(ImgLocation, folderPath);
        if (uploadPathFolder.exists() == false) {
            uploadPathFolder.mkdirs(); //폴더 생성함
        }

        return folderPath;

    }

    //자유게시판 이미지 저장
    public void saveBoardImg(Board board, MultipartFile[] imageFiles) throws IOException {
        //파일명 반환
        List<ImageDTO> imageDTOList = new ArrayList<>();
        int index = 0; // 파일 순서

        log.info("확인");
        log.info(imageFiles.length);
        log.info(imageFiles[0] == null);
        log.info(imageFiles== null);

        if (imageFiles != null && imageFiles[0].getBytes().length != 0 ) {

            for (MultipartFile multipartFile : imageFiles) {

                if (multipartFile != null && !multipartFile.getContentType().startsWith("image")){
                    log.warn("이미지 파일이 아닙니다.");
                }

                String originName = multipartFile.getOriginalFilename();
                String fileName = originName
                        .substring(originName.lastIndexOf("\\") + 1);
                log.info("originName : " + originName);
                log.info("fileName : " + fileName);

                String imageName = "";
                String imageUrl = "";

                String uuid = UUID.randomUUID().toString();

                //폴더 생성
                String folderPath = makeFolder();

                //저장 파일 "_"로 구분 // 썸네일일시 "s_"
                //원본
                imageName = uuid + "_" + fileName;
                imageUrl = ImgLocation + File.separator + folderPath + File.separator
                        + uuid + "_" + fileName;
                String dbImageUrl = folderPath +  File.separator;
                log.info("저장 경로 : " + imageUrl);

                Path savePath = Paths.get(imageUrl);

                try {
                    //물리적인 파일 저장(원본)
                    multipartFile.transferTo(savePath);

                    //썸네일
                    String thumbnailSaveName = ImgLocation + File.separator + folderPath + File.separator
                            + "s_" + uuid + "_" + fileName;

                    File thumbnailFile = new File(thumbnailSaveName);

                    //물리적인 파일 저장(썸네일)
                    Thumbnailator.createThumbnail(savePath.toFile(), thumbnailFile, 300, 300);

                    //DB에 저장될 DTO
                    ImageDTO imageDTO = new ImageDTO();
                    imageDTO.setImageName(imageName);
                    imageDTO.setImageUrl(dbImageUrl);
                    imageDTO.setBno(board.getBno());
                    imageDTO.setRepimgYn(index == 0 ? "Y" : "N");

                    index++;

                    imageDTOList.add(imageDTO);

                    Image image = new Image();
                    image.updateBoardImg(imageName, originName, dbImageUrl, board, imageDTO.getRepimgYn());
                    festivalBoardImageRepository.save(image);

                } catch (IOException e) {
                    log.info("사진 저장 오류");
                    e.printStackTrace();
                }

            }
        }else {  //코드 정리할 때 지우기
            log.info("사진이 없어요");
        }
    }

    //행사 게시판 이미지 저장
    public void saveFestivalImg(Festival festival, List<MultipartFile> festivalImgFileList) throws IOException {
        //파일명 반환
        List<ImageDTO> imageDTOList = new ArrayList<>();
        int index = 0;

        if (festivalImgFileList != null && !festivalImgFileList.isEmpty() ) {

            for (MultipartFile multipartFile : festivalImgFileList) {
                if (multipartFile.getBytes().length != 0) {

                    if (multipartFile != null && !multipartFile.getContentType().startsWith("image")) {
                        log.warn("이미지 파일이 아닙니다.");
                    }

                    String originName = multipartFile.getOriginalFilename();
                    String fileName = originName
                            .substring(originName.lastIndexOf("\\") + 1);
                    log.info("originName : " + originName);
                    log.info("fileNmae : " + fileName);

                    String imageName = "";
                    String imageUrl = "";

                    String uuid = UUID.randomUUID().toString();

                    //폴더 생성
                    String folderPath = makeFolder();

                    //저장 파일 "_"로 구분 // 썸네일일시 "s_"
                    //원본
                    imageName = uuid + "_" + fileName;
                    imageUrl = ImgLocation + File.separator + folderPath + File.separator
                            + uuid + "_" + fileName;
                    String dbImageUrl = folderPath + File.separator;
                    log.info("저장 경로 : " + imageUrl);

                    Path savePath = Paths.get(imageUrl);

                    try {
                        //물리적인 파일 저장(원본)
                        multipartFile.transferTo(savePath);

                        //썸네일
                        String thumbnailSaveName = ImgLocation + File.separator + folderPath + File.separator
                                + "s_" + uuid + "_" + fileName;

                        File thumbnailFile = new File(thumbnailSaveName);

                        //물리적인 파일 저장(썸네일)
                        Thumbnailator.createThumbnail(savePath.toFile(), thumbnailFile, 300, 300);

                        //DB에 저장될 DTO
                        ImageDTO imageDTO = new ImageDTO();
                        imageDTO.setImageName(imageName);
                        imageDTO.setImageUrl(dbImageUrl);
                        imageDTO.setFno(festival.getFno());
                        imageDTO.setRepimgYn(index == 0 ? "Y" : "N");

                        index++;

                        imageDTOList.add(imageDTO);

                        Image image = new Image();
                        image.updateFestivalImg(imageName, originName, dbImageUrl, festival, imageDTO.getRepimgYn());
                        festivalBoardImageRepository.save(image);

                    } catch (IOException e) {
                        log.info("사진 저장 오류");
                        e.printStackTrace();
                    }
                }
            }
        }else {  //코드 정리할 때 지우기
            log.info("사진이 없어요");
        }
    }

    //자유게시판 이미지 업데이트
    public void updateBoardImg(Board board, MultipartFile[] imageFiles, Long[] delInos) throws IOException {

        int index = 0; // 파일 순서
        List<Image> inos = festivalBoardImageRepository.findByBoard(board);
        boolean allRepimgYn = true;
        //보드에 달린 이미지 전부 가져오기

        if(delInos != null && delInos.length != 0){
            for(Long delIno : delInos){
                for (Image ino : inos){         //가져온 이미지를 하나씩 꺼내서
                    //아이디로 이미지 찾기

                    String imageUrl = ino.getImageUrl();
                    // 이미지의 경로를 꺼내와서

                    //기존 물리적 이미지중 삭제할 파일만 삭제
                    if (!StringUtils.isEmpty(ino.getImageName()) && ino.getIno() == delIno ){
                        fileService.deleteFile(ImgLocation + File.separator + imageUrl
                                + ino.getImageName());
                        //썸네일 파일 삭제
                        fileService.deleteFile(ImgLocation + File.separator + imageUrl
                                + "s_" + ino.getImageName());

                        festivalBoardImageRepository.deleteById(delIno);
                    }

                    List<Image> inoCheck = festivalBoardImageRepository.findByBoard(board);

                    //남아있는 다음 번호의 설정을 썸네일로 바꾸기
                    if (!inoCheck.isEmpty()) {
                        log.info("inoCheck : " + inoCheck);

                        for (Image img : inoCheck) {
                            if (img.getRepimgYn().equals("Y")){
                                allRepimgYn = false;
                            } else {
                                allRepimgYn = true;
                            }
                        }

                    }
                    if (allRepimgYn){
                        Image newRepImg = inoCheck.get(0);
                        log.info(newRepImg);
                        newRepImg.setRepimgYn("Y");
                        festivalBoardImageRepository.save(newRepImg);
                        log.info("작동함 삭제 이후");
                    }

                }
            }
            //먼저 파일 삭제
        }

        List<Image> inoss = festivalBoardImageRepository.findByBoard(board);
        log.info(inoss);

        if (imageFiles[0].getBytes().length != 0 ) {

            for (MultipartFile multipartFile : imageFiles) {

                //이후 파일 업데이트
                if (multipartFile != null && !multipartFile.getContentType().startsWith("image")){
                    log.warn("이미지 파일이 아닙니다.");
                }

                String originName = multipartFile.getOriginalFilename();
                String fileName = originName
                        .substring(originName.lastIndexOf("\\") + 1);
                log.info("originName : " + originName);
                log.info("fileName : " + fileName);

                String imageName = "";
                String imageUrl = "";

                String uuid = UUID.randomUUID().toString();

                //폴더 생성
                String folderPath = makeFolder();

                //저장 파일 "_"로 구분 // 썸네일일시 "s_"
                //원본
                imageName = uuid + "_" + fileName;
                imageUrl = ImgLocation + File.separator + folderPath + File.separator
                        + uuid + "_" + fileName;
                String dbImageUrl = folderPath +  File.separator;
                log.info("저장 경로 : " + imageUrl);

                Path savePath = Paths.get(imageUrl);

                try {
                    //물리적인 파일 저장(원본)
                    multipartFile.transferTo(savePath);

                    //썸네일
                    String thumbnailSaveName = ImgLocation + File.separator + folderPath + File.separator
                            + "s_" + uuid + "_" + fileName;

                    File thumbnailFile = new File(thumbnailSaveName);

                    //물리적인 파일 저장(썸네일)
                    Thumbnailator.createThumbnail(savePath.toFile(), thumbnailFile, 300, 300);

                    //DB에 저장될 DTO
                    ImageDTO imageDTO = new ImageDTO();
                    imageDTO.setImageName(imageName);
                    imageDTO.setImageUrl(dbImageUrl);
                    imageDTO.setBno(board.getBno());

                    if (inoss.isEmpty()){
                        allRepimgYn = true;
                    } else {
                        for (Image ino : inoss) {
                            if (ino.getRepimgYn().equals("Y")){
                                allRepimgYn = false;
                            } else {
                                allRepimgYn = true;
                            }
                        }
                    }

                    log.info("allRepimgYn : " + allRepimgYn);

                    if (index == 0 && allRepimgYn) {
                        log.info("썸네일 설정");
                        imageDTO.setRepimgYn("Y");
                    } else {
                        log.info("썸네일 설정 안 함");
                        imageDTO.setRepimgYn("N");
                    }

                    index++;

                    Image image = new Image();
                    image.updateBoardImg(imageName, originName, dbImageUrl, board, imageDTO.getRepimgYn());
                    festivalBoardImageRepository.save(image);

                } catch (IOException e) {
                    log.info("사진 저장 오류");
                    e.printStackTrace();
                }

            }
        }

    }


    //행사 게시판 이미지 업데이트
    public void updateFestivalImg(Festival festival, List<MultipartFile> festivalImgFileList, Long[] delInos) throws IOException {

        int index = 0; // 파일 순서
        List<Image> inos = festivalBoardImageRepository.findByFestival(festival);
        //보드에 달린 이미지 전부 가져오기
        log.info("이미지 사이즈" + inos.size());
        boolean allRepimgYn = true;

        if(delInos != null && delInos.length != 0){
            for(Long delIno : delInos){
                for (Image ino : inos){         //가져온 이미지를 하나씩 꺼내서
                    //아이디로 이미지 찾기

                    String imageUrl = ino.getImageUrl();
                    // 이미지의 경로를 꺼내와서

                    //기존 물리적 이미지중 삭제할 파일만 삭제
                    if (!StringUtils.isEmpty(ino.getImageName()) && ino.getIno() == delIno){
                        fileService.deleteFile(ImgLocation + File.separator + imageUrl
                                + ino.getImageName());
                        //썸네일 파일 삭제
                        fileService.deleteFile(ImgLocation + File.separator + imageUrl
                                + "s_" + ino.getImageName());

                        festivalBoardImageRepository.deleteById(delIno);
                    }

                    List<Image> inoCheck = festivalBoardImageRepository.findByFestival(festival);

                    //남아있는 다음 번호의 설정을 썸네일로 바꾸기
                    if (!inoCheck.isEmpty()) {
                        log.info("inoCheck : " + inoCheck);

                        for (Image img : inoCheck) {
                            if (img.getRepimgYn().equals("Y")){
                                allRepimgYn = false;
                            } else {
                                allRepimgYn = true;
                            }
                        }

                    }
                    if (allRepimgYn){
                        Image newRepImg = inoCheck.get(0);
                        log.info(newRepImg);
                        newRepImg.setRepimgYn("Y");
                        festivalBoardImageRepository.save(newRepImg);
                        log.info("작동함 삭제 이후");
                    }

//                    if(ino.getRepimgYn().equals("Y") && ino.getIno() == delIno && !festivalImgFileList.isEmpty() ){
//                        log.info("대표 이미지 삭제");
//
//                        fileService.deleteFile(ImgLocation + File.separator + imageUrl
//                                + ino.getImageName());
//                        //썸네일 파일 삭제
//                        fileService.deleteFile(ImgLocation + File.separator + imageUrl
//                                + "s_" + ino.getImageName());
//
//                        festivalBoardImageRepository.deleteById(delIno);
//
//                    }
                }
            }
            //먼저 파일 삭제

        }
        List<Image> inoss = festivalBoardImageRepository.findByFestival(festival);

        if (festivalImgFileList != null && !festivalImgFileList.isEmpty()) {

            for (MultipartFile multipartFile : festivalImgFileList) {
                if (multipartFile.getBytes().length != 0) {

                    if (multipartFile != null && !multipartFile.getContentType().startsWith("image")){
                        log.warn("이미지 파일이 아닙니다.");
                    }

                    String originName = multipartFile.getOriginalFilename();
                    String fileName = originName
                            .substring(originName.lastIndexOf("\\") + 1);
                    log.info("originName : " + originName);
                    log.info("fileNmae : " + fileName);

                    String imageName = "";
                    String imageUrl = "";

                    String uuid = UUID.randomUUID().toString();

                    //폴더 생성
                    String folderPath = makeFolder();

                    //저장 파일 "_"로 구분 // 썸네일일시 "s_"
                    //원본
                    imageName = uuid + "_" + fileName;
                    imageUrl = ImgLocation + File.separator + folderPath + File.separator
                            + uuid + "_" + fileName;
                    String dbImageUrl = folderPath +  File.separator;
                    log.info("저장 경로 : " + imageUrl);

                    Path savePath = Paths.get(imageUrl);

                    try {
                        //물리적인 파일 저장(원본)
                        multipartFile.transferTo(savePath);

                        //썸네일
                        String thumbnailSaveName = ImgLocation + File.separator + folderPath + File.separator
                                + "s_" + uuid + "_" + fileName;

                        File thumbnailFile = new File(thumbnailSaveName);

                        //물리적인 파일 저장(썸네일)
                        Thumbnailator.createThumbnail(savePath.toFile(), thumbnailFile, 300, 300);

                        //DB에 저장될 DTO
                        ImageDTO imageDTO = new ImageDTO();
                        imageDTO.setImageName(imageName);
                        imageDTO.setImageUrl(dbImageUrl);
                        imageDTO.setFno(festival.getFno());

                        //엔티티로 엔티티 검색 // 페스티벌를 참조하는 이미지 List
                        if (inoss.isEmpty()){
                            allRepimgYn = true;
                        } else {
                            for (Image ino : inoss) {
                                if (ino.getRepimgYn().equals("Y")){
                                    allRepimgYn = false;
                                } else {
                                    allRepimgYn = true;
                                }
                            }
                        }

                        log.info("allRepimgYn : " + allRepimgYn);

                        if (index == 0 && allRepimgYn) {
                            log.info("썸네일 설정");
                            imageDTO.setRepimgYn("Y");
                        } else {
                            log.info("썸네일 설정 안 함");
                            imageDTO.setRepimgYn("N");
                        }

                        index++;

                        Image image = new Image();
                        image.updateFestivalImg(imageName, originName, dbImageUrl, festival, imageDTO.getRepimgYn());
                        festivalBoardImageRepository.save(image);

                    } catch (IOException e) {
                        log.info("사진 저장 오류");
                        e.printStackTrace();
                    }
                }
            }
        }else {  //코드 정리할 때 지우기
            log.info("사진이 없어요");
        }

    }


    //이미지 삭제
    public void deleteImage (Long ino) throws Exception {
        Image savedImage = festivalBoardImageRepository
                .findById(ino).orElseThrow(EntityNotFoundException::new);

        if (!StringUtils.isEmpty(savedImage.getImageName())){
            fileService.deleteFile(ImgLocation + File.separator + savedImage.getImageUrl()
                    + savedImage.getImageName());
            fileService.deleteFile(ImgLocation + File.separator + savedImage.getImageUrl()
                    + "s_" + savedImage.getImageName());

            festivalBoardImageRepository.deleteById(savedImage.getIno());
        }
    }


}
