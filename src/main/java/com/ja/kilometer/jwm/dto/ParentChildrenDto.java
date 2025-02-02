package com.ja.kilometer.jwm.dto;

import lombok.Data;

@Data
public class ParentChildrenDto {
    private int id;
    private int parent_id;
    private int user_id;
    private String accept_state;
}
