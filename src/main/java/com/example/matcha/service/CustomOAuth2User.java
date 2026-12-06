package com.example.matcha.service;

import com.example.matcha.entity.MemberUser;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Map;

public class CustomOAuth2User implements OAuth2User {

    private OAuth2User oAuth2User;

    private MemberUser memberUser;

    public CustomOAuth2User(OAuth2User oAuth2User, MemberUser memberUser) {
        this.oAuth2User = oAuth2User;
        this.memberUser = memberUser;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return oAuth2User.getAttributes();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return oAuth2User.getAuthorities();
    }

    @Override
    public String getName() {
        return memberUser.getEmail();
    }

}
