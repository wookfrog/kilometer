package com.ja.kilometer.kdy.dto;

import java.util.Date;

import lombok.Data;

@Data
public class UserBillboardDto {
  private int id;
  private int user_id;
  private int billpoint_id;
  private int year;
  private int week;
  private Date created_at;
}
