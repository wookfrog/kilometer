package com.ja.kilometer.kim.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.text.SimpleDateFormat;
import java.util.Locale;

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
import com.ja.kilometer.kim.dto.StudyRoomSatisFactionDto;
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

    public List<Map<String,Object>> findReservationStudyroomList(String startDate, String endDate, String roomType, int study_cafe_id, int offset) {

        List<Map<String,Object>> list = new ArrayList<>();

        List<RoomReservationDto> reservationList = reservationMapper.findReservationStudyroomList(startDate,endDate,roomType,study_cafe_id,offset);

        for(RoomReservationDto roomReservationDto : reservationList){

            Map<String,Object> map = new HashMap<>();
            UserDto userDto =  homeService.userInfoFindById(roomReservationDto.getUser_id());
            StudyRoomDto studyRoomDto = reservationMapper.findByStudyRoomId(roomReservationDto.getStudyroom_id());  
            List<RoomReservationTimeDto> reservationTimeList = reservationMapper.reservationTime(roomReservationDto.getId());

            System.out.println("reservationTimeList >>>> " + reservationTimeList);


            map.put("studyroomDto", studyRoomDto);
            map.put("roomReservationDto", roomReservationDto);
            // System.out.println("roomReservationDto >>>> " + roomReservationDto);
            map.put("userDto", userDto);
            map.put("reservationTimeList", reservationTimeList);

            list.add(map);

        }


        return list;
    }

    // public List<Map<String,Object>> findReservationStudyroomList(int reservation_id) {

    //     List<Map<String,Object>> list = new ArrayList<>();

    //     List<RoomReservationTimeDto> reservationTimeList = reservationMapper.reservationTime(reservation_id);

    //     for(RoomReservationTimeDto roomReservationTimeDto : reservationTimeList){

    //         Map<String,Object> map = new HashMap<>();
    //         UserDto userDto =  homeService.userInfoFindById(roomReservationDto.getUser_id());
    //         StudyRoomDto studyRoomDto = reservationMapper.findByStudyRoomId(roomReservationDto.getStudyroom_id());  
           

    //         System.out.println("reservationTimeList >>>> " + reservationTimeList);


    //         map.put("studyroomDto", studyRoomDto);
    //         map.put("roomReservationDto", roomReservationDto);
    //         // System.out.println("roomReservationDto >>>> " + roomReservationDto);
    //         map.put("userDto", userDto);
    //         map.put("reservationTimeList", reservationTimeList);

    //         list.add(map);

    //     }


    //     return list;
    // }

    public List<Map<String,Object>> studyRoomList(int cafeId){

        List<Map<String,Object>> list = new ArrayList<>();
        

        List<StudyRoomDto> studyRoomList = reservationMapper.studyRoomUserList(cafeId);
        
        

        for(StudyRoomDto studyRoomDto : studyRoomList){

            List<RoomAmenities> RoomAmenities = reservationMapper.roomAmenitiesInfo(studyRoomDto.getId()); 

            Map<String,Object> map = new HashMap<>();
            map.put("studyRoomDto", studyRoomDto);
            map.put("RoomAmenities", RoomAmenities);


            list.add(map);
        }

        return list;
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
        StudyCafeDto studyCafeDto = reservationMapper.studyCafeIdfromId(studyRoomDto.getStudy_cafe_id());

        Map<String,Object> map = new HashMap<>();
        map.put("studyRoomDto", studyRoomDto);
        map.put("amenitiesDto", amenitiesDtoList);
        map.put("studyCafeDto", studyCafeDto);
        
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

    public void deleteByStudyRoom(int studyRoomId, int studyCafeId) {
        reservationMapper.realDeleteStudyRoom(studyRoomId, studyCafeId);
    }

    public int insertRoomReservationDto(RoomReservationDto roomReservationDto, String[] result){

        RoomReservationTimeDto roomReservationTimeDto = new RoomReservationTimeDto();

        
        reservationMapper.insertRoomReservation(roomReservationDto);
        
        int lastRoomReservationPk = roomReservationDto.getId();
        
        roomReservationTimeDto.setReservation_id(lastRoomReservationPk);

        System.out.println();

        for(String roomReservationTime : result){
            
            roomReservationTimeDto.setReservation_time(roomReservationTime);
            
            reservationMapper.insertReservationTime(roomReservationTimeDto);
        }

        return lastRoomReservationPk;

    }

    // public List<RoomReservationTimeDto> alreadyReservation(RoomReservationTimeDto roomReservationTimeDto){
        
    //     List<RoomReservationTimeDto> alreadytoReservation = reservationMapper.alreadyReservation(roomReservationTimeDto);

    //     return alreadytoReservation;
    // }

    public List<RoomReservationTimeDto> getReservedTimes(RoomReservationDto roomReservationDto) {
    // 예약된 시간 데이터 가져오기
    System.out.println("roomReservationDto >>> " + roomReservationDto);
    List<RoomReservationTimeDto> alreadyToReservation = reservationMapper.alreadyReservation(roomReservationDto);
    System.out.println("reservedTimes >>>> " + alreadyToReservation);
    System.out.println("studyroom_id >>>> " + roomReservationDto.getStudyroom_id());
    System.out.println("date >>>> " + roomReservationDto.getDate());
    // 예약된 시간만 추출
    // List<String> reservedTimes = alreadyToReservation.stream()
    //     .map(RoomReservationTimeDto::getReservation_time) // RoomReservationTimeDto의 시간 필드 추출
    //     .collect(Collectors.toList());
    //     System.out.println("reservedTimes >>>>> " + reservedTimes);
    
    return alreadyToReservation;
}

    public List<Map<String,Object>> countTime(String startDate, int studyroomId , String endDate){

        return reservationMapper.countTime(startDate, studyroomId, endDate);
        
    }


    //서로 맞는 값들 찾아와서 매핑시키기!
    public Map<String,Object> reservationInfo(int reservationId){

        Map<String,Object> map = new HashMap<>();

        // List<RoomReservationTimeDto> reservationTimeDtoList = reservationMapper.reservationInfo(id);


        RoomReservationDto roomReservationDto = reservationMapper.roomReservation(reservationId);

        StudyRoomDto studyRoomDto = reservationMapper.findByStudyRoomId(roomReservationDto.getStudyroom_id());

        UserDto userDto = reservationMapper.findByUserId(roomReservationDto.getUser_id());

        List<RoomReservationTimeDto> list = reservationMapper.reservationTime(roomReservationDto.getId());

        StudyCafeDto studyCafeDto = reservationMapper.studyCafeIdfromId(studyRoomDto.getStudy_cafe_id());
        System.out.println(">>>>>>>" +  studyCafeDto);



        map.put("roomReservationDto", roomReservationDto);
        map.put("studyRoomDto", studyRoomDto);
        map.put("userDto", userDto);
        map.put("list", list);
        map.put("studyCafeDto", studyCafeDto);


        return map;
    }


    public Map<String, Object> studyRoomHistory(UserDto userDto, String date, int id) {
        Map<String, Object> map = new HashMap<>();

        List<RoomReservationDto> userReservationList;

        //Date 값이 안들어오기 때문에 주석처리
        // if (date != null && !date.isEmpty()) {
        //     userReservationList = reservationMapper.userReservationListByDate(userDto.getId(), date);
        // } else {
        //     userReservationList = reservationMapper.userReservationList(userDto.getId());
        // }
    
        userReservationList = reservationMapper.userReservationList(userDto.getId());
    
        for(RoomReservationDto roomReservationDto : userReservationList){

            map.put("roomReservationDto", roomReservationDto);
        }

        // 날짜 포맷 설정
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM월 dd일 (E)", Locale.KOREAN);
    
        // 날짜 변환
        userReservationList.forEach(reservation -> {
            reservation.setDateFormatted(dateFormat.format(reservation.getDate())); // 변환된 날짜 저장
        });
    
        UserDto userInfo = reservationMapper.findByUserId(userDto.getId());
        // RoomReservationDto roomReservationDto = reservationMapper.roomReservation(id);
        // StudyRoomDto studyRoomDto = reservationMapper.findByStudyRoomId(roomReservationDto.getStudyroom_id());
        // List<RoomReservationTimeDto> list = reservationMapper.reservationTime(roomReservationDto.getId());
    
        // map.put("roomReservationDto", roomReservationDto);
        // map.put("studyRoomDto", studyRoomDto);
        // map.put("list", list);
        map.put("userDto", userInfo);
        map.put("userReservationList", userReservationList);

        return map;
    }


    //서로 맞는 값들 찾아와서 매핑시키기!
    public Map<String, Object> studyRoomAllHistory(UserDto userDto, String id) {
        Map<String, Object> map = new HashMap<>();

        List<RoomReservationDto> userReservationList = reservationMapper.userReservationListByDate(userDto.getId(), id);

        if (!userReservationList.isEmpty()) {
            RoomReservationDto roomReservationDto = userReservationList.get(0);
    
            RoomReservationDto roomReservationDto2 = reservationMapper.roomReservation(roomReservationDto.getId());
            List<RoomReservationTimeDto> list = reservationMapper.reservationTime(roomReservationDto.getId());
            StudyRoomDto studyRoomDto = reservationMapper.findByStudyRoomId(roomReservationDto.getStudyroom_id());
            StudyCafeDto studyCafeDto = reservationMapper.studyCafeIdfromId(studyRoomDto.getStudy_cafe_id());
            UserDto userInfo = reservationMapper.findByUserId(roomReservationDto.getUser_id());
    
            map.put("roomReservationDto", roomReservationDto2);
            map.put("studyRoomDto", studyRoomDto);
            map.put("list", list);
            map.put("studyCafeDto", studyCafeDto);
            map.put("userDto", userInfo);
        }
    
        // 날짜 포맷 설정
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM월 dd일 (E)", Locale.KOREAN);
    
        // 날짜 변환
        userReservationList.forEach(reservation -> {
            reservation.setDateFormatted(dateFormat.format(reservation.getDate()));
        });
    
        map.put("userReservationList", userReservationList);
    
        return map;
    }

    public void deleteReservation(int id) {
        reservationMapper.deleteReservation(id);
        reservationMapper.deleteTime(id);
    }

    public StudyCafeDto studyCafeDto(int id){
        
        RoomReservationDto roomReservationDto = reservationMapper.roomReservation(id);

        StudyCafeDto studyCafeDto = reservationMapper.studyCafeAddress(roomReservationDto.getStudyroom_id());
        

        return studyCafeDto;
    } 


    public int reservationCount(int user_id){

        return reservationMapper.reservationCount(user_id);
    }

    public void insertsatisfaction(StudyRoomSatisFactionDto studyRoomSatisFactionDto){
        reservationMapper.insertsatisfaction(studyRoomSatisFactionDto);
    }

    public List<Map<String,Object>> hoogieInfo(int userid){

        return reservationMapper.hoogieInfo(userid);
    }

    
    public List<Map<String,Object>> hoogieInfoList(String startDate, String endDate, String grade){

        return reservationMapper.hoogieInfoList(startDate, endDate, grade);
    }

      
}
