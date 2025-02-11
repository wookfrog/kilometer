package com.ja.kilometer.kim.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kim.dto.AmenitiesDto;
import com.ja.kilometer.kim.dto.RoomAmenities;
import com.ja.kilometer.kim.dto.RoomImageDto;
import com.ja.kilometer.kim.dto.RoomReservationDto;
import com.ja.kilometer.kim.dto.RoomReservationTimeDto;
import com.ja.kilometer.kim.dto.StudyRoomDto;
import com.ja.kilometer.kim.dto.StudyRoomSatisFactionDto;
import com.ja.kilometer.psh.dto.StudyCafeDto;

@Mapper
public interface ReservationMapper {

    public void insertStudyroom(StudyRoomDto studyRoomDto);

    public List<StudyRoomDto> findStudyroomList(int study_cafe_id);

    public List<RoomReservationDto> findReservationStudyroomList(@Param("startDate") String startDate, @Param("endDate") String endDate, @Param("room_type") String room_type, @Param("study_cafe_id")int study_cafe_id,@Param("offset") int offset);

    public StudyRoomDto findByStudyRoomId(int id);

    public StudyRoomDto findByStudyRoomType(String room_type);

    public void insertRoomImage(RoomImageDto roomImageDto);

    public void deleteRoomImage(RoomImageDto roomImageDto);

    public List<StudyRoomDto> studyRoomList(int cafeId);

    public List<RoomImageDto> findImageByStudyRoomid(int studyroom_id);

    public void deleteAmenitiesStudyRoom(RoomAmenities roomAmenities);

    public void createAmenities(RoomAmenities roomAmenities);

    public void deleteAmenities(RoomAmenities roomAmenities);

    public List<AmenitiesDto> roomAmenities(int studyroom_id);

    public void updateStudyRoom(StudyRoomDto studyRoomDto);

    public void deleteStudyRoom(int id);

    //스터디룸 유저 페이지 리스트
    public List<StudyRoomDto> studyRoomUserList(int study_cafe_id);

    public void insertRoomReservation(RoomReservationDto roomReservationDto);

    public void insertReservationTime(RoomReservationTimeDto roomReservationTimeDto);

    public List<RoomReservationTimeDto> alreadyReservation(RoomReservationDto roomReservationDto);

    public List<Map<String,Object>> countTime (@Param("startDate") String startDate, @Param("studyroomId") int studyroomId , @Param("endDate") String endDate);

    public List<RoomReservationTimeDto> reservationInfo();

    //룸 정보 하나씩
    public RoomReservationDto roomReservation(int id);

    public UserDto findByUserId(int id);

    public List<RoomReservationTimeDto> reservationTime(int reservation_id);

    public List<RoomReservationDto> userReservationList(int userId);

    public List<RoomReservationDto> userReservationListByDate(@Param("user_id") int userId, @Param("id") String id);

    public List<RoomReservationTimeDto> reservationTimeList(int id);

    //스터디카페 정보 하나씩
    public StudyCafeDto studyCafeIdfromId(int id);

    public void deleteReservation(int id);

    public void realDeleteStudyRoom(@Param("studyRoomId") int studyRoomId, @Param("studyCafeId")int studyCafeId);

    //부가시설 정보 하나씩

    public List<RoomAmenities> roomAmenitiesInfo(int room_id);

    public StudyCafeDto studyCafeAddress(int id);

    public int reservationCount(int user_id);

    public void deleteTime(int id);

    public void insertsatisfaction(StudyRoomSatisFactionDto studyRoomSatisFactionDto);

    public List<Map<String,Object>> hoogieInfo(int userid);

    public List<Map<String,Object>> hoogieInfoList(@Param("startDate") String startDate , @Param("endDate") String endDate, @Param("grade") String grade);


}
