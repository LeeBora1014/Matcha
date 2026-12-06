package com.example.matcha.dto;

import com.example.matcha.constant.Role;
import com.example.matcha.entity.MemberUser;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.UniqueElements;
import org.modelmapper.ModelMapper;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class MemberUserDTO {
    private Long uno;

    @NotBlank(message = "이메일은 필수로 입력해 주세요")
    @Pattern(regexp = "^(?:\\w+\\.?)*\\w+@(?:\\w+\\.)+\\w+$", message = "이메일 형식이 올바르지 않습니다.")
    private String email;

    @NotBlank(message = "이름은 필수로 입력해 주세요")
    private String name;

    @NotBlank(message = "비밀번호는 필수로 입력해 주세요")
    @Pattern(regexp = "(?=.*[0-9])(?=.*[a-zA-Z])(?=.*\\W)(?=\\S+$).{8,20}",
            message = "비밀번호는 8~20자 사이 영문 대/소문자와 숫자, 특수문자를 반드시 사용해야 합니다")
    private	String	password;

    private	String	password2;

    @Pattern(regexp = "(?=.*[0-9])(?=.*[a-zA-Z])(?=.*\\W)(?=\\S+$).{8,20}",
            message = "비밀번호는 8~20자 사이 영문 대/소문자와 숫자, 특수문자를 반드시 사용해야 합니다")
    private	String	newPassword;

    @NotEmpty(message = "휴대전화번호는 필수로 입력해 주세요")
    private	String	phoneNumber;

    @NotBlank(message = "활동/거주 지역은 필수로 입력해 주세요")
    private	String	address;

    @NotBlank(message = "활동/거주 지역은 필수로 입력해 주세요")
    private String address2;

    @NotBlank(message = "닉네임은 필수로 입력해 주세요")
    @Size(min = 1, max = 10, message = "닉네임 길이는 1 글자 이상 10 글자 이하만 가능합니다")
    private	String	nickName;

    private Role role;

    public MemberUserDTO(MemberUser memberUser) {
        this.uno = memberUser.getUno();
        this.name = memberUser.getName();
        this.phoneNumber = memberUser.getPhoneNumber();
    }

    public static MemberUserDTO of(MemberUser memberUser){
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(memberUser, MemberUserDTO.class);
    }
}
