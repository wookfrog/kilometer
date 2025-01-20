package com.ja.kilometer.kim.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.checkerframework.checker.units.qual.A;

import com.ja.kilometer.kim.dto.AmenitiesDto;
import com.ja.kilometer.kim.dto.RoomAmenities;
import com.ja.kilometer.kim.dto.RoomImageDto;
import com.ja.kilometer.kim.dto.RoomReservationDto;
import com.ja.kilometer.kim.dto.StudyRoomDto;

@Mapper
public interface ReservationMapper {

    public void insertStudyroom(StudyRoomDto studyRoomDto);

    public List<StudyRoomDto> findStudyroomList(int study_cafe_id);

    public List<RoomReservationDto> findReservationStudyroomList(@Param("startDate") String startDate, @Param("endDate") String endDate, @Param("studyroom_id") int studyroom_id);

    public StudyRoomDto findByStudyRoomId(int id);

    public StudyRoomDto findByStudyRoomType(String room_type);

    public void insertRoomImage(RoomImageDto roomImageDto);

    public void deleteRoomImage(RoomImageDto roomImageDto);

    public List<StudyRoomDto> studyRoomList();

    public List<RoomImageDto> findImageByStudyRoomid(int studyroom_id);

    public void deleteAmenitiesStudyRoom(RoomAmenities roomAmenities);

    public void createAmenities(RoomAmenities roomAmenities);

    public void deleteAmenities(RoomAmenities roomAmenities);

    public List<AmenitiesDto> roomAmenities(int studyroom_id);

    public void updateStudyRoom(StudyRoomDto studyRoomDto);

    // public void updateImage(RoomImageDto roomImageDto);



}
