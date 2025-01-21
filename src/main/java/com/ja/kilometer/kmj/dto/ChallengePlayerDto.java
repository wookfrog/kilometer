package com.ja.kilometer.kmj.dto;

import java.util.Date;

import lombok.Data;

@Data
public class ChallengePlayerDto {

    private int id;
    private int challenge_id;
    private int user_id;
    private Double progress;
    private String player_status;
    private int reward_points;
    private Date join_date;
}
