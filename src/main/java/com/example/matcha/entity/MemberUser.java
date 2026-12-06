package com.example.matcha.entity;

import com.example.matcha.constant.Role;
import com.example.matcha.dto.MemberUserDTO;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long uno;   //회원 참조 번호

    @Column(name = "email", unique = true)
    private String email; // 회원 아이디

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private String address;

    @Column(name = "nickName", unique = true)
    private String nickName;

    @Enumerated(EnumType.STRING)
    private Role role;

    private String provider;
    private String providerId;

    public static MemberUser createMember(MemberUserDTO memberUserDTO, PasswordEncoder passwordEncoder){
        MemberUser memberUser = new MemberUser();
        memberUser.setEmail(memberUserDTO.getEmail());
        memberUser.setName(memberUserDTO.getName());
        memberUser.setAddress(memberUserDTO.getAddress() + "/" + memberUserDTO.getAddress2());
        memberUser.setNickName(memberUserDTO.getNickName());
        memberUser.setPhoneNumber(memberUserDTO.getPhoneNumber());
        if (memberUserDTO.getRole() == null) {
            memberUser.setRole(Role.USER);
        } else {
            memberUser.setRole(memberUserDTO.getRole());
        }
        String password = passwordEncoder.encode(memberUserDTO.getPassword());
        memberUser.setPassword(password);

        return memberUser;

    }
}
