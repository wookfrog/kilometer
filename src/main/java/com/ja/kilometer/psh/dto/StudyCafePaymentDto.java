package com.ja.kilometer.psh.dto;

import java.util.Date;

import lombok.Data;

@Data
// 스터디 카페 결제
public class StudyCafePaymentDto {
    private int id;
    private int product_id;
    private int user_id;
    private int payment_amount;
    private String payment_status;
    private Date payment_date;
    private Date created_at;
    private String required_consent;
    private String optional_consent;
    private String is_deleted;
}
