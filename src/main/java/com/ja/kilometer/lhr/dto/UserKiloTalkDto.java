package com.ja.kilometer.lhr.dto;

import java.util.Date;

import lombok.Data;

@Data
public class UserKiloTalkDto {
    private int id;
    private int user_id;
    private String title;
    private String content;
    private String image;
    private int read_count;
    private Date created_at;
    private boolean is_delete;
    private String time_ago;
}
