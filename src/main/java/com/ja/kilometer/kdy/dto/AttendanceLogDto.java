package com.ja.kilometer.kdy.dto;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class AttendanceLogDto {
  	private int id;
  	private int user_id;
	private int study_cafe_id;
  @DateTimeFormat(pattern = "yyyy-MM-dd")
	private Date date;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
	private Date entry_time;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Seoul")
	private Date exit_time;
	private float duration;
	private Date created_at;
}
