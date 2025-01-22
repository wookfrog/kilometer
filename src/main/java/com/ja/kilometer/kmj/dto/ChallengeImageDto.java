package com.ja.kilometer.kmj.dto;

import java.util.Date;

import lombok.Data;

@Data
public class ChallengeImageDto {

    private int id;
    private int challenge_id;
    private String challenge_image_url;
    private Date uploaded_at;
}
