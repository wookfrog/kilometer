package com.ja.kilometer.kim.dto;

import lombok.Data;

@Data
public class StudyRoomSatisFactionDto {

    private int id;
    private int studyroom_id;
    private int reservation_id;
    private String comment;
    private int grade;

}
