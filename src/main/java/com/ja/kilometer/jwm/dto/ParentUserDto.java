package com.ja.kilometer.jwm.dto;

import java.util.Date;

import lombok.Data;

@Data
public class ParentUserDto {
    private int id;
    private String register_sns;
    private String email;
    private String nickname;
    private String name;
    private String gender;
    private String phone;
    private Date created_at;
}
