package com.qingyan.education.dto;

import lombok.Data;

@Data
public class RegisterDTO {

    private String username;

    private String password;

    private Integer role;
}