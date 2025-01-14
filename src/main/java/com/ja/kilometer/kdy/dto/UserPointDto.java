package com.ja.kilometer.kdy.dto;

import java.util.Date;

import lombok.Data;

@Data
public class UserPointDto {
  private int id;
  private int user_id;
  private int type_id;
  private int plus_point;
  private int minus_point;
  private int current_point;
  private int total_point;
  private String reson;
  private Date created_at;

}
