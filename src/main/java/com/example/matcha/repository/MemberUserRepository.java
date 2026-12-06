package com.example.matcha.repository;

import com.example.matcha.entity.MemberUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberUserRepository extends JpaRepository<MemberUser, Long> {

    MemberUser findMemberUserByEmail(String email);

    MemberUser findMemberUserByNickName(String nickName);

    MemberUser findMemberUserByNameAndPhoneNumber(String name, String phoneNumber);

    MemberUser findMemberUserByEmailAndNameAndPhoneNumber(String email, String name, String phoneNumber);
}
