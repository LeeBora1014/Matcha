package com.example.matcha.controller;


import com.example.matcha.dto.*;
import com.example.matcha.entity.Reserve;
import com.example.matcha.service.MemberUserService;
import com.example.matcha.service.PromotionService;
import com.example.matcha.service.ReserveService;
import jakarta.persistence.EntityNotFoundException;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.thymeleaf.standard.expression.Each;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@Log4j2
@RequestMapping("/reserve")
public class ReserveController {

    private final ReserveService reserveService;
    private  final PromotionService promotionService;
    private  final MemberUserService memberUserService;


    @GetMapping("/request")
    public String reserveRequest(@RequestParam("pno") Long pno,Model model) {
        log.info("받아온 pno :" + pno);
        PromotionDTO promotionDTO = promotionService.read(pno);
        model.addAttribute("promotionDTO",promotionDTO);

        model.addAttribute("reserveDTO",new ReserveDTO());
        return "/reserve/request";
       }

    @PostMapping("/request")
    public String reserveRequestP(@Valid @ModelAttribute ReserveDTO reserveDTO, BindingResult bindingResult,
                                  @RequestParam Long pno, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        log.info("받아온 pno: " + pno);
        // 세션에서 작성자(nickName) 가져오기
        String writer = (String) session.getAttribute("nickName");

        // 유효성 검사 오류가 있는 경우
        if (bindingResult.hasErrors()) {

            model.addAttribute("promotionDTO", promotionService.read(pno));
            return "reserve/request";  // 유효성 검사 오류가 있는 경우 등록 페이지로 돌아감
        }

        reserveDTO.setPno(pno);


        // 서비스 메소드 호출
        reserveService.register(reserveDTO, writer);
        redirectAttributes.addFlashAttribute("message", "예약이 성공적으로 완료되었습니다!");
        // 리다이렉트 시 예약 리스트 페이지로 이동
      return "redirect:/reserve/listOf";
    }


    @GetMapping("/list")
    public String reserveList(@RequestParam(name = "page", defaultValue = "1") int page,
                              @RequestParam(name = "size", defaultValue = "10") int size,
                              Model model) {

        PageRequestDTO pageRequestDTO = PageRequestDTO.builder()
            .page(page)
            .size(size)
            .build();

        PageResponseDTO<ReserveDTO> pageResponseDTO = reserveService.getAllReserves(pageRequestDTO);

        model.addAttribute("reserveDTOList", pageResponseDTO.getDTOList());
        model.addAttribute("pageResponseDTO", pageResponseDTO);

        return "reserve/list"; // 뷰 이름 반환
    }
    @ResponseBody
    @PostMapping("/remove")
    public ResponseEntity reserveRemove(Long reno) {

        log.info("컨트롤러 삭제부분 들어온 reno :"+reno);


        try {
            reserveService.remove(reno);
        } catch (EntityNotFoundException e) {
            return new ResponseEntity<String>("잘못된 접근입니다.", HttpStatus.OK);
        }

        return new ResponseEntity<String>("성공", HttpStatus.OK);

    }

    @GetMapping("/answer")
    public String reserveAnswer(@RequestParam("reno") Long reno, Model model) {
        ReserveDTO reserveDTO =reserveService.read(reno);
        model.addAttribute("reserveDTO",reserveDTO);
        return "reserve/answer";
    }

    @PostMapping("/answer")
    public String reserveAnswerP(ReserveDTO reserveDTO, Model model,
                                 @RequestParam("reno") Long reno) {
        log.info("reserve포스트 reno:"+reno);
        log.info("answer 들어온 dto 값"+reserveDTO);

        model.addAttribute("reserveDTO", reserveService.answer(reserveDTO,reno));

        return "redirect:/reserve/reserveList";
    }

    @GetMapping("/read")
    public void reserveRead(@RequestParam("reno") Long reno, Model model) {

        log.info(reno);
        ReserveDTO reserveDTO =reserveService.read(reno);
        model.addAttribute("reserveDTO",reserveDTO);
    }

    @GetMapping("/listOf")
    public void listOfMember(Principal principal, Model model){
        MemberUserDTO memberUserDTO = memberUserService.read(principal.getName());
        List<Reserve> reserves = reserveService.getMemberReserve(memberUserDTO.getNickName());
        model.addAttribute("memberUserDTO", memberUserDTO);
        model.addAttribute("reserves", reserves);
    }

    @GetMapping("/reserveList")
    public void listOfPromotion(Principal principal, Model model){
        MemberUserDTO memberUserDTO = memberUserService.read(principal.getName());
        List<Reserve> reserves = reserveService.getReserveOfPromotion(memberUserDTO.getNickName());
        model.addAttribute("memberUserDTO", memberUserDTO);
        model.addAttribute("reserves", reserves);
    }

}
