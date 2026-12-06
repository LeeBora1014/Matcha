package com.example.matcha.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Log4j2
public class FileService {

    //파일 저장 경로
    public String uploadFile(String uploadPath, String originName,
                             byte[] fileDate) throws IOException {

        UUID uuid = UUID.randomUUID();

        String extension = originName.substring(originName.indexOf("."));
        log.info("파일명 . 확장자 제외 : " + extension);

        //중복저장 방지
        String savedFileName = uuid.toString() + extension;

        //전체 경로
        String fileUpLoadFullUrl = uploadPath + "/" + savedFileName;

        //물리적인 파일 저장
        FileOutputStream fos = new FileOutputStream(fileUpLoadFullUrl);

        //만든 객체 저장
        fos.write(fileDate);

        //자원 해제
        fos.close();

        //uuid + 파일명
        return savedFileName;
    }

    //파일 삭제
    public void deleteFile (String filePath) {
        File deleteFile = new File(filePath);
        //추상 경로에 파일이나 디렉토리가 존재하는지 테스트
        //exists() 반환타입 boolean

        if (deleteFile.exists()){
            deleteFile.delete(); //삭제
            log.info("파일을 삭제하였습니다.");
        } else {
            log.info("파일이 존재하지 않습니다.");
        }
    }


}
