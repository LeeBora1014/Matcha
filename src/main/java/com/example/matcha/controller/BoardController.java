package com.example.matcha.controller;

import com.example.matcha.dto.BoardDTO;
import com.example.matcha.dto.BoardSearchDTO;
import com.example.matcha.service.BoardService;
import com.example.matcha.service.FestivalBoardImageService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.boot.web.servlet.server.Session;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.security.Principal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@Log4j2
@RequestMapping("/board")
public class BoardController {

    private final BoardService boardService;

    @GetMapping("/register")
    public void boardRegister (HttpSession session, Model model) {
        model.addAttribute("writer", session.getAttribute("nickName"));
    }

    @PostMapping("/register")
    public String boardRegisterP (@Valid BoardDTO boardDTO,
                                  BindingResult bindingResult,
                                  RedirectAttributes redirectAttributes,
                                  MultipartFile[] imageFiles) throws IOException {
        log.info("받은 boardDTO : " + boardDTO);

        if (bindingResult.hasErrors()){
            log.info(bindingResult.getAllErrors());
            log.info("행사 홍보 게시글 등록 에러 발생 : " + boardDTO);
            redirectAttributes.addFlashAttribute("result", "게시글 등록에 실패했습니다. 내용을 다시 한번 확인해주세요.");
            return "redirect:/board/register";
        }


        log.info("받은 imgFile : " + Arrays.toString(imageFiles));
        for (MultipartFile multipartFile : imageFiles){
            log.info(multipartFile.getOriginalFilename());
        }


        boardService.register(boardDTO, imageFiles);

        redirectAttributes.addFlashAttribute("result", "게시글이 등록되었습니다.");

        return "redirect:/board/list?category="+boardDTO.getCategory();
    }

    @GetMapping({"/list", "/list/{page}"})
    public String boardList (BoardSearchDTO boardSearchDTO,
                             @PathVariable("page") Optional<Integer> page,
                             Model model) {

        List<BoardDTO> noticeList = boardService.findNoitce();

        //List<BoardDTO> boardDTOList = boardService.findCategory(boardSearchDTO.getCategory());

        Pageable pageable =
                PageRequest.of(page.isPresent() ? page.get() : 0, 10);

        Page<BoardDTO> boardDTOList = boardService.boardSearchList(boardSearchDTO, pageable);
        boardDTOList.forEach(boardDTO -> log.info(boardDTO));

        model.addAttribute("boardDTOList", boardDTOList);
        model.addAttribute("boardSearchDTO", boardSearchDTO);
        model.addAttribute("maxPage", 10);
        model.addAttribute("noticeList", noticeList);

        return "board/list";
    }

    @GetMapping("/read/{bno}")
    public String boardRead (@PathVariable("bno") Long bno, Model model, Principal principal) {
        log.info("bno : " + bno);
        BoardDTO boardDTO = boardService.boardRead(bno);
        model.addAttribute("boardDTO", boardDTO);

        return "board/read";
    }

    @ResponseBody
    @PostMapping("/click")
    public ResponseEntity<String> click (Long bno) {
       boardService.boardClick(bno);
       return new ResponseEntity("증가", HttpStatus.OK);
    }

    @GetMapping("/modify")
    public String boardModify (Long bno, Model model) {
        BoardDTO boardDTO = boardService.boardRead(bno);
        log.info(boardDTO);
        model.addAttribute("boardDTO", boardDTO);

        return "board/modify";
    }


    @PostMapping("/modify")
    public String boardModifyP (@Valid BoardDTO boardDTO,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes,
                                MultipartFile[] imageFiles, Long[] delInos) throws IOException {

        log.info("DTO : " + boardDTO);



        if (bindingResult.hasErrors()){
            log.info("자유게시판 오류 : " + bindingResult.hasErrors());
            redirectAttributes.addFlashAttribute("result", "게시글 수정에 실패했습니다. 내용을 다시 한번 확인해주세요.");
            return "redirect:/board/modify/" + boardDTO.getBno();
        }

        boardService.boardModify(boardDTO, imageFiles ,delInos);

        redirectAttributes.addFlashAttribute("result", "게시글이 수정되었습니다.");

        return "redirect:/board/list?category="+boardDTO.getCategory();
    }

    @PostMapping("/remove")
    public String boardRemove (BoardDTO boardDTO, RedirectAttributes redirectAttributes) throws Exception {
        log.info("bno : " + boardDTO.getCategory());

        boardService.boardRemove(boardDTO.getBno());

        redirectAttributes.addFlashAttribute("result", "게시글이 삭제되었습니다.");

        return "redirect:/board/list?category="+boardDTO.getCategory();
    }



}
