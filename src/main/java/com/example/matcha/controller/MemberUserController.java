package com.example.matcha.controller;

import com.example.matcha.dto.MemberUserDTO;
import com.example.matcha.dto.PageRequestDTO;
import com.example.matcha.dto.PageResponseDTO;
import com.example.matcha.entity.*;
import com.example.matcha.repository.MemberUserRepository;
import com.example.matcha.service.MemberUserService;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.UnsupportedEncodingException;
import java.net.Authenticator;
import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
@Log4j2
@RequestMapping("/members/")
public class MemberUserController {

    private final PasswordEncoder passwordEncoder;
    private final MemberUserService memberUserService;
    private final MemberUserRepository memberUserRepository;

    @GetMapping("/register")
    public String memberRegister(Model model){


        model.addAttribute("memberUserDTO", new MemberUserDTO());
        return "/members/register";
    }

    @GetMapping("/registerAdmin")
    public String memberRegisterAdmin(Model model){
        model.addAttribute("memberUserDTO", new MemberUserDTO());
        return "/members/registerAdmin";
    }

    @PostMapping("/register")
    public String memberRegisterP(@Valid MemberUserDTO memberUserDTO, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes, HttpSession session){
        if (bindingResult.hasErrors()){
            return "members/register";
        }
        Boolean isVerified = (Boolean) session.getAttribute("isVerified");
        if (isVerified == null || !isVerified) {
            redirectAttributes.addFlashAttribute("errorMsg", "이메일 인증이 필요합니다.");
            return "redirect:/members/register";
        }
        if (!memberUserDTO.getPassword().equals(memberUserDTO.getPassword2())){
            bindingResult.rejectValue("password2", "passwordInCorrect", "비밀번호가 일치하지 않습니다");
        }
        try {
            MemberUser memberUser = MemberUser.createMember(memberUserDTO, passwordEncoder);
            memberUserService.registerMember(memberUser);
        } catch (IllegalStateException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/members/register";
        }
        return "redirect:/";
    }

    @PostMapping("/registerAdmin")
    public String memberRegisterPAdmin(@Valid MemberUserDTO memberUserDTO, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes, HttpSession session){
        if (bindingResult.hasErrors()){
            return "members/registerAdmin";
        }
        Boolean isVerified = (Boolean) session.getAttribute("isVerified");
        if (isVerified == null || !isVerified) {
            redirectAttributes.addFlashAttribute("errorMsg", "이메일 인증이 필요합니다.");
            return "redirect:/members/registerAdmin";
        }
        if (!memberUserDTO.getPassword().equals(memberUserDTO.getPassword2())){
            bindingResult.rejectValue("password2", "passwordInCorrect", "비밀번호가 일치하지 않습니다");
        }
        try {
            MemberUser memberUser = MemberUser.createMember(memberUserDTO, passwordEncoder);
            memberUserService.registerMember(memberUser);
        } catch (IllegalStateException e){
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/members/registerAdmin";
        }
        return "redirect:/";
    }

    @PostMapping("/sendVerificationCode")
    @ResponseBody
    public String sendVerificationCode(@RequestParam String email, RedirectAttributes redirectAttributes, HttpSession session) throws MessagingException, UnsupportedEncodingException {
        // 인증번호 생성 및 이메일 발송
        try {
            String verificationCode = memberUserService.generateVerificationCode();
            memberUserService.sendVerificationCode(email, verificationCode);
            session.setAttribute("verificationCode", verificationCode);
            return "이메일 발송이 완료되었습니다";
        } catch (IllegalStateException e){
            return e.getMessage();
        }
    }

    @PostMapping("/verifyCode")
    @ResponseBody
    public String verifyCode(@RequestParam String code, HttpSession session) {
        String sessionCode = (String) session.getAttribute("verificationCode");
        if (sessionCode != null && sessionCode.equals(code)) {
            session.setAttribute("isVerified", true);
            return "verified";
        }
        return "unverified";
    }

    @GetMapping("/terms")
    public void memberTerms(){

    }

    @GetMapping("/list")
    public void memberList(PageRequestDTO pageRequestDTO, Model model){
        PageResponseDTO<MemberUserDTO> pageResponseDTO = memberUserService.selectAll(pageRequestDTO);
        model.addAttribute("pageResponseDTO", pageResponseDTO);
    }

    @GetMapping("/read")
    public void memberRead(Principal principal, Model model){
        MemberUserDTO memberUserDTO = memberUserService.read(principal.getName());
        List<Board> boards = memberUserService.getMemberBoards(memberUserDTO.getNickName());
        List<Festival> festivals = memberUserService.getMemberFestival(memberUserDTO.getNickName());
        List<Promotion> promotions = memberUserService.getMemberPromotion(memberUserDTO.getNickName());
        List<Reply> replies = memberUserService.getMemberReply(memberUserDTO.getNickName());
        model.addAttribute("memberUserDTO", memberUserDTO);
        model.addAttribute("boards", boards);
        model.addAttribute("festivals", festivals);
        model.addAttribute("promotions", promotions);
        model.addAttribute("replies", replies);
    }

    @GetMapping("/modify")
    public void memberModify(Principal principal, Model model){
        MemberUserDTO memberUserDTO = memberUserService.read(principal.getName());
        log.info(memberUserDTO);
        model.addAttribute("memberUserDTO", memberUserDTO);
    }

    @PostMapping("/modify")
    public String memberModifyP(MemberUserDTO memberUserDTO, Model model, Principal principal, HttpServletRequest httpServletRequest, RedirectAttributes redirectAttributes){
        try {
            // 회원 정보 수정 시도
            memberUserService.modify(memberUserDTO);

            // 세션에 닉네임 업데이트
            HttpSession session = httpServletRequest.getSession(true);
            session.setAttribute("nickName", memberUserService.read(principal.getName()).getNickName());

            return "redirect:/members/read";

        } catch (IllegalArgumentException e) {
            // 닉네임 중복 등으로 인한 예외 처리
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/members/modify"; // 회원 수정 페이지로 리턴 (닉네임 중복 오류 메시지 포함)

        }
    }

    @GetMapping("/remove")
    public String memberRemove(@RequestParam("uno") Long uno){
        memberUserService.remove(uno);
        return "redirect:/login/logout";
    }


}
