package com.ja.kilometer.lhr.dto;

import java.util.Date;

import lombok.Data;

@Data
public class StudyCafeContractDto {
    private int id;
    private int staff_id;
    private int studyroom_id;
    private Date contract_start_date;
    private Date contract_end_date;
    private String status;
    private Date created_at;
}
