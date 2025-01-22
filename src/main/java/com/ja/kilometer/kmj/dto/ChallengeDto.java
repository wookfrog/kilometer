package com.ja.kilometer.kmj.dto;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Data;

@Data
public class ChallengeDto {

    private int id;
    private int user_id;
    private String challenge_title;
    private String challenge_content;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date start_date;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date end_date;
    private String challenge_type;
    private int daily_target_hours;
    private int total_target_hours;
    private int entry_points;
    private String challenge_status;
    private int total_points;
    private String result_type;
    private Date created_at;
}
