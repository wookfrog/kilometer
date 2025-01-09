package com.ja.kilometer.kim.dto;

import java.util.Date;

import lombok.Data;

@Data
public class RoomReservationDto {

    private int id;
    private int studyroom_id;
    private int student_id;
    private Date date;
    private Date check_in_time;
    private Date check_out_time;
    private String status;

}
