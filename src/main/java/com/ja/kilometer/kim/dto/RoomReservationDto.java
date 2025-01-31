package com.ja.kilometer.kim.dto;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(fluent = false, chain = true)  // JavaBean 규칙에 맞는 메서드 생성
public class RoomReservationDto {

    private int id;
    private int studyroom_id;
    private int user_id;
     @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date date;
    private Date check_in_time;
    private Date check_out_time;
    private String status;
    private String dateFormatted; // 변환된 날짜
    private String dateType1;
     // dateFormatted 필드의 getter와 setter 추가
     public String getDateFormatted() {
        return dateFormatted;
    }

    public void setDateFormatted(String dateFormatted) {
        this.dateFormatted = dateFormatted;
        System.out.println("dateFormatted >>> " + dateFormatted);
    }

    
    // 기존의 getter와 setter들
    public Date getDate() {
        return date;
    }
    
    public void setDate(Date date) {
        this.date = date;
    }
    
}
