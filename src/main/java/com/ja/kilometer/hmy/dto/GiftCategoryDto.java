package com.ja.kilometer.hmy.dto;

import java.util.Date;

import lombok.Data;

@Data
public class GiftCategoryDto {
    private int id;
	private String category_name;
	private Date created_at;
}
