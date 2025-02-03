package com.ja.kilometer.kdy.dto;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Data;

@Data
public class UserDto {
  private int id;
  private String account_name;
  private String password;
  private String name;
  private String nickname;
  @DateTimeFormat(pattern = "yyyy-MM-dd")
  private Date birth;
  private String gender;
  private String email;
  private String phone;
  private double total_hours;
  private int level_id;
  private int character_id;
  private Date created_at;
  private Date updated_at;
}
