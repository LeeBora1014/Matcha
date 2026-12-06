package com.example.matcha.service;

import com.example.matcha.constant.Role;
import com.example.matcha.dto.MemberUserDTO;
import com.example.matcha.dto.PageRequestDTO;
import com.example.matcha.dto.PageResponseDTO;
import com.example.matcha.entity.*;
import com.example.matcha.repository.*;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.hibernate.Session;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.net.Authenticator;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Log4j2
public class MemberUserService implements UserDetailsService {

    private final MemberUserRepository memberUserRepository;
    private final MemberUserSearchService memberUserSearchService;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    @org.springframework.beans.factory.annotation.Value("${spring.mail.username}")
    private String senderEmail;
    private final BoardRepository boardRepository;
    private final PromotionRepository promotionRepository;
    private final FestivalRepository festivalRepository;
    private final ReplyRepository replyRepository;


    public MemberUser registerMember(MemberUser memberUser){
        validateDuplicateMember(memberUser);
        return memberUserRepository.save(memberUser);
    }

    private void validateDuplicateMember(MemberUser memberUser){
        MemberUser user = memberUserRepository.findMemberUserByEmail(memberUser.getEmail());
        MemberUser user2 = memberUserRepository.findMemberUserByNickName(memberUser.getNickName());
        if (user != null){
            throw new IllegalStateException("이미 가입된 아이디(이메일)입니다");
        }
        if (user2 != null){
            throw new IllegalStateException("닉네임 중복 가입 불가! 다른 닉네임을 입력해 주세요");
        }
    }

    public void sendVerificationCode(String email, String verificationCode) throws MessagingException, UnsupportedEncodingException {
        MemberUser memberUser = memberUserRepository.findMemberUserByEmail(email);
        if (memberUser != null) {
            validateDuplicateMember(memberUser);
        }
        MimeMessage message = mailSender.createMimeMessage();

        // MimeMessageHelper를 사용하여 이메일 내용 구성
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setTo(email);  // 수신자 이메일 주소
        helper.setFrom(new InternetAddress(senderEmail,"달려라 맛차!","UTF-8"));  // 발신자 이메일 주소
        helper.setSubject("달려라 맛차! 이메일 인증번호 안내");  // 이메일 제목

        // HTML 형식의 이메일 본문 구성
        String content = "<p>안녕하세요 달려라 맛차! 이메일 인증 입니다</p><br>" +
                "<p>귀하의 인증번호는 다음과 같습니다</p><br>" +
                "<h3><b>" + verificationCode + "</b></h3><br>" +
                "<p>회원가입 페이지에 해당 번호를 입력 후 이어서 진행해 주시기 바랍니다</p><br>" +
                "<p>감사합니다.</p>";
        helper.setText(content, true);  // true를 설정하여 HTML을 지원하도록 설정

        // 이메일 전송
        mailSender.send(message);
    }

    public String generateVerificationCode() {
        // 6자리 랜덤 숫자 생성 로직
        return String.valueOf(new Random().nextInt(900000) + 100000);
    }

    public PageResponseDTO<MemberUserDTO> selectAll(PageRequestDTO pageRequestDTO) {
        String[] types = pageRequestDTO.getTypes();
        String keyword = pageRequestDTO.getKeyword();
        Pageable pageable = pageRequestDTO.getPageable("uno");
        Page<MemberUser> memberUserPage = memberUserSearchService.searchAll(types, keyword, pageable);
        List<MemberUserDTO> memberUserDTOList = memberUserPage.getContent().stream().map(memberUser ->
                modelMapper.map(memberUser, MemberUserDTO.class)).collect(Collectors.toList());
        return PageResponseDTO.<MemberUserDTO>withAll()
                .pageRequestDTO(pageRequestDTO)
                .DTOList(memberUserDTOList)
                .total((int) memberUserPage.getTotalElements())
                .build();
    }

    public List<Board> getMemberBoards(String nickName){
        return boardRepository.findByWriter(nickName);
    }

    public List<Promotion> getMemberPromotion(String nickName){
        return promotionRepository.findByWriter(nickName);
    }

    public List<Festival> getMemberFestival(String nickName){
        return festivalRepository.findByWriter(nickName);
    }

    public List<Reply> getMemberReply(String nickName){
        return replyRepository.findByWriter(nickName);
    }

    public MemberUserDTO read(String email){
        log.info( "read(String email)" + email);
        MemberUser memberUser = memberUserRepository.findMemberUserByEmail(email);


        if (memberUser == null){
            throw new UsernameNotFoundException("사용자를 찾을 수 없습니다");
        }
        MemberUserDTO memberUserDTO = modelMapper.map(memberUser, MemberUserDTO.class);
        return memberUserDTO;
    }

    public MemberUser modify(MemberUserDTO memberUserDTO){
        MemberUser memberUser = memberUserRepository.findById(memberUserDTO.getUno()).orElseThrow(EntityNotFoundException::new);
        MemberUser user = memberUserRepository.findMemberUserByNickName(memberUserDTO.getNickName());
        if (user != null && !user.getUno().equals(memberUserDTO.getUno())) {
            throw new IllegalArgumentException("이미 사용 중인 닉네임입니다.");
        }
        memberUser.setName(memberUserDTO.getName());
        memberUser.setNickName(memberUserDTO.getNickName());
        memberUser.setPhoneNumber(memberUserDTO.getPhoneNumber());
        memberUser.setRole(memberUserDTO.getRole());
        log.info(memberUserDTO.getAddress());
        log.info(memberUser.getAddress());
        if (memberUserDTO.getAddress().equals("시/도 선택")) {
            memberUser.setAddress(memberUser.getAddress());
        } else {
            memberUser.setAddress(memberUserDTO.getAddress() + "/" + memberUserDTO.getAddress2());
        }
        return memberUser;
    }

    public void remove(Long uno){
        MemberUser memberUser = memberUserRepository.findById(uno).get();
        memberUserRepository.deleteById(memberUser.getUno());
    }

    public MemberUserDTO findId(String name, String phoneNumber){
        MemberUser memberUser = memberUserRepository.findMemberUserByNameAndPhoneNumber(name, phoneNumber);
        MemberUserDTO memberUserDTO = modelMapper.map(memberUser, MemberUserDTO.class);
        log.info(memberUserDTO);
        if (memberUser != null){
            return memberUserDTO;
        } else {
            return null;
        }
    }

    public void newPassword(MemberUserDTO memberUserDTO, String newPassword){
        MemberUser memberUser = memberUserRepository.findMemberUserByEmail(memberUserDTO.getEmail());
        memberUser.setPassword(passwordEncoder.encode(newPassword));
    }

    public boolean resetPasswordAndSendEmail(String email, String name, String phoneNumber) throws MessagingException, UnsupportedEncodingException {
        MemberUser memberUser = memberUserRepository.findMemberUserByEmailAndNameAndPhoneNumber(email, name, phoneNumber);
        log.info(memberUser);

        if (memberUser != null) {

            // 임시 비밀번호 생성
            String temporaryPassword = generateTemporaryPassword();

            // 비밀번호 암호화 및 업데이트
            String encodedPassword = passwordEncoder.encode(temporaryPassword);
            memberUser.setPassword(encodedPassword);
            memberUserRepository.save(memberUser);

            // 이메일 발송
            sendEmail(email, temporaryPassword);
            log.info("보내짐?" + email);
            log.info("보내짐?" + name);
            log.info("보내짐?" + phoneNumber);
            log.info("보내짐?" + memberUser);

            return true;
        } else {
            return false;
        }
    }

    private String generateTemporaryPassword() {
        int length = 6;
        String characters = "abcdefghijklmnopqrstuvwxyz0123456789";
        Random random = new Random();
        StringBuilder password = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            password.append(characters.charAt(random.nextInt(characters.length())));
        }
        return password.toString();
    }

    public void sendEmail(String to, String temporaryPassword) throws MessagingException, UnsupportedEncodingException {
        // MimeMessage 객체 생성
        MimeMessage message = mailSender.createMimeMessage();

        // MimeMessageHelper를 사용하여 이메일 내용 구성
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setTo(to);  // 수신자 이메일 주소
        helper.setFrom(new InternetAddress(senderEmail,"달려라 맛차!","UTF-8"));  // 발신자 이메일 주소
        helper.setSubject("달려라 맛차! 임시 비밀번호 안내");  // 이메일 제목

        // HTML 형식의 이메일 본문 구성
        String content = "<p>안녕하세요 달려라 맛차! 입니다</p>" +
                "<p>귀하의 임시 비밀번호는 다음과 같습니다</p>" +
                "<h3><b>" + temporaryPassword + "</b></h3>" +
                "<p>로그인 후 반드시 비밀번호를 변경해 주세요.</p>" +
                "<p>감사합니다.</p>";
        helper.setText(content, true);  // true를 설정하여 HTML을 지원하도록 설정

        // 이메일 전송
        mailSender.send(message);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        MemberUser memberUser = this.memberUserRepository.findMemberUserByEmail(email);

        if(memberUser == null){
            throw new UsernameNotFoundException("사용자를 찾을 수 없습니다." + email);
        }

        String role  = "";
        if("ADMIN".equals(memberUser.getRole().name())){
            role = Role.ADMIN.name();
        }else if ("MANAGER".equals(memberUser.getRole().name())) {
            role = Role.MANAGER.name();
        } else if ("OWNER".equals(memberUser.getRole().name())){
            role = Role.OWNER.name();
        } else {
            role = Role.USER.name();
        }

        return User.builder()
                .username(memberUser.getEmail())
                .password(memberUser.getPassword())
                .roles(role)
                .build();
    }
}
