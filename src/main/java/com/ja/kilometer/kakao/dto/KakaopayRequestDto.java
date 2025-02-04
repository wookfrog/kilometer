package com.ja.kilometer.kakao.dto;

import lombok.Data;

@Data
public class KakaopayRequestDto {
    // private String cid;
    private String partner_order_id; // 필요한 PK
    private String partner_user_id;  // 필요한 pk
    private String item_name;   
    private String item_code;
    // private int quantity;
    private int total_amount;   // 금액
    // private int tax_free_amount;
    // private String approval_url;
    // private String cancel_url;
    // private String fail_url;
}
