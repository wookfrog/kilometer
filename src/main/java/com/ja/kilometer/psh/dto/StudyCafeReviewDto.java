package com.ja.kilometer.psh.dto;

import java.sql.Date;

import lombok.Data;

@Data
// 스터디 카페 후기
public class StudyCafeReviewDto {
    private int id;
    private int study_cafe_id;
    private int user_id;
    private int payment_id;
    private int rating;
    private String review_content;
    private Date created_at;
    private String is_deleted;
}
