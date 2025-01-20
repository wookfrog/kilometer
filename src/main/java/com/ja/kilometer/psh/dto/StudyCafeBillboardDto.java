package com.ja.kilometer.psh.dto;

import java.util.Date;

import lombok.Data;

@Data
// 스터디 카페 빌보드
public class StudyCafeBillboardDto {
    private int id;
    private int log_id;
    private int study_cafe_id;
    private int weekly;
    private int yearly;
    private int ranking;
    private Date created_at;
}
