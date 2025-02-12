package com.ja.kilometer.hmy.dto;

import lombok.Data;

import java.util.Date;

@Data
public class GiftReviewDto {
    private int id;
    private int product_id;
    private int order_id;
    private String content;
    private Date created_at;
}
