package com.ja.kilometer.hmy.dto;

import java.util.Date;

import lombok.Data;

@Data
public class GiftLikeDto {
    private int id;
    private int product_id;
    private int user_id;
    private Date created_at;
}
