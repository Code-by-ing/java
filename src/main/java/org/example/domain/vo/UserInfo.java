package org.example.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserInfo {

    private Long id;

    private String userName;

    private String password;

    private String email;

    private String phone;

    private String coverUrl;

    private String token;

    private String provinceName;
}
