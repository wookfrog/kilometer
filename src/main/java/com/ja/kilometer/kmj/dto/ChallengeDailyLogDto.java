package com.ja.kilometer.kmj.dto;

import java.util.Date;

import lombok.Data;

@Data
public class ChallengeDailyLogDto {

    private int id;
    private int challenge_id;
    private int user_id;
    private int student_attendance_log_id;
    private Date challenge_log_date;
}
