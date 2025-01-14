package com.ja.kilometer.kim.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.kim.dto.RoomReservationDto;
import com.ja.kilometer.kim.dto.StudyRoomDto;
import com.ja.kilometer.kim.mapper.ReservationMapper;

@Service
public class ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    public void insertStudyroom(StudyRoomDto studyRoomDto) {
        reservationMapper.insertStudyroom(studyRoomDto);
    }

    public List<StudyRoomDto> findStudyroomList(int study_cafe_id) {
        return reservationMapper.findStudyroomList(study_cafe_id);
    }

    public List<RoomReservationDto> findReservationStudyroomList(RoomReservationDto roomReservationDto) {

        
        return reservationMapper.findReservationStudyroomList(roomReservationDto);
    }
}
