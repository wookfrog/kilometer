package com.ja.kilometer.kim.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ja.kilometer.kim.dto.RoomReservationDto;
import com.ja.kilometer.kim.dto.StudyRoomDto;

@Mapper
public interface ReservationMapper {

    public void insertStudyroom(StudyRoomDto studyRoomDto);

    public List<StudyRoomDto> findStudyroomList(int study_cafe_id);

    public List<RoomReservationDto> findReservationStudyroomList(RoomReservationDto roomReservationDto);
}
