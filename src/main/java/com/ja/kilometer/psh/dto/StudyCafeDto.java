package com.ja.kilometer.psh.dto;

import java.util.Date;

import lombok.Data;

@Data
// 스터디 카페
public class StudyCafeDto {
    private int id;
    private String name;
    private String contact;
    private String city;
    private String district;
    private String neighborhood;
    private String detail_address;
    private String main_image;
    private String is_room_exist;
    private Date created_at;
    private String is_deleted;
}
