package com.ja.kilometer.hmy.dto;

import java.util.Date;

import lombok.Data;

@Data
public class GiftOrdersDto {
    private int id;
	private int product_id;
	private int category_id;
	private int user_id;
	private int barcode_id;
	private int quantity;
	private int total_price;
	private String status;
	private Date created_at;
}
