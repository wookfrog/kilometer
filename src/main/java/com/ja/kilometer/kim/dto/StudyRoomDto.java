package com.ja.kilometer.kim.dto;

import lombok.Data;

@Data
public class StudyRoomDto {

    private int id;
    private int study_cafe_id;
    private String study_room_name;
    private String room_type;
    private String room_description;
    private String room_status;
    private String image_link;

}
