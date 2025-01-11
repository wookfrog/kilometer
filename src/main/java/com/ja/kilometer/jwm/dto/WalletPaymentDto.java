package com.ja.kilometer.jwm.dto;

import java.util.Date;

import lombok.Data;

@Data
public class WalletPaymentDto {
    private int id;
    private int wallet_id;
    private int payment;
    private Date created_at;
}
