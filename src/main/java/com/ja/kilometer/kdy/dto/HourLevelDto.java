package com.ja.kilometer.kdy.dto;

import lombok.Data;

@Data
public class HourLevelDto {
  private int id;
  private int cart_id;
  private String level_name;
  private int min_hours;
  private int max_hours;
  private String is_challenge_eligible;
}
