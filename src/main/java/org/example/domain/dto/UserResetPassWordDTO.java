package org.example.domain.dto;

import lombok.Data;

@Data
public class UserResetPassWordDTO {

    private String newPassword;

    private String email;

    private String verificationCode;
}
