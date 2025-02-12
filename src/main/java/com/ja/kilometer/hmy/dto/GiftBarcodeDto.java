package com.ja.kilometer.hmy.dto;

import java.util.Date;

import lombok.Data;

@Data
public class GiftBarcodeDto {
    private int id;
	private int order_id;
	private String barcode_image;
	private Date created_at;
}
