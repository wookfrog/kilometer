package com.ja.kilometer.psh.dto;

import java.util.Date;

import lombok.Data;

@Data
// 스터디 카페 관리자
public class StudyCateAdminDto {
    private int id;
    private int study_cafe_id; 
    private String account_name;
    private String password;
    private String name;
    private String email;
    private String phone;
    private Date created_at;
}
