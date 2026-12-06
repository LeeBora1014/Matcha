package com.example.matcha.controller;

import com.example.matcha.dto.FestivalDTO;
import com.example.matcha.dto.FestivalSearchDTO;
import com.example.matcha.dto.PageRequestDTO;
import com.example.matcha.dto.PageResponseDTO;
import com.example.matcha.entity.Festival;
import com.example.matcha.service.FestivalBoardImageService;
import com.example.matcha.service.FestivalService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@Log4j2
@RequestMapping("/festival")
public class FestivalController {

    private final FestivalService festivalService;

    @GetMapping("/register")
    public void festivalRegister (HttpSession session, Model model) {
        model.addAttribute("writer", session.getAttribute("nickName"));
    }

    @PostMapping("/register")
    public String festivalRegisterP (@Valid FestivalDTO festivalDTO,
                                     BindingResult bindingResult,
                                     RedirectAttributes redirectAttributes,
                                     @RequestParam("festivalImgFile") List<MultipartFile> festivalImgFileList) throws IOException {
        log.info("받은 festivalDTO : " + festivalDTO);

        if (bindingResult.hasErrors()){
            log.info(bindingResult.getAllErrors());
            log.info("행사 홍보 게시글 등록 에러 발생 : " + festivalDTO);

            redirectAttributes.addFlashAttribute("result", "게시글 등록에 실패했습니다. 내용을 다시 한번 확인해주세요.");
            return "redirect:/festival/register";
        }

        festivalService.register(festivalDTO, festivalImgFileList);

        redirectAttributes.addFlashAttribute("result", "게시글이 등록되었습니다.");

        return "redirect:/festival/list";
    }

    @GetMapping({"/list", "/list/{page}"})
    public String festivalList (FestivalSearchDTO festivalSearchDTO,
                              @PathVariable("page") Optional<Integer> page,
                              Model model) {
        //PageResponseDTO<FestivalDTO> pageResponseDTO = festivalService.searchList(pageRequestDTO);
        //log.info(pageResponseDTO);

        log.info("festivalSearchDTO : " + festivalSearchDTO);
        log.info("page : " + page);

        Pageable pageable =
                PageRequest.of(page.isPresent() ? page.get() : 0, 10);

        Page<FestivalDTO> festivalDTOS = festivalService.festivalSearchList(festivalSearchDTO, pageable);

        log.info(festivalDTOS);

        model.addAttribute("festivalDTOS", festivalDTOS);
        model.addAttribute("festivalSearchDTO", festivalSearchDTO);
        model.addAttribute("maxPage", 10);

        return "festival/list";
    }

    @GetMapping("/read/{fno}")
    public String festivalRead (@PathVariable("fno") Long fno, Model model) {
        FestivalDTO festivalDTO = festivalService.festivalRead(fno);
        log.info(festivalDTO);
        model.addAttribute("festivalDTO", festivalDTO);

        return "festival/read";
    }

    @ResponseBody
    @PostMapping("/click")
    public ResponseEntity<String> click (Long fno) {
        festivalService.festivalClick(fno);
        return new ResponseEntity("증가", HttpStatus.OK);
    }

    @GetMapping("/modify")
    public String festivalModify (Long fno, Model model) {
        FestivalDTO festivalDTO = festivalService.festivalRead(fno);
        log.info(festivalDTO);
        model.addAttribute("festivalDTO", festivalDTO);

        return "festival/modify";
    }

    @PostMapping("/modify")
    public String festivalModifyP (@Valid FestivalDTO festivalDTO,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes,
                                   @RequestParam("festivalImgFile") List<MultipartFile> festivalImgFileList,
                                   Long[] delInos) throws IOException {

        log.info("받은 festivalDTO" + festivalDTO);

        if (bindingResult.hasErrors()){
            log.info("행사 수정 오류 : " + bindingResult.hasErrors());
            redirectAttributes.addFlashAttribute("result", "게시글 수정에 실패했습니다. 내용을 다시 한번 확인해주세요.");
            return "redirect:/festival/modify/" + festivalDTO.getFno();
        }

        festivalService.festivalModify(festivalDTO, festivalImgFileList, delInos);

        redirectAttributes.addFlashAttribute("result", "게시글이 수정되었습니다.");

        return "redirect:/festival/list";
    }

    @PostMapping("/remove")
    public String festivalRemove (Long fno, RedirectAttributes redirectAttributes) throws Exception {

        log.info("받은 fno : " + fno);

        festivalService.festivalRemove(fno);

        redirectAttributes.addFlashAttribute("result", "게시글이 삭제되었습니다.");

        return "redirect:/festival/list";
    }


}
