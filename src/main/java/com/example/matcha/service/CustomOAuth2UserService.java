package com.example.matcha.service;

import com.example.matcha.constant.Role;
import com.example.matcha.entity.MemberUser;
import com.example.matcha.repository.MemberUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Iterator;
import java.util.Map;
import java.util.Random;

@Service
@Transactional
@Log4j2
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {



    private final MemberUserRepository memberUserRepository;
    private final MemberUserService memberUserService;
    private final PasswordEncoder passwordEncoder;



    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        log.info("로드유저");
        OAuth2User oAuth2User = super.loadUser(userRequest);
        log.info("로드유저" + oAuth2User );
        Random random = new Random();
        OAuth2UserInfo oAuth2UserInfo = null;

//        Map<String, Object> aa = oAuth2User.getAttributes();
//
//        Iterator<String> ad = aa.keySet().iterator();
//        while( ad.hasNext() ){
//            String key = ad.next();
//            System.out.println( String.format("키 : %s, 값 : %s", key, aa.get(key)) );
//        }

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        String userNameAttributeName = userRequest.getClientRegistration().getProviderDetails().getUserInfoEndpoint().getUserNameAttributeName();
        log.info("로드 registrationId" + registrationId );
        Map<String, Object> a = oAuth2User.getAttributes();
        String emailabc = (String) a.get("email");

        MemberUser abc = memberUserRepository.findMemberUserByEmail(emailabc);
        log.info("로드 registrationId" + abc );




        if(registrationId.equals("kakao")){
            log.info("into kakao");
            oAuth2UserInfo = new KakaoUserInfo(oAuth2User.getAttributes());
            String providerId = oAuth2UserInfo.getProviderId();
            String username = registrationId+"_"+providerId;
            log.info("이메일 : " + username );
            String password = passwordEncoder.encode("SOCIAL_LOGIN_PASSWORD");
            log.info("이메일 : " + password );
            String email = oAuth2UserInfo.getEmail();
            log.info("이메일 : " + email );


            MemberUser byUsername = memberUserRepository.findMemberUserByEmail(email);
            log.info("이메일 : " + byUsername );

            //DB에 없는 사용자라면 회원가입처리
            if(byUsername == null){
                byUsername = MemberUser.builder()
                        .email(email)
                        .password(password)
                        .role(Role.USER)
                        .provider(registrationId).providerId(providerId)
                        .name(oAuth2UserInfo.getName())
                        .nickName("유저" + random.nextInt(500))
                        .address("카카오")
                        .phoneNumber("ss")
                        .build();
                log.info(byUsername);
                byUsername =  memberUserRepository.save(byUsername);
                return new CustomOAuth2User(oAuth2User, byUsername);

            }
            return new CustomOAuth2User(oAuth2User,byUsername);


        } else if (registrationId.equals("google")) {
            log.info("로드 userNameAttributeName" + userNameAttributeName );

            Map<String, Object> attributes = oAuth2User.getAttributes();

            Iterator<String> keys = attributes.keySet().iterator();
            while( keys.hasNext() ){
                String key = keys.next();
                System.out.println( String.format("키 : %s, 값 : %s", key, attributes.get(key)) );
            }

            String email = (String) attributes.get("email");
            log.info("이메일 : " + email );
            String name = (String) attributes.get("name");
            log.info("이름 : " + name );

            MemberUser memberUser = memberUserRepository.findMemberUserByEmail(email);

            log.info("소셜 사용자 " + memberUser);

            if (memberUser == null) {
                // 신규 사용자 생성
                memberUser = new MemberUser();
                memberUser.setEmail(email);
                memberUser.setName(name);
                memberUser.setProvider(registrationId);
                memberUser.setProviderId((String) attributes.get(userNameAttributeName));
                memberUser.setRole(Role.USER); // 기본 역할 설정

                // 소셜 로그인 사용자는 임시 비밀번호 설정
                String tempPassword = passwordEncoder.encode("SOCIAL_LOGIN_PASSWORD");
                memberUser.setPassword(tempPassword);

                // 기본 주소 및 전화번호 설정 (필요 시 기본값 또는 Null 처리)
                memberUser.setAddress("주소 없음");
                memberUser.setPhoneNumber("전화번호 없음");
                memberUser.setNickName("유저" + random.nextInt(500));

                log.info("소셜 사용자 저장전" + memberUser);

                memberUser =  memberUserRepository.save(memberUser);
                return new CustomOAuth2User(oAuth2User, memberUser);
            }

            return new CustomOAuth2User(oAuth2User,memberUser);
        }
        return new CustomOAuth2User(oAuth2User,abc);
    }
}
