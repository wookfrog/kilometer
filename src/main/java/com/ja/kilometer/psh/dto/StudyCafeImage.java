package com.ja.kilometer.psh.dto;

import java.util.Date;

import lombok.Data;

@Data
public class StudyCafeImage {
    private int id;
    private int study_cafe_id;
    private String detail_image;
    private Date created_at;
}
