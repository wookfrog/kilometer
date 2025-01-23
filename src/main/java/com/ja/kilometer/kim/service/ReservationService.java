package com.ja.kilometer.kim.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.home.service.HomeService;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kim.dto.AmenitiesDto;
import com.ja.kilometer.kim.dto.RoomAmenities;
import com.ja.kilometer.kim.dto.RoomImageDto;
import com.ja.kilometer.kim.dto.RoomReservationDto;
import com.ja.kilometer.kim.dto.RoomReservationTimeDto;
import com.ja.kilometer.kim.dto.StudyRoomDto;
import com.ja.kilometer.kim.mapper.ReservationMapper;
import com.ja.kilometer.psh.dto.StudyCafeDto;

@Service
public class ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private HomeService homeService;


    public void insertStudyroom(StudyRoomDto studyRoomDto , List<RoomImageDto> roomImageDtoList, int[] amenitiesIdList) {
        reservationMapper.insertStudyroom(studyRoomDto);
        int lastStudyRoomPk = studyRoomDto.getId();

        for(RoomImageDto roomImageDto : roomImageDtoList){
            roomImageDto.setStudyroom_id(studyRoomDto.getId());
            reservationMapper.insertRoomImage(roomImageDto);
        }

        for(int amenitiesid : amenitiesIdList){
            RoomAmenities roomAmenities = new RoomAmenities();
            roomAmenities.setRoom_id(lastStudyRoomPk);
            roomAmenities.setAmenities_id(amenitiesid);
            reservationMapper.createAmenities(roomAmenities);
        }
    }

    public void updateStudyroom(StudyRoomDto studyRoomDto , List<RoomImageDto> roomImageDtoList, int[] amenitiesIdList) {
        
        System.out.println("테스트1" + studyRoomDto);
        System.out.println("테스트2" + roomImageDtoList);
        System.out.println("테스트3" + amenitiesIdList);
        
        reservationMapper.updateStudyRoom(studyRoomDto);
        
        int lastStudyRoomPk = studyRoomDto.getId();
    
        RoomImageDto roomImageArg = new RoomImageDto();
        roomImageArg.setStudyroom_id(studyRoomDto.getId());
        reservationMapper.deleteRoomImage(roomImageArg);

        for(RoomImageDto roomImageDto : roomImageDtoList){
            roomImageDto.setStudyroom_id(studyRoomDto.getId());
            reservationMapper.insertRoomImage(roomImageDto);
        }

        RoomAmenities roomAmenities = new RoomAmenities();
        roomAmenities.setRoom_id(lastStudyRoomPk);
        reservationMapper.deleteAmenities(roomAmenities);

        for(int amenitiesid : amenitiesIdList){
            roomAmenities.setAmenities_id(amenitiesid);
            reservationMapper.createAmenities(roomAmenities);
        }
    }

    public List<StudyRoomDto> findStudyroomList(int study_cafe_id) {
        return reservationMapper.findStudyroomList(study_cafe_id);
    }

    public List<Map<String,Object>> findReservationStudyroomList(String startDate, String endDate, String roomType,int study_cafe_id) {

        List<Map<String,Object>> list = new ArrayList<>();

        List<RoomReservationDto> reservationList = reservationMapper.findReservationStudyroomList(startDate,endDate,roomType,study_cafe_id);

        for(RoomReservationDto roomReservationDto : reservationList){

            Map<String,Object> map = new HashMap<>();
            UserDto userDto =  homeService.userInfoFindById(roomReservationDto.getUser_id());
            StudyRoomDto studyRoomDto = reservationMapper.findByStudyRoomId(roomReservationDto.getStudyroom_id());  
            map.put("studyroomDto", studyRoomDto);
            map.put("roomReservationDto", roomReservationDto);
            map.put("userDto", userDto);

            list.add(map);

        }

        return list;
    }

    public List<StudyRoomDto> studyRoomList(int cafeId){
        

        List<StudyRoomDto> studyRoomList = reservationMapper.studyRoomList(cafeId);
        

        // for(StudyRoomDto studyRoomDto : studyRoomList){

        //     Map<String,Object> map = new HashMap<>();
        //     map.put("studyRoomDto", studyRoomDto);

        //     list.add(map);
        // }

        return studyRoomList;
    }

    //유저용 스터디룸 리스트

    public List<StudyRoomDto> studyRoomUserList(int study_cafe_id){
        
        List<StudyRoomDto> studyRoomList = reservationMapper.studyRoomUserList(study_cafe_id);

        for(StudyRoomDto studyRoomDto : studyRoomList){

            StudyCafeDto studyCafeDto = new StudyCafeDto();
            studyRoomDto.setStudy_cafe_id(studyCafeDto.getId());

        }
        
        return studyRoomList;
    }


    public Map<String,Object> findByStudyRoomId(int id) {

        StudyRoomDto studyRoomDto = reservationMapper.findByStudyRoomId(id);
        List<AmenitiesDto> amenitiesDtoList = reservationMapper.roomAmenities(id);

        Map<String,Object> map = new HashMap<>();
        map.put("studyRoomDto", studyRoomDto);
        map.put("amenitiesDto", amenitiesDtoList);
        
        return map;
    }

    public List<RoomImageDto> findImageByStudyRoomid(int studyroom_id) {

        System.out.println( reservationMapper.findImageByStudyRoomid(studyroom_id));
        return  reservationMapper.findImageByStudyRoomid(studyroom_id);
       
    }

    public void updateStudyRoom(StudyRoomDto studyRoomDto) {
        reservationMapper.updateStudyRoom(studyRoomDto);
    }

    public void deleteStudyRoom(int id) {
        reservationMapper.deleteStudyRoom(id);
    }

    public void insertRoomReservationDto(RoomReservationDto roomReservationDto, String[] result){

        RoomReservationTimeDto roomReservationTimeDto = new RoomReservationTimeDto();

        
        reservationMapper.insertRoomReservation(roomReservationDto);
        
        int lastRoomReservationPk = roomReservationDto.getId();
        
        roomReservationTimeDto.setReservation_id(lastRoomReservationPk);

        System.out.println();

        for(String roomReservationTime : result){
            
            roomReservationTimeDto.setReservation_time(roomReservationTime);
            
            reservationMapper.insertReservationTime(roomReservationTimeDto);
        }
        


    }
}
