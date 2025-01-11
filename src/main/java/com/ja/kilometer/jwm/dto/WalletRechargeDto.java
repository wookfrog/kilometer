package com.ja.kilometer.jwm.dto;

import java.util.Date;

import lombok.Data;

@Data
public class WalletRechargeDto {
    private int id;
    private int wallet_id;
    private int recharge;
    private Date created_at;
}
