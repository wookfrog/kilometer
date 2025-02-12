package com.ja.kilometer.lhr.dto;

import java.util.Date;

import lombok.Data;

@Data
public class KiloTalkCommentDto {
    private int id;
    private int kilo_talk_id;
    private int user_id;
    private String comment;
    private Date created_at;
    private boolean is_delete;
    private String time_ago;
}
