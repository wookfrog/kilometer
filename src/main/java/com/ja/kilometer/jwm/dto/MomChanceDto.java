package com.ja.kilometer.jwm.dto;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Data;

@Data
public class MomChanceDto {
    private int id;
    private int parent_children_id;
    private int booster;
    private int period;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date acceptance_date;
    private int send_point;
    private Date created_at;
}
