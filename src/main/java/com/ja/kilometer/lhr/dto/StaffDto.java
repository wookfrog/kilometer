package com.ja.kilometer.lhr.dto;

import java.util.Date;

import lombok.Data;

@Data
public class StaffDto {
    private int id;
    private String account_name;
    private String password;
    private String name;
    private String department;
    private Date created_at;
}
