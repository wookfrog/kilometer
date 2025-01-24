package com.ja.kilometer.hmy.dto;

import java.util.Date;

import lombok.Data;

@Data
public class GiftProductDto {
    private int id;
    private int staff_id;
	private int category_id;
	private String name;
	private String brand;
	private String content;
	private String title_image;
	private int quantity;
	private int price;
	private String status; 
	private int expiry;
	private Date created_at;
}
