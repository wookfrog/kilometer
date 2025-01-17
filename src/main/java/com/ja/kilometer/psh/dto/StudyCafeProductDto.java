package com.ja.kilometer.psh.dto;

import java.util.Date;

import lombok.Data;

@Data
// 스터디 카페 상품
public class StudyCafeProductDto {
    private int id;
    private int study_cafe_id;
    private String product_name;
    private String product_type;
    private String product_description;
    private int product_price;
    private int available_slots;
    private Date created_at;
    private Date updated_at;
    private String is_deleted;
}
