package com.ja.kilometer.kim.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ja.kilometer.home.service.HomeService;
import com.ja.kilometer.kdy.dto.UserDto;
import com.ja.kilometer.kim.dto.RoomImageDto;
import com.ja.kilometer.kim.dto.RoomReservationDto;
import com.ja.kilometer.kim.dto.StudyRoomDto;
import com.ja.kilometer.kim.mapper.ReservationMapper;

@Service
public class ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private HomeService homeService;


    public void insertStudyroom(StudyRoomDto studyRoomDto 
    , List<RoomImageDto> roomImageDtoList
    ) {
        reservationMapper.insertStudyroom(studyRoomDto);
        System.out.println();
        System.out.println();
        System.out.println();
        System.out.println("=============================");
        System.out.println("스터디룸 dto " + studyRoomDto);
        System.out.println("스터디룸 이미지 리스트 " + roomImageDtoList);
        System.out.println("=============================");
        System.out.println();
        System.out.println();
        System.out.println();
        for(RoomImageDto roomImageDto : roomImageDtoList){
            roomImageDto.setStudy_room_id(studyRoomDto.getId());
            reservationMapper.insertRoomImage(roomImageDto);
        }
    }

    public List<StudyRoomDto> findStudyroomList(int study_cafe_id) {
        return reservationMapper.findStudyroomList(study_cafe_id);
    }

    public List<Map<String,Object>> findReservationStudyroomList(String startDate, String endDate, String roomType) {

        List<Map<String,Object>> list = new ArrayList<>();

        StudyRoomDto studyRoomDto = reservationMapper.findByStudyRoomType(roomType);

        List<RoomReservationDto> reservationList = reservationMapper.findReservationStudyroomList(startDate,endDate,studyRoomDto.getId());

        for(RoomReservationDto roomReservationDto : reservationList){

            Map<String,Object> map = new HashMap<>();

            UserDto userDto =  homeService.userInfoFindById(roomReservationDto.getStudent_id());
            map.put("studyroomDto", studyRoomDto);
            map.put("roomReservationDto", roomReservationDto);
            map.put("userDto", userDto);

            list.add(map);

        }

        return list;
    }

    public List<Map<String,Object>> studyRoomList(){
        
        List<Map<String,Object>> list = new ArrayList<>();

        List<StudyRoomDto> studyRoomList = reservationMapper.studyRoomList();

        for(StudyRoomDto studyRoomDto : studyRoomList){
            Map<String,Object> map = new HashMap<>();
            map.put("studyRoomDto", studyRoomDto);

            list.add(map);
        }

        return list;
    }
}
