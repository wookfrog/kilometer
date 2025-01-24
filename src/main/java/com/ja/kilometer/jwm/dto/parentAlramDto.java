package com.ja.kilometer.jwm.dto;

import java.util.Date;

import lombok.Data;

@Data
public class parentAlramDto {

    private int id;
    private int parent_user_id;
    private String title;
    private String content;
    private String read_state;
    private Date created_at;
}
