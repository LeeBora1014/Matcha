package com.example.matcha.service;

import com.example.matcha.dto.*;
import com.example.matcha.entity.Board;
import com.example.matcha.entity.Festival;
import com.example.matcha.entity.Image;
import com.example.matcha.repository.BoardRepository;
import com.example.matcha.repository.FestivalBoardImageRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Log4j2
public class BoardService {

    private final BoardRepository boardRepository;
    private final FestivalBoardImageService festivalBoardImageService;
    private final FestivalBoardImageRepository festivalBoardImageRepository;
    private final ModelMapper modelMapper;

    public void register(BoardDTO boardDTO, MultipartFile[] imageFiles) throws IOException {
        log.info("서비스에 들어온 값 : " + boardDTO);

        Board board = Board.of(boardDTO);
        log.info("변환된 board : " + board);
        festivalBoardImageService.saveBoardImg(board, imageFiles);
        boardRepository.save(board);
    }

    //기본 목록
    public List<BoardDTO> list (){
        List<Board> boardList = boardRepository.findAll();
        List<BoardDTO> boardDTOList = boardList.stream()
                .map(board -> modelMapper.map(board, BoardDTO.class))
                .collect(Collectors.toList());

        return boardDTOList;
    }

    //공지만 찾기
    public List<BoardDTO> findNoitce () {
        List<Board> boardList = boardRepository.findNotice();
        List<BoardDTO> boardDTOList = boardList.stream()
                .map(board -> modelMapper.map(board, BoardDTO.class))
                .collect(Collectors.toList());

        return boardDTOList;
    }

    //카테고리별 찾기
    public List<BoardDTO> findCategory(String category) {
        List<Board> boardList = boardRepository.findByCategoryOrderByRegDateDesc(category);
        List<BoardDTO> boardDTOList = boardList.stream()
                .map(board -> modelMapper.map(board, BoardDTO.class))
                .collect(Collectors.toList());

        return boardDTOList;
    }

    //검색 기능+페이징처리 찾기
    public Page<BoardDTO> boardSearchList (BoardSearchDTO boardSearchDTO, Pageable pageable) {
        return boardRepository.searchBoard(boardSearchDTO, pageable);
    }


    //자유게시판 게시글 상세보기
    public BoardDTO boardRead(Long bno){
        Board board = boardRepository.findById(bno)
                .orElseThrow(EntityNotFoundException::new);
        BoardDTO boardDTO = BoardDTO.of(board);
        log.info("boardDTO : " + boardDTO);

        List<Image> imageList = festivalBoardImageRepository.findByBoard(board);
        imageList.forEach(image -> log.info(image));

        List<ImageDTO> imageDTOList = imageList.stream()
                //.map(image -> modelMapper.map(image, ImageDTO.class).setBno(image.getBoard().getBno()))
                .map(image -> modelMapper.map(image, ImageDTO.class))
                .collect(Collectors.toList());

        imageDTOList.forEach(imageDTO -> log.info(imageDTO));

        boardDTO.setImageDTOList(imageDTOList);

        return boardDTO;
    }

    //자유게시판 조회수 증가
    public void boardClick(Long bno){
        Board board = boardRepository.findById(bno)
                .orElseThrow(EntityNotFoundException::new);

        int view = board.getViewCount();
        log.info("view1 :" + board.getViewCount());
        view += 1;

        board.setViewCount(view);
        log.info("view2 :" + board.getViewCount());


    }

    //게시글 수정
    public void boardModify(BoardDTO boardDTO, MultipartFile[] imageFiles, Long[] delInos) throws IOException {
        log.info("서비스 DTO : " + boardDTO);

        Board board = Board.of(boardDTO);
        festivalBoardImageService.updateBoardImg(board, imageFiles, delInos);
        boardRepository.save(board);
    }

    //게시글 삭제
    public void boardRemove(Long bno) throws Exception {

        List<Image> imageList = festivalBoardImageRepository.findByBoardBno(bno);
        for (Image image : imageList) {
            festivalBoardImageService.deleteImage(image.getIno());
        }
        boardRepository.deleteById(bno);
    }

}
