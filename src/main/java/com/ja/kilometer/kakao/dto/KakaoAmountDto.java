package com.ja.kilometer.kakao.dto;

import lombok.Data;

@Data
public class KakaoAmountDto {
    private int total;
    private int tax_free;
    private int vat;
    private int point;
    private int discount;
    private int green_deposit;
}
