package com.ja.kilometer.kdy.dto;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Data;

@Data
public class AttendanceLogDto {
  private int id;
  private int user_id;
	private int study_cafe_id;
  @DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date date;
	private Date entry_time;
  @DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date exit_time;
	private float duration;
	private Date created_at;
}
