package com.example.matcha.controller;

import com.example.matcha.dto.PageRequestDTO;
import com.example.matcha.dto.PageResponseDTO;
import com.example.matcha.dto.PromotionDTO;
import com.example.matcha.repository.PromotionRepository;
import com.example.matcha.service.MemberUserService;
import com.example.matcha.service.PromotionImageService;
import com.example.matcha.service.PromotionService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.security.Principal;
import java.util.*;

@Controller
@RequiredArgsConstructor
@Log4j2
@RequestMapping("/promotion")
public class PromotionController {

    private final PromotionService promotionService;


    @GetMapping("/register")
    public void promotionRegister(PromotionDTO promotionDTO){

    }

    @PostMapping("/register")
    public String promotionRegisterP(
            @Valid PromotionDTO promotionDTO,
            BindingResult bindingResult,
            @RequestParam("uploadFiles") List<MultipartFile> uploadFiles,  // 파일 목록을 List로 받아옴
            Model model,
        Principal principal) {

        String email = principal.getName();  // 현재 로그인한 사용자의 이메일을 가져옴

        if (bindingResult.hasErrors()) {
            log.info("들어온 dto값"+promotionDTO);
            model.addAttribute("error",bindingResult.getAllErrors());
            return "promotion/register";
        }


        try {
            // 프로모션 등록 서비스 호출
             promotionService.register(promotionDTO, email, uploadFiles);  // 파일 목록을 추가로 전달
        } catch (IOException e) {
            log.error("파일 업로드 중 오류 발생", e);
            model.addAttribute("errorMessage", "홍보등록중 에러가 발생하였습니다. ");
            return "promotion/register";  // 파일 업로드 오류가 발생하면 등록 페이지로 돌아감
        }


        log.info("레지스터 컨트롤러에 들어온 카테고리 : "+promotionDTO.getCategory());


        return "redirect:/promotion/list?category="+promotionDTO.getCategory();  // 등록 후 리스트 페이지로 리다이렉트
    }

    @GetMapping({"/list", "/list/{page}"})
    public String promotionList(
        @PathVariable(value = "page", required = false) Optional<Integer> page,
        @RequestParam(value = "category", required = false) String category,
        PageRequestDTO pageRequestDTO,
        Model model) {


        // 페이지 번호 설정
        pageRequestDTO.setPage(page.orElse(pageRequestDTO.getPage()));
        // 서비스 호출
        PageResponseDTO<PromotionDTO> promotionDTOPageResponseDTO = promotionService.list(pageRequestDTO, category);

        log.info(promotionDTOPageResponseDTO.getDTOList());
        // 모델에 데이터 추가

        model.addAttribute("promotionDTOPageResponseDTO", promotionDTOPageResponseDTO);
        model.addAttribute("category", category); // 카테고리 추가
        model.addAttribute("pageRequestDTO", pageRequestDTO);

        return "promotion/list";
    }

    @PostMapping("/incrementViewCount")
    public ResponseEntity<Void> incrementViewCount(@RequestBody Map<String, Long> request) {
        Long pno = request.get("pno");
        log.info(pno);
        if (pno != null) {
            promotionService.incrementViewCount(pno);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/read")
    public String promotionRead(@RequestParam Long pno, HttpSession session, Model model) {
        PromotionDTO promotionDTO = promotionService.read(pno);
        log.info("read 컨트롤러: " + promotionDTO.getWriter());
        log.info("read 세션: " + session);
        log.info(promotionDTO.getCategory());

        log.info(promotionDTO.getImageDTOList());

        model.addAttribute("nickName", session.getAttribute("nickName"));
        model.addAttribute("promotionDTO", promotionDTO);

        return "promotion/read";
    }

    @GetMapping("/modify")
    public String promotionModify(@RequestParam Long pno, HttpSession session, Model model) {
        PromotionDTO promotionDTO = promotionService.read(pno);
        log.info("modify 컨트롤러: " + promotionDTO.getWriter());
        log.info("modify 세션: " + session);
        log.info(promotionDTO.getCategory());

        model.addAttribute("nickName", session.getAttribute("nickName"));
        model.addAttribute("promotionDTO", promotionDTO);

        return "promotion/modify";
    }


    @PostMapping("/modify")
    public String promotionModify(
        @Valid PromotionDTO promotionDTO,
        BindingResult bindingResult,
        @RequestParam(value = "uploadFiles", required = false) List<MultipartFile> uploadFiles,
        @RequestParam(required = false) List<Long> delInoList,
        Model model,
        Long pno) throws IOException {

        if (bindingResult.hasErrors()) {
            model.addAttribute("promotionDTO", promotionDTO); // 수정 페이지로 돌아갈 때 DTO를 다시 전달
            return "promotion/modify";
        }

        log.info("모디파이 컨트롤러 : " + promotionDTO.getWorkTime());
        log.info("모디파이 컨트롤러 : " + promotionDTO.getWorkTime2());

        try {
            // 파일이 있는 경우만 처리, 그렇지 않으면 빈 리스트로 처리
            if (uploadFiles != null && !uploadFiles.isEmpty()) {
                promotionService.modify(promotionDTO, uploadFiles, delInoList);
            } else {
                promotionService.modify(promotionDTO, Collections.emptyList(), delInoList); // 파일이 없는 경우 빈 리스트로 전달
            }
        } catch (IOException e) {
            log.error("파일 업로드 중 오류 발생", e);
            model.addAttribute("errorMessage", "파일 업로드 중 오류가 발생했습니다.");
            model.addAttribute("promotionDTO", promotionDTO);
            return "promotion/modify";
        }

        return "redirect:/promotion/read?pno=" + pno;
    }



    @PostMapping("/remove")
    public String promotionRemove(Long pno) throws IOException {
        log.info("들어온 pno:"+pno);
        promotionService.remove(pno);
        return "redirect:/promotion/list";
    }






}//class