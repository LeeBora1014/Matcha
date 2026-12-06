package com.example.matcha.controller;

import com.example.matcha.dto.MemberUserDTO;
import com.example.matcha.service.MemberUserService;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.UnsupportedEncodingException;
import java.security.Principal;

@Controller
@RequiredArgsConstructor
@Log4j2
@RequestMapping("/login/")
public class MemberLoginController {

    private final MemberUserService memberUserService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String login(){
        return "/login/login";
    }
    @GetMapping("/session")
    public String loginSession(Principal principal, HttpServletRequest httpServletRequest){
        try {
            HttpSession session = httpServletRequest.getSession(true);
            log.info(session + " get nickName 전");
            // principal.getName는   내부적으로 costom.getName() 를 사용  //auth2에 getname
            session.setAttribute("nickName", memberUserService.read(principal.getName()).getNickName());
            session.setAttribute("role", memberUserService.read(principal.getName()).getRole().name());
            log.info(session + "이거 값 나오나???");
            log.info(principal.getName() + "이거 값 나오나???");
        } catch (UsernameNotFoundException e) {
            log.info("유저정보 읽기 실패");
            return "null"; 
        }
        return "redirect:/";
    }

    @GetMapping("/error")
    public String loginError(Model model){

        model.addAttribute("loginErrorMsg", "아이디 또는 비밀번호를 확인해주세요");

        return "/login/login";
    }

    @GetMapping("/findId")
    public void findId(){
    }

    @PostMapping("/findId")
    @ResponseBody
    public ResponseEntity<MemberUserDTO> findId(@RequestParam String name, @RequestParam String phoneNumber) {
        MemberUserDTO result = memberUserService.findId(name, phoneNumber);
        log.info(result);
        if (result != null) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping("/findPw")
    public void findPw(){
    }

    @PostMapping("/findPw")
    public ResponseEntity<Void> findPwP(@RequestParam String email,
                          @RequestParam String name,
                          @RequestParam String phoneNumber) throws MessagingException, UnsupportedEncodingException {
        boolean isPasswordReset = memberUserService.resetPasswordAndSendEmail(email, name, phoneNumber);
        if (isPasswordReset) {
            return ResponseEntity.ok().build(); // 200 OK
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build(); // 404 Not Found
        }
    }

    @GetMapping("/newPw")
    public void newPw(){
    }

    @PostMapping("/newPw")
    public String newPwP(Principal principal, String password, String newPassword, Model model, RedirectAttributes redirectAttributes){
        MemberUserDTO memberUserDTO = memberUserService.read(principal.getName());
        model.addAttribute("memberUserDTO", memberUserDTO);
        if (passwordEncoder.matches(password, memberUserDTO.getPassword())){
            memberUserService.newPassword(memberUserDTO, newPassword);
            redirectAttributes.addFlashAttribute("message", "변경이 완료되었습니다");
            return "redirect:/login/newPw";
        } else {
            model.addAttribute("errorMessage", "변경 실패");
            return "login/newPw";
        }
    }
}
