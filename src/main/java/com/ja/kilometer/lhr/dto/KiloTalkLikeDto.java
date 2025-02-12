package com.ja.kilometer.lhr.dto;

import java.util.Date;

import lombok.Data;

@Data
public class KiloTalkLikeDto {
    private int kilo_talk_id;
    private int user_id;
    private int talk_like;
    private Date created_at;
}  
